import type { Prisma } from "../generated/prisma/client.js";

/**
 * Shapes returned to the StudMate Android app. Field names mirror the app's Room
 * entities so the client can store them without extra translation. Timestamps are
 * epoch milliseconds and money is a whole-rupiah number.
 */

export const CATEGORY_LABELS: Record<string, string> = {
  ACADEMIC: "Akademik/Matkul",
  TECH: "Tech & Digital",
  BUSINESS: "Bisnis",
  LANGUAGE: "Bahasa",
  DESIGN: "Desain",
  CAREER: "Karir",
};

/** Maps the stored category text (an app label or a Nexiera web category) to an app enum name. */
export function categoryFromStored(value: string | null | undefined): string {
  if (!value) return "ACADEMIC";
  const byLabel = Object.entries(CATEGORY_LABELS).find(([, label]) => label === value);
  if (byLabel) return byLabel[0];
  if (value in CATEGORY_LABELS) return value;
  const lower = value.toLowerCase();
  if (lower.includes("teknologi") || lower.includes("tech") || lower.includes("digital")) return "TECH";
  if (lower.includes("bisnis") || lower.includes("ekonomi")) return "BUSINESS";
  if (lower.includes("bahasa")) return "LANGUAGE";
  if (lower.includes("desain")) return "DESIGN";
  if (lower.includes("karir") || lower.includes("karier")) return "CAREER";
  return "ACADEMIC";
}

export function gradeToApp(grade: string | null | undefined): string {
  if (grade === "A_MINUS") return "A-";
  if (grade === "B_PLUS") return "B+";
  return "A";
}

export function gradeFromApp(grade: string | undefined): "A" | "A_MINUS" | "B_PLUS" {
  if (grade === "A-") return "A_MINUS";
  if (grade === "B+") return "B_PLUS";
  return "A";
}

const ms = (d: Date | null | undefined) => (d ? d.getTime() : null);
const num = (d: Prisma.Decimal | number | null | undefined) => (d == null ? null : Math.round(Number(d)));
const strList = (value: unknown): string[] => (Array.isArray(value) ? value.filter((v): v is string => typeof v === "string") : []);

export const MOBILE_USER_SELECT = {
  id: true,
  email: true,
  password: true,
  fullName: true,
  avatarUrl: true,
  headline: true,
  bio: true,
  campus: true,
  major: true,
  semester: true,
  organizationName: true,
  createdAt: true,
  faculty: true,
  interests: true,
  portfolioUrl: true,
  verificationStatus: true,
  verificationMethod: true,
  campusEmail: true,
  ktmUrl: true,
  organizerType: true,
  onboarded: true,
} as const;

export type MobileUserRow = Prisma.UserGetPayload<{ select: typeof MOBILE_USER_SELECT }>;

/** `self` controls whether private fields (email, KTM, campus email) are included. */
export function toUserDto(u: MobileUserRow, self: boolean) {
  const semester = Number.parseInt(u.semester ?? "", 10);
  return {
    id: u.id,
    name: u.fullName,
    email: self ? u.email : "",
    authProvider: u.password ? "EMAIL" : "GOOGLE",
    university: u.campus ?? "",
    faculty: u.faculty ?? "",
    major: u.major ?? "",
    semester: Number.isFinite(semester) ? semester : 1,
    academicRole: u.headline ?? "Mahasiswa",
    interests: strList(u.interests),
    bio: u.bio ?? "",
    portfolioUrl: u.portfolioUrl ?? "",
    avatarUri: u.avatarUrl ?? null,
    verificationStatus: u.verificationStatus || "NONE",
    verificationMethod: u.verificationMethod ?? null,
    campusEmail: self ? u.campusEmail ?? null : null,
    ktmUri: self ? u.ktmUrl ?? null : null,
    organizerType: u.organizerType || "INDIVIDUAL",
    organizationName: u.organizationName ?? "",
    onboarded: u.onboarded,
    joinedAt: u.createdAt.getTime(),
  };
}

export type ClassRow = Prisma.ClassGetPayload<object>;

export function toClassDto(c: ClassRow, enrolledCount: number, canSeeMeetingLink: boolean) {
  return {
    id: c.id,
    organizerId: c.creatorId,
    title: c.title,
    description: c.description,
    topicSummary: c.shortDescription ?? "",
    courseGrade: gradeToApp(c.tutorGrade),
    category: categoryFromStored(c.category),
    programType: c.programType || (c.type === "BOOTCAMP" ? "BOOTCAMP" : "STUDY_GROUP"),
    format: c.format || "ONLINE",
    tags: strList(c.tags),
    coverUri: c.bannerUrl ?? null,
    coverStyle: c.coverStyle,
    university: c.campusTarget ?? "",
    location: c.location ?? c.meetingPlatform ?? "",
    meetingLink: canSeeMeetingLink ? c.meetingLink ?? "" : "",
    price: num(c.price) ?? 0,
    earlyBirdPrice: num(c.earlyBirdPrice),
    earlyBirdUntil: ms(c.earlyBirdUntil),
    quota: c.maxQuota ?? 20,
    hasCertificate: c.hasCertificate,
    minAttendancePercent: c.minAttendancePercent,
    benefits: strList(c.facilities),
    status: c.lifecycleStatus || "PUBLISHED",
    createdAt: c.createdAt.getTime(),
    startAt: ms(c.startsAt) ?? 0,
    endAt: ms(c.endsAt) ?? ms(c.startsAt) ?? 0,
    enrolledCount,
  };
}

export function toSessionDto(s: Prisma.ClassSessionGetPayload<object>) {
  return {
    id: s.id,
    classId: s.classId,
    orderIndex: s.orderIndex,
    title: s.title,
    description: s.description ?? "",
    startAt: s.startsAt.getTime(),
    durationMinutes: s.durationMinutes,
    isDone: s.isDone,
  };
}

export function toEnrollmentDto(e: Prisma.EnrollmentGetPayload<object>) {
  return {
    id: e.id,
    classId: e.classId,
    userId: e.userId,
    status: e.status,
    amount: num(e.amount) ?? 0,
    paymentMethod: e.paymentMethod ?? null,
    paymentStatus: e.paymentStatus,
    paymentRef: e.paymentRef ?? null,
    ticketCode: e.ticketCode,
    createdAt: e.createdAt.getTime(),
    paidAt: ms(e.paidAt),
    certificateId: e.certificateId ?? null,
    certificateIssuedAt: ms(e.certificateIssuedAt),
  };
}

export function toAttendanceDto(a: Prisma.AttendanceGetPayload<object>) {
  return { enrollmentId: a.enrollmentId, sessionId: a.sessionId, checkedInAt: a.checkedInAt.getTime(), method: a.method };
}

export function toReviewDto(r: Prisma.ReviewGetPayload<object>) {
  return { id: r.id, classId: r.classId, userId: r.userId, rating: r.rating, comment: r.comment ?? "", createdAt: r.createdAt.getTime() };
}

export function toMaterialDto(m: Prisma.MaterialGetPayload<object>) {
  return { id: m.id, classId: m.classId, title: m.title, type: m.type, uri: m.uri, createdAt: m.createdAt.getTime() };
}

export function toPostDto(p: Prisma.ForumPostGetPayload<object>) {
  return { id: p.id, classId: p.classId, userId: p.userId, parentId: p.parentId ?? null, content: p.content, createdAt: p.createdAt.getTime() };
}

export function toAnnouncementDto(a: Prisma.AnnouncementGetPayload<object>) {
  return { id: a.id, classId: a.classId, title: a.title, message: a.message, createdAt: a.createdAt.getTime() };
}

const CLASS_LINK = /^studmate:\/\/(?:hub|class|manage)\/([A-Za-z0-9_-]+)/;

export function toNotificationDto(n: Prisma.NotificationGetPayload<object>) {
  return {
    id: n.id,
    userId: n.userId,
    title: n.title,
    body: n.message,
    classId: n.linkUrl?.match(CLASS_LINK)?.[1] ?? null,
    type: n.type,
    deepLink: n.linkUrl ?? null,
    createdAt: n.createdAt.getTime(),
    isRead: n.isRead,
  };
}

export function toPayoutDto(p: Prisma.PayoutGetPayload<object>) {
  return {
    id: p.id,
    organizerId: p.organizerId,
    amount: num(p.amount) ?? 0,
    destination: p.destination,
    accountNumber: p.accountNumber,
    status: p.status,
    createdAt: p.createdAt.getTime(),
  };
}

export function toOrgAdminDto(a: Prisma.OrgAdminGetPayload<object>) {
  return { id: a.id, organizerId: a.organizerId, email: a.email, addedAt: a.addedAt.getTime() };
}
