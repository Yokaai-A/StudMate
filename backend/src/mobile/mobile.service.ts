import {
  BadRequestException,
  ConflictException,
  ForbiddenException,
  Injectable,
  Logger,
  NotFoundException,
  UnauthorizedException,
} from "@nestjs/common";
import { ConfigService } from "@nestjs/config";
import { JwtService } from "@nestjs/jwt";
import bcrypt from "bcryptjs";
import { createHash, randomBytes, randomInt } from "node:crypto";
import { Role } from "../generated/prisma/client.js";
import { MailService } from "../mail/mail.service.js";
import { PrismaService } from "../prisma/prisma.service.js";
import type {
  AnnouncementDto,
  CheckInDto,
  ForumPostDto,
  MaterialDto,
  MobileRegisterDto,
  MobileReviewDto,
  PayoutDto,
  ToggleAttendanceDto,
  UpdateMeDto,
  UpsertClassDto,
} from "./dto/mobile.dto.js";
import {
  CATEGORY_LABELS,
  MOBILE_USER_SELECT,
  gradeFromApp,
  toAnnouncementDto,
  toAttendanceDto,
  toClassDto,
  toEnrollmentDto,
  toMaterialDto,
  toNotificationDto,
  toOrgAdminDto,
  toPayoutDto,
  toPostDto,
  toReviewDto,
  toSessionDto,
  toUserDto,
} from "./mobile.mapper.js";

const PLATFORM_FEE_PERCENT = 5;
const MIN_PAYOUT = 20_000;
const SEAT_STATUSES = ["ACTIVE", "COMPLETED", "PENDING_PAYMENT"];
const JOINED_STATUSES = ["ACTIVE", "COMPLETED"];
const MOBILE_TOKEN_TTL = "30d";
const OTP_TTL_MS = 10 * 60 * 1000;

const sha256 = (value: string) => createHash("sha256").update(value).digest("hex");

function code(prefix: string, length = 8) {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let out = prefix;
  for (let i = 0; i < length; i++) out += chars[randomInt(chars.length)];
  return out;
}

function rupiah(value: number) {
  return value <= 0 ? "Gratis" : `Rp${value.toLocaleString("id-ID")}`;
}

function slugify(title: string) {
  const base = title.toLowerCase().normalize("NFKD").replace(/[^a-z0-9]+/g, "-").replace(/^-+|-+$/g, "").slice(0, 60) || "kelas";
  return `${base}-${randomBytes(3).toString("hex")}`;
}

interface Notice {
  title: string;
  body: string;
  type: string;
  link?: string | null;
}

@Injectable()
export class MobileService {
  private readonly logger = new Logger(MobileService.name);

  constructor(
    private readonly prisma: PrismaService,
    private readonly jwt: JwtService,
    private readonly config: ConfigService,
    private readonly mail: MailService,
  ) {}

  // ------------------------------------------------------------------ auth

  private token(userId: string, email: string) {
    return this.jwt.signAsync({ sub: userId, email }, { expiresIn: MOBILE_TOKEN_TTL });
  }

  private async session(userId: string) {
    const user = await this.prisma.user.findUniqueOrThrow({ where: { id: userId }, select: MOBILE_USER_SELECT });
    return { accessToken: await this.token(user.id, user.email), user: toUserDto(user, true) };
  }

  async register(dto: MobileRegisterDto) {
    if (Buffer.byteLength(dto.password, "utf8") > 72) throw new BadRequestException("Kata sandi maksimal 72 byte.");
    const email = dto.email.trim().toLowerCase();
    if (await this.prisma.user.findUnique({ where: { email }, select: { id: true } })) {
      throw new ConflictException("Email sudah terdaftar, silakan masuk.");
    }
    const verificationRequired = this.mail.isEmailConfigured() && this.config.get<string>("MOBILE_SKIP_EMAIL_VERIFICATION") !== "true";
    const user = await this.prisma.user.create({
      data: {
        email,
        fullName: dto.name.trim(),
        password: await bcrypt.hash(dto.password, 12),
        roles: [Role.MAHASISWA],
        activeRole: Role.MAHASISWA,
        emailVerifiedAt: verificationRequired ? null : new Date(),
      },
      select: { id: true, email: true, fullName: true },
    });
    if (!verificationRequired) return this.session(user.id);

    const raw = randomBytes(32).toString("base64url");
    await this.prisma.emailVerificationToken.create({
      data: { userId: user.id, tokenHash: sha256(raw), expiresAt: new Date(Date.now() + 24 * 3600 * 1000) },
    });
    const url = new URL(`/verify-email?token=${encodeURIComponent(raw)}`, this.config.get<string>("FRONTEND_URL") || "http://localhost:3000").toString();
    void this.mail.sendVerificationEmail(user.email, user.fullName, url).catch((e) => this.logger.error(`Email verifikasi gagal: ${String(e)}`));
    return { emailVerificationRequired: true, email: user.email };
  }

  async login(emailInput: string, password: string) {
    const email = emailInput.trim().toLowerCase();
    const user = await this.prisma.user.findUnique({ where: { email }, select: { id: true, password: true, emailVerifiedAt: true } });
    if (user && !user.password) throw new UnauthorizedException("Akun ini terdaftar via Google. Gunakan tombol Google.");
    if (!user?.password || !(await bcrypt.compare(password, user.password))) {
      throw new UnauthorizedException("Email atau kata sandi salah.");
    }
    if (!user.emailVerifiedAt) {
      if (this.mail.isEmailConfigured() && this.config.get<string>("MOBILE_SKIP_EMAIL_VERIFICATION") !== "true") {
        throw new UnauthorizedException("Verifikasi email melalui tautan yang dikirim sebelum masuk.");
      }
      await this.prisma.user.update({ where: { id: user.id }, data: { emailVerifiedAt: new Date() } });
    }
    return this.session(user.id);
  }

  /** Verifies a Google ID token from Android Credential Manager and signs the user in. */
  async google(idToken: string) {
    const response = await fetch(`https://oauth2.googleapis.com/tokeninfo?id_token=${encodeURIComponent(idToken)}`);
    if (!response.ok) throw new UnauthorizedException("Token Google tidak valid.");
    const info = (await response.json()) as { aud?: string; email?: string; email_verified?: string | boolean; name?: string; picture?: string; sub?: string };
    const audiences = [this.config.get<string>("GOOGLE_CLIENT_ID"), ...(this.config.get<string>("MOBILE_GOOGLE_CLIENT_IDS") || "").split(",")]
      .map((v) => v?.trim())
      .filter((v): v is string => !!v);
    if (!info.aud || !audiences.includes(info.aud)) throw new UnauthorizedException("Token Google bukan untuk aplikasi ini.");
    if (!info.email || !(info.email_verified === true || info.email_verified === "true")) {
      throw new UnauthorizedException("Email Google belum terverifikasi.");
    }
    const email = info.email.toLowerCase();
    const existing = await this.prisma.user.findUnique({ where: { email }, select: { id: true } });
    const id = existing?.id ?? (await this.prisma.user.create({
      data: {
        email,
        fullName: info.name || email.split("@")[0],
        avatarUrl: info.picture ?? null,
        roles: [Role.MAHASISWA],
        activeRole: Role.MAHASISWA,
        emailVerifiedAt: new Date(),
      },
      select: { id: true },
    })).id;
    return this.session(id);
  }

  // ------------------------------------------------------------------ helpers

  private async me(userId: string) {
    const user = await this.prisma.user.findUnique({ where: { id: userId }, select: { id: true, email: true, fullName: true } });
    if (!user) throw new UnauthorizedException("Sesi tidak valid, silakan masuk lagi.");
    return user;
  }

  /** The organizer ids this user may act for: themselves plus organizations that added them as admin. */
  private async managerIds(userId: string, email: string) {
    const admins = await this.prisma.orgAdmin.findMany({ where: { email: email.toLowerCase() }, select: { organizerId: true } });
    return [userId, ...admins.map((a) => a.organizerId)];
  }

  private async managedClass(userId: string, classId: string) {
    const me = await this.me(userId);
    const cls = await this.prisma.class.findUnique({ where: { id: classId } });
    if (!cls) throw new NotFoundException("Kelas tidak ditemukan.");
    if (!(await this.managerIds(me.id, me.email)).includes(cls.creatorId)) {
      throw new ForbiddenException("Kamu bukan penyelenggara kelas ini.");
    }
    return { me, cls };
  }

  private async notify(userIds: string[], notice: Notice) {
    const ids = [...new Set(userIds)].filter(Boolean);
    if (!ids.length) return;
    await this.prisma.notification.createMany({
      data: ids.map((userId) => ({ userId, title: notice.title, message: notice.body, type: notice.type, linkUrl: notice.link ?? null })),
    });
  }

  private async attendeeIds(classId: string) {
    const rows = await this.prisma.enrollment.findMany({ where: { classId, status: { in: JOINED_STATUSES } }, select: { userId: true } });
    return rows.map((r) => r.userId);
  }

  // ------------------------------------------------------------------ sync

  /**
   * Everything the app shows for the signed-in user in one round trip. The app replaces
   * its local cache with this snapshot after every change, so the server stays the source of truth.
   */
  async sync(userId: string) {
    const me = await this.me(userId);
    const managers = await this.managerIds(me.id, me.email);

    const myEnrollments = await this.prisma.enrollment.findMany({ where: { userId } });
    const joinedClassIds = myEnrollments.filter((e) => e.status !== "CANCELLED").map((e) => e.classId);

    const classes = await this.prisma.class.findMany({
      where: {
        OR: [
          { reviewStatus: "APPROVED", lifecycleStatus: { not: "DRAFT" } },
          { creatorId: { in: managers } },
          { id: { in: joinedClassIds } },
        ],
      },
      orderBy: { createdAt: "desc" },
      take: 500,
    });
    const classIds = classes.map((c) => c.id);
    const managedClassIds = classes.filter((c) => managers.includes(c.creatorId)).map((c) => c.id);
    const insideClassIds = [...new Set([...managedClassIds, ...joinedClassIds])];

    const [counts, sessions, reviews, managedEnrollments, materials, announcements, posts, notifications, payouts, orgAdmins] = await Promise.all([
      this.prisma.enrollment.groupBy({ by: ["classId"], where: { classId: { in: classIds }, status: { in: JOINED_STATUSES } }, _count: { _all: true } }),
      this.prisma.classSession.findMany({ where: { classId: { in: classIds } }, orderBy: [{ classId: "asc" }, { orderIndex: "asc" }] }),
      this.prisma.review.findMany({ where: { classId: { in: classIds } }, orderBy: { createdAt: "desc" } }),
      this.prisma.enrollment.findMany({ where: { classId: { in: managedClassIds } } }),
      this.prisma.material.findMany({ where: { classId: { in: insideClassIds } } }),
      this.prisma.announcement.findMany({ where: { classId: { in: insideClassIds } } }),
      this.prisma.forumPost.findMany({ where: { classId: { in: insideClassIds } }, orderBy: { createdAt: "asc" } }),
      this.prisma.notification.findMany({ where: { userId }, orderBy: { createdAt: "desc" }, take: 100 }),
      this.prisma.payout.findMany({ where: { organizerId: userId }, orderBy: { createdAt: "desc" } }),
      this.prisma.orgAdmin.findMany({ where: { OR: [{ organizerId: userId }, { email: me.email.toLowerCase() }] } }),
    ]);

    const enrollmentMap = new Map([...myEnrollments, ...managedEnrollments].map((e) => [e.id, e]));
    const enrollments = [...enrollmentMap.values()];
    const attendance = await this.prisma.attendance.findMany({ where: { enrollmentId: { in: enrollments.map((e) => e.id) } } });

    const userIds = new Set<string>([userId, ...classes.map((c) => c.creatorId), ...reviews.map((r) => r.userId), ...posts.map((p) => p.userId), ...enrollments.map((e) => e.userId)]);
    const users = await this.prisma.user.findMany({ where: { id: { in: [...userIds] } }, select: MOBILE_USER_SELECT });
    const countMap = new Map(counts.map((c) => [c.classId, c._count._all]));
    const insideSet = new Set(insideClassIds);

    return {
      serverTime: Date.now(),
      me: toUserDto(users.find((u) => u.id === userId)!, true),
      users: users.map((u) => toUserDto(u, u.id === userId)),
      classes: classes.map((c) => toClassDto(c, countMap.get(c.id) ?? 0, insideSet.has(c.id))),
      sessions: sessions.map(toSessionDto),
      enrollments: enrollments.map(toEnrollmentDto),
      attendance: attendance.map(toAttendanceDto),
      reviews: reviews.map(toReviewDto),
      materials: materials.map(toMaterialDto),
      announcements: announcements.map(toAnnouncementDto),
      posts: posts.map(toPostDto),
      notifications: notifications.map(toNotificationDto),
      payouts: payouts.map(toPayoutDto),
      orgAdmins: orgAdmins.map(toOrgAdminDto),
    };
  }

  // ------------------------------------------------------------------ profile

  async updateMe(userId: string, dto: UpdateMeDto) {
    await this.prisma.user.update({
      where: { id: userId },
      data: {
        fullName: dto.name?.trim(),
        campus: dto.university,
        faculty: dto.faculty,
        major: dto.major,
        semester: dto.semester != null ? String(dto.semester) : undefined,
        headline: dto.academicRole,
        interests: dto.interests,
        bio: dto.bio,
        portfolioUrl: dto.portfolioUrl,
        avatarUrl: dto.avatarUri,
        organizerType: dto.organizerType,
        organizationName: dto.organizationName,
        onboarded: dto.onboarded,
      },
    });
    return { success: true };
  }

  async requestCampusOtp(userId: string, emailInput: string) {
    const email = emailInput.trim().toLowerCase();
    if (!email.endsWith(".ac.id")) throw new BadRequestException("Gunakan email resmi kampus berakhiran .ac.id");
    const recent = await this.prisma.campusEmailOtp.count({ where: { userId, createdAt: { gt: new Date(Date.now() - 60_000) } } });
    if (recent > 0) throw new BadRequestException("Tunggu 1 menit sebelum meminta kode baru.");
    const otp = String(randomInt(100000, 1000000));
    await this.prisma.campusEmailOtp.create({ data: { userId, email, codeHash: sha256(`${userId}:${otp}`), expiresAt: new Date(Date.now() + OTP_TTL_MS) } });

    if (this.mail.isEmailConfigured()) {
      const user = await this.me(userId);
      await this.mail.sendNotificationEmail({
        to: email,
        recipientName: user.fullName,
        title: "Kode verifikasi StudMate",
        message: `Kode verifikasi email kampus kamu: ${otp}. Berlaku 10 menit.`,
      });
      return { success: true, delivery: "EMAIL" };
    }
    // Without a mail provider (local development) the code is delivered as an in-app notification.
    await this.notify([userId], { title: "Kode verifikasi StudMate", body: `Kode verifikasi email kampus ${email}: ${otp} (berlaku 10 menit)`, type: "OTP", link: "studmate://verify" });
    return { success: true, delivery: "IN_APP" };
  }

  async confirmCampusOtp(userId: string, otp: string) {
    const pending = await this.prisma.campusEmailOtp.findFirst({ where: { userId, consumedAt: null }, orderBy: { createdAt: "desc" } });
    if (!pending || pending.expiresAt < new Date()) throw new BadRequestException("Kode kedaluwarsa, minta kode baru.");
    if (pending.attempts >= 5) throw new BadRequestException("Terlalu banyak percobaan, minta kode baru.");
    if (pending.codeHash !== sha256(`${userId}:${otp}`)) {
      await this.prisma.campusEmailOtp.update({ where: { id: pending.id }, data: { attempts: { increment: 1 } } });
      throw new BadRequestException("Kode verifikasi salah.");
    }
    await this.prisma.$transaction([
      this.prisma.campusEmailOtp.update({ where: { id: pending.id }, data: { consumedAt: new Date() } }),
      this.prisma.user.update({ where: { id: userId }, data: { verificationStatus: "VERIFIED", verificationMethod: "CAMPUS_EMAIL", campusEmail: pending.email } }),
    ]);
    await this.notify([userId], { title: "Akun terverifikasi ✅", body: `Email kampus ${pending.email} berhasil diverifikasi. Badge Verified Campus aktif.`, type: "VERIFY" });
    return { success: true };
  }

  /** KTM review: approved automatically outside production (no admin reviewer in dev), otherwise left PENDING. */
  async submitKtm(userId: string, uri: string) {
    const autoApprove = process.env.NODE_ENV !== "production" || this.config.get<string>("DEMO_MODE") === "true";
    await this.prisma.user.update({
      where: { id: userId },
      data: { ktmUrl: uri, verificationMethod: "KTM", verificationStatus: autoApprove ? "VERIFIED" : "PENDING" },
    });
    await this.notify([userId], autoApprove
      ? { title: "KTM disetujui ✅", body: "Kartu Tanda Mahasiswa kamu telah ditinjau. Badge Verified Campus aktif.", type: "VERIFY" }
      : { title: "KTM sedang ditinjau", body: "Admin akan meninjau KTM kamu dalam 1×24 jam.", type: "VERIFY" });
    return { success: true, status: autoApprove ? "VERIFIED" : "PENDING" };
  }

  // ------------------------------------------------------------------ learner

  async enroll(userId: string, classId: string) {
    const me = await this.me(userId);
    const managers = await this.managerIds(me.id, me.email);
    const result = await this.prisma.$transaction(async (db) => {
      const cls = await db.class.findUnique({ where: { id: classId } });
      if (!cls) throw new NotFoundException("Kelas tidak ditemukan.");
      if (cls.lifecycleStatus !== "PUBLISHED" || cls.reviewStatus !== "APPROVED") throw new BadRequestException("Pendaftaran kelas ini sudah ditutup.");
      if (managers.includes(cls.creatorId)) throw new BadRequestException("Kamu adalah penyelenggara kelas ini.");
      const existing = await db.enrollment.findUnique({ where: { classId_userId: { classId, userId } } });
      if (existing && existing.status !== "CANCELLED") return { enrollment: existing, cls, activated: false };
      const taken = await db.enrollment.count({ where: { classId, status: { in: SEAT_STATUSES } } });
      if (taken >= (cls.maxQuota ?? 20)) throw new BadRequestException("Kuota kelas sudah penuh.");
      const now = new Date();
      const eb = cls.earlyBirdPrice != null ? Number(cls.earlyBirdPrice) : null;
      const base = Number(cls.price);
      const price = eb != null && cls.earlyBirdUntil && now <= cls.earlyBirdUntil && eb < base ? eb : base;
      const data = {
        status: price <= 0 ? "ACTIVE" : "PENDING_PAYMENT",
        amount: price,
        paymentStatus: price <= 0 ? "FREE" : "UNPAID",
        paymentMethod: null,
        paymentRef: null,
        paidAt: null,
      };
      const enrollment = existing
        ? await db.enrollment.update({ where: { id: existing.id }, data })
        : await db.enrollment.create({ data: { ...data, classId, userId, ticketCode: code("SM-") } });
      return { enrollment, cls, activated: price <= 0 };
    });
    if (result.activated) await this.onActivated(result.enrollment.id);
    return toEnrollmentDto(result.enrollment);
  }

  /** Simulated escrow checkout: marks the payment as held by the platform until the class finishes. */
  async pay(userId: string, enrollmentId: string, method: string) {
    const e = await this.prisma.enrollment.findUnique({ where: { id: enrollmentId } });
    if (!e || e.userId !== userId) throw new NotFoundException("Pendaftaran tidak ditemukan.");
    if (e.status !== "PENDING_PAYMENT") return toEnrollmentDto(e);
    const paid = await this.prisma.enrollment.update({
      where: { id: e.id },
      data: { status: "ACTIVE", paymentStatus: "HELD", paymentMethod: method, paymentRef: code("PAY-", 10), paidAt: new Date() },
    });
    await this.onActivated(paid.id);
    return toEnrollmentDto(paid);
  }

  private async onActivated(enrollmentId: string) {
    const e = await this.prisma.enrollment.findUniqueOrThrow({ where: { id: enrollmentId }, include: { class: true, user: { select: { fullName: true } } } });
    const amount = Math.round(Number(e.amount));
    const note = e.paymentStatus === "HELD" ? ` Pembayaran ${rupiah(amount)} diamankan escrow StudMate hingga kelas berjalan.` : "";
    await this.notify([e.userId], { title: "Pendaftaran berhasil 🎉", body: `Kamu terdaftar di ${e.class.title}.${note}`, type: "ENROLL", link: `studmate://hub/${e.classId}` });
    await this.notify([e.class.creatorId], { title: "Peserta baru", body: `${e.user.fullName} mendaftar di ${e.class.title}.`, type: "ENROLL", link: `studmate://manage/${e.classId}` });
  }

  async cancel(userId: string, enrollmentId: string) {
    const e = await this.prisma.enrollment.findUnique({ where: { id: enrollmentId }, include: { class: { select: { title: true } } } });
    if (!e || e.userId !== userId) throw new NotFoundException("Pendaftaran tidak ditemukan.");
    if (await this.prisma.classSession.count({ where: { classId: e.classId, isDone: true } })) {
      throw new BadRequestException("Kelas sudah berjalan, pendaftaran tidak dapat dibatalkan.");
    }
    const refunded = e.paymentStatus === "HELD";
    await this.prisma.enrollment.update({ where: { id: e.id }, data: { status: "CANCELLED", paymentStatus: refunded ? "REFUNDED" : e.paymentStatus } });
    if (refunded) {
      await this.notify([userId], { title: "Dana dikembalikan", body: `Dana ${rupiah(Math.round(Number(e.amount)))} untuk ${e.class.title} dikembalikan dari escrow.`, type: "PAYMENT", link: `studmate://class/${e.classId}` });
    }
    return { success: true };
  }

  async claimCertificate(userId: string, enrollmentId: string) {
    const e = await this.prisma.enrollment.findUnique({ where: { id: enrollmentId }, include: { class: true, attendances: true } });
    if (!e || e.userId !== userId) throw new NotFoundException("Pendaftaran tidak ditemukan.");
    if (e.certificateId) return toEnrollmentDto(e);
    const sessions = await this.prisma.classSession.findMany({ where: { classId: e.classId }, select: { isDone: true } });
    const done = sessions.filter((s) => s.isDone).length;
    const pct = sessions.length ? Math.floor((e.attendances.length * 100) / sessions.length) : 0;
    if (!e.class.hasCertificate) throw new BadRequestException("Kelas ini tidak menyediakan sertifikat.");
    if (done < sessions.length || sessions.length === 0) throw new BadRequestException(`Sertifikat terbit setelah semua sesi selesai (${done}/${sessions.length}).`);
    if (pct < e.class.minAttendancePercent) throw new BadRequestException(`Kehadiran ${pct}% belum memenuhi minimal ${e.class.minAttendancePercent}%.`);
    const issued = await this.prisma.enrollment.update({ where: { id: e.id }, data: { certificateId: code("SMC-", 10), certificateIssuedAt: new Date() } });
    await this.notify([userId], { title: "Sertifikat diterbitkan 🎓", body: `Selamat! Kehadiranmu ${pct}% di ${e.class.title}. E-Sertifikat digitalmu telah terbit.`, type: "CERTIFICATE", link: `studmate://hub/${e.classId}` });
    return toEnrollmentDto(issued);
  }

  async review(userId: string, classId: string, dto: MobileReviewDto) {
    const e = await this.prisma.enrollment.findUnique({ where: { classId_userId: { classId, userId } }, include: { attendances: { take: 1 }, class: { select: { title: true, creatorId: true } } } });
    if (!e) throw new BadRequestException("Kamu belum terdaftar di kelas ini.");
    if (!e.attendances.length) throw new BadRequestException("Ulasan hanya untuk peserta yang terverifikasi hadir.");
    await this.prisma.review.upsert({
      where: { userId_classId: { userId, classId } },
      create: { userId, classId, rating: dto.rating, comment: dto.comment.trim() },
      update: { rating: dto.rating, comment: dto.comment.trim() },
    });
    await this.notify([e.class.creatorId], { title: `Ulasan baru ⭐ ${dto.rating}`, body: `"${dto.comment.trim().slice(0, 80)}" — ${e.class.title}`, type: "REVIEW", link: `studmate://manage/${classId}` });
    return { success: true };
  }

  async post(userId: string, classId: string, dto: ForumPostDto) {
    const me = await this.me(userId);
    const cls = await this.prisma.class.findUnique({ where: { id: classId }, select: { id: true, title: true, creatorId: true } });
    if (!cls) throw new NotFoundException("Kelas tidak ditemukan.");
    const isManager = (await this.managerIds(me.id, me.email)).includes(cls.creatorId);
    const joined = await this.prisma.enrollment.count({ where: { classId, userId, status: { in: JOINED_STATUSES } } });
    if (!isManager && !joined) throw new ForbiddenException("Diskusi hanya untuk peserta kelas.");
    let parentAuthor: string | null = null;
    if (dto.parentId) {
      const parent = await this.prisma.forumPost.findUnique({ where: { id: dto.parentId }, select: { classId: true, userId: true } });
      if (!parent || parent.classId !== classId) throw new BadRequestException("Diskusi yang dibalas tidak ditemukan.");
      parentAuthor = parent.userId;
    }
    await this.prisma.forumPost.create({ data: { classId, userId, parentId: dto.parentId ?? null, content: dto.content.trim() } });
    const snippet = dto.content.trim().slice(0, 80);
    if (parentAuthor && parentAuthor !== userId) {
      await this.notify([parentAuthor], { title: "Balasan diskusi", body: `${me.fullName}: ${snippet}`, type: "FORUM", link: `studmate://hub/${classId}` });
    } else if (!dto.parentId && userId !== cls.creatorId) {
      await this.notify([cls.creatorId], { title: `Pertanyaan baru di ${cls.title}`, body: `${me.fullName}: ${snippet}`, type: "FORUM", link: `studmate://manage/${classId}` });
    }
    return { success: true };
  }

  async readAll(userId: string) {
    await this.prisma.notification.updateMany({ where: { userId, isRead: false }, data: { isRead: true } });
    return { success: true };
  }

  // ------------------------------------------------------------------ organizer

  async upsertClass(userId: string, dto: UpsertClassDto) {
    const me = await this.me(userId);
    if (!dto.sessions.length) throw new BadRequestException("Minimal sediakan 1 pertemuan/sesi.");
    const existing = await this.prisma.class.findUnique({ where: { id: dto.id } });
    if (existing && !(await this.managerIds(me.id, me.email)).includes(existing.creatorId)) {
      throw new ForbiddenException("Kamu bukan penyelenggara kelas ini.");
    }
    const sorted = [...dto.sessions].sort((a, b) => a.startAt - b.startAt);
    const startsAt = new Date(sorted[0].startAt);
    const endsAt = new Date(Math.max(...sorted.map((s) => s.startAt + s.durationMinutes * 60_000)));
    const fields = {
      title: dto.title.trim(),
      description: dto.description.trim(),
      shortDescription: dto.topicSummary?.trim() || null,
      tutorGrade: gradeFromApp(dto.courseGrade),
      category: CATEGORY_LABELS[dto.category] ?? dto.category,
      type: dto.programType === "BOOTCAMP" ? ("BOOTCAMP" as const) : ("PEER_TUTORING" as const),
      programType: dto.programType,
      format: dto.format,
      tags: dto.tags ?? [],
      bannerUrl: dto.coverUri || null,
      coverStyle: dto.coverStyle ?? 0,
      campusTarget: dto.university,
      location: dto.location?.trim() || null,
      meetingLink: dto.meetingLink?.trim() || null,
      price: dto.price,
      earlyBirdPrice: dto.earlyBirdPrice ?? null,
      earlyBirdUntil: dto.earlyBirdUntil ? new Date(dto.earlyBirdUntil) : null,
      maxQuota: dto.quota,
      hasCertificate: dto.hasCertificate,
      minAttendancePercent: dto.minAttendancePercent,
      facilities: dto.benefits ?? [],
      startsAt,
      endsAt,
      lifecycleStatus: dto.publish ? "PUBLISHED" : existing?.lifecycleStatus === "COMPLETED" ? "COMPLETED" : "DRAFT",
    };

    await this.prisma.$transaction(async (db) => {
      if (existing) {
        await db.class.update({ where: { id: dto.id }, data: fields });
      } else {
        await db.class.create({ data: { ...fields, id: dto.id, slug: slugify(dto.title), creatorId: me.id, reviewStatus: "APPROVED" } });
      }
      const current = await db.classSession.findMany({ where: { classId: dto.id }, select: { id: true } });
      const keep = new Set(sorted.map((s) => s.id).filter((id): id is string => !!id));
      const removed = current.filter((s) => !keep.has(s.id)).map((s) => s.id);
      if (removed.length) await db.classSession.deleteMany({ where: { id: { in: removed } } });
      const currentIds = new Set(current.map((s) => s.id));
      for (const [index, s] of sorted.entries()) {
        const data = { orderIndex: index + 1, title: s.title.trim(), description: s.description?.trim() || null, startsAt: new Date(s.startAt), durationMinutes: s.durationMinutes };
        if (s.id && currentIds.has(s.id)) {
          await db.classSession.update({ where: { id: s.id }, data });
        } else {
          if (s.id && (await db.classSession.findUnique({ where: { id: s.id }, select: { id: true } }))) {
            throw new BadRequestException("ID sesi sudah dipakai kelas lain.");
          }
          await db.classSession.create({ data: { ...data, id: s.id || undefined, classId: dto.id } });
        }
      }
    });
    return { id: dto.id };
  }

  async deleteClass(userId: string, classId: string) {
    await this.managedClass(userId, classId);
    if (await this.prisma.enrollment.count({ where: { classId, status: { in: SEAT_STATUSES } } })) {
      throw new BadRequestException("Tidak dapat menghapus kelas yang sudah memiliki peserta terdaftar.");
    }
    await this.prisma.class.delete({ where: { id: classId } });
    return { success: true };
  }

  async checkIn(userId: string, classId: string, dto: CheckInDto) {
    const { cls } = await this.managedClass(userId, classId);
    const ticket = dto.ticket.trim().replace(/^studmate:\/\/ticket\//, "").trim();
    const e = await this.prisma.enrollment.findUnique({ where: { ticketCode: ticket }, include: { user: { select: { id: true, fullName: true } } } });
    if (!e) throw new NotFoundException(`Tiket '${ticket}' tidak ditemukan.`);
    if (e.classId !== classId) throw new BadRequestException("Tiket ini untuk kelas lain.");
    if (!JOINED_STATUSES.includes(e.status)) throw new BadRequestException(`Status tiket ${e.status} (belum aktif).`);
    const session = await this.prisma.classSession.findUnique({ where: { id: dto.sessionId } });
    if (!session || session.classId !== classId) throw new BadRequestException("Sesi tidak ditemukan di kelas ini.");
    const already = await this.prisma.attendance.findUnique({ where: { enrollmentId_sessionId: { enrollmentId: e.id, sessionId: session.id } } });
    if (!already) {
      await this.prisma.attendance.create({ data: { enrollmentId: e.id, sessionId: session.id, method: "QR" } });
      await this.notify([e.userId], { title: "Presensi Berhasil ✅", body: `Kehadiranmu di ${session.title} (${cls.title}) telah dicatat.`, type: "ATTENDANCE", link: `studmate://hub/${classId}` });
    }
    return { userId: e.user.id, name: e.user.fullName, enrollmentId: e.id, ticketCode: e.ticketCode, alreadyCheckedIn: !!already };
  }

  async toggleAttendance(userId: string, dto: ToggleAttendanceDto) {
    const e = await this.prisma.enrollment.findUnique({ where: { id: dto.enrollmentId }, select: { classId: true } });
    if (!e) throw new NotFoundException("Pendaftaran tidak ditemukan.");
    await this.managedClass(userId, e.classId);
    const session = await this.prisma.classSession.findUnique({ where: { id: dto.sessionId }, select: { classId: true } });
    if (!session || session.classId !== e.classId) throw new BadRequestException("Sesi tidak ditemukan di kelas ini.");
    const key = { enrollmentId_sessionId: { enrollmentId: dto.enrollmentId, sessionId: dto.sessionId } };
    if (dto.attended) {
      await this.prisma.attendance.upsert({ where: key, create: { enrollmentId: dto.enrollmentId, sessionId: dto.sessionId, method: "MANUAL" }, update: {} });
    } else {
      await this.prisma.attendance.deleteMany({ where: { enrollmentId: dto.enrollmentId, sessionId: dto.sessionId } });
    }
    return { success: true };
  }

  /** Marking the last session done completes the class and releases escrow to the organizer. */
  async setSessionDone(userId: string, sessionId: string, done: boolean) {
    const session = await this.prisma.classSession.findUnique({ where: { id: sessionId }, select: { classId: true } });
    if (!session) throw new NotFoundException("Sesi tidak ditemukan.");
    const { cls } = await this.managedClass(userId, session.classId);
    const completed = await this.prisma.$transaction(async (db) => {
      await db.classSession.update({ where: { id: sessionId }, data: { isDone: done } });
      const all = await db.classSession.findMany({ where: { classId: cls.id }, select: { isDone: true } });
      if (!all.length || !all.every((s) => s.isDone)) return false;
      if (cls.lifecycleStatus === "PUBLISHED") await db.class.update({ where: { id: cls.id }, data: { lifecycleStatus: "COMPLETED" } });
      await db.enrollment.updateMany({ where: { classId: cls.id, paymentStatus: "HELD" }, data: { paymentStatus: "RELEASED", status: "COMPLETED" } });
      await db.enrollment.updateMany({ where: { classId: cls.id, status: "ACTIVE" }, data: { status: "COMPLETED" } });
      return true;
    });
    if (completed) {
      await this.notify([cls.creatorId], { title: "Kelas Selesai & Dana Dicairkan 💰", body: `Semua sesi ${cls.title} telah selesai. Dana escrow diteruskan ke saldo dompetmu.`, type: "PAYOUT", link: `studmate://manage/${cls.id}` });
    }
    return { success: true, classCompleted: completed };
  }

  async announce(userId: string, classId: string, dto: AnnouncementDto) {
    const { cls } = await this.managedClass(userId, classId);
    await this.prisma.announcement.create({ data: { classId, title: dto.title.trim(), message: dto.message.trim() } });
    await this.notify(await this.attendeeIds(classId), { title: `📢 ${cls.title}: ${dto.title.trim()}`, body: dto.message.trim(), type: "ANNOUNCEMENT", link: `studmate://hub/${classId}` });
    return { success: true };
  }

  async addMaterial(userId: string, classId: string, dto: MaterialDto) {
    const { cls } = await this.managedClass(userId, classId);
    await this.prisma.material.create({ data: { classId, title: dto.title.trim(), type: dto.type, uri: dto.uri.trim() } });
    await this.notify(await this.attendeeIds(classId), { title: "Materi baru diunggah 📄", body: `${dto.title.trim()} telah ditambahkan pada kelas ${cls.title}`, type: "MATERIAL", link: `studmate://hub/${classId}` });
    return { success: true };
  }

  async deleteMaterial(userId: string, materialId: string) {
    const m = await this.prisma.material.findUnique({ where: { id: materialId }, select: { classId: true } });
    if (!m) throw new NotFoundException("Materi tidak ditemukan.");
    await this.managedClass(userId, m.classId);
    await this.prisma.material.delete({ where: { id: materialId } });
    return { success: true };
  }

  private async availableBalance(organizerId: string) {
    const [released, withdrawn] = await Promise.all([
      this.prisma.enrollment.aggregate({ where: { class: { creatorId: organizerId }, paymentStatus: "RELEASED" }, _sum: { amount: true } }),
      this.prisma.payout.aggregate({ where: { organizerId, status: "SUCCESS" }, _sum: { amount: true } }),
    ]);
    const net = Math.floor((Number(released._sum.amount ?? 0) * (100 - PLATFORM_FEE_PERCENT)) / 100);
    return Math.max(0, net - Number(withdrawn._sum.amount ?? 0));
  }

  async requestPayout(userId: string, dto: PayoutDto) {
    if (dto.amount < MIN_PAYOUT) throw new BadRequestException("Minimal penarikan saldo adalah Rp20.000.");
    const available = await this.availableBalance(userId);
    if (dto.amount > available) throw new BadRequestException(`Saldo tidak mencukupi (Tersedia: ${rupiah(available)}).`);
    const payout = await this.prisma.payout.create({ data: { organizerId: userId, amount: dto.amount, destination: dto.destination.trim(), accountNumber: dto.accountNumber.trim(), status: "SUCCESS" } });
    await this.notify([userId], { title: "Pencairan Dana Diproses 💸", body: `Penarikan ${rupiah(dto.amount)} ke ${payout.destination} (${payout.accountNumber}) telah dikirim.`, type: "PAYOUT" });
    return toPayoutDto(payout);
  }

  async addOrgAdmin(userId: string, emailInput: string) {
    const email = emailInput.trim().toLowerCase();
    const me = await this.me(userId);
    if (email === me.email.toLowerCase()) throw new BadRequestException("Kamu sudah menjadi pemilik akun organisasi ini.");
    await this.prisma.orgAdmin.upsert({ where: { organizerId_email: { organizerId: userId, email } }, create: { organizerId: userId, email }, update: {} });
    return { success: true };
  }

  async removeOrgAdmin(userId: string, adminId: string) {
    const admin = await this.prisma.orgAdmin.findUnique({ where: { id: adminId } });
    if (!admin || admin.organizerId !== userId) throw new NotFoundException("Admin tidak ditemukan.");
    await this.prisma.orgAdmin.delete({ where: { id: adminId } });
    return { success: true };
  }
}
