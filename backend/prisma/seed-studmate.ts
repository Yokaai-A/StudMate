/**
 * Demo data for the StudMate Android app (ported from the app's former local SeedData).
 * Idempotent: rows are upserted by fixed ids. All demo accounts share the password below.
 *
 *   npm run prisma:seed:studmate
 */
import "dotenv/config";
import bcrypt from "bcryptjs";
import { PrismaPg } from "@prisma/adapter-pg";
import { PrismaClient } from "../src/generated/prisma/client.js";

const DEMO_PASSWORD = process.env.STUDMATE_DEMO_PASSWORD || "studmate123";
const prisma = new PrismaClient({ adapter: new PrismaPg({ connectionString: process.env.DATABASE_URL! }) });

const HOUR = 3600_000;
const DAY = 24 * HOUR;
const now = Date.now();
const at = (offset: number) => new Date(now + offset);

const LABEL: Record<string, string> = { ACADEMIC: "Akademik/Matkul", TECH: "Tech & Digital", BUSINESS: "Bisnis" };

interface SeedUser {
  id: string; name: string; email: string; university: string; faculty: string; major: string; semester: number;
  role: string; interests: string[]; bio: string; portfolio: string; method: string; orgType?: string; orgName?: string; joinedDaysAgo: number;
}

const users: SeedUser[] = [
  { id: "user-learner-demo", name: "Rian Pratama", email: "rian.pratama@ui.ac.id", university: "Universitas Indonesia", faculty: "Fakultas Ilmu Komputer", major: "Teknik Informatika", semester: 4, role: "Mahasiswa Aktif", interests: ["Struktur Data", "Kalkulus Dasar", "Basis Data", "Algoritma dan Pemrograman"], bio: "Mahasiswa semester 4 yang aktif mencari pendampingan mata kuliah komputasi.", portfolio: "https://github.com/rian-pratama", method: "CAMPUS_EMAIL", joinedDaysAgo: 90 },
  { id: "user-tutor-raka", name: "Raka Pratama", email: "raka.pratama@ui.ac.id", university: "Universitas Indonesia", faculty: "Fakultas Ilmu Komputer", major: "Teknik Informatika", semester: 6, role: "Asisten Dosen", interests: ["Struktur Data", "Algoritma dan Pemrograman", "Basis Data"], bio: "Asisten Dosen mata kuliah Struktur Data Fasilkom UI. Peraih Nilai A pada Struktur Data dan Algoritma.", portfolio: "https://linkedin.com/in/rakapratama-ui", method: "CAMPUS_EMAIL", joinedDaysAgo: 180 },
  { id: "user-tutor-nadya", name: "Nadya Putri", email: "nadya.putri@itb.ac.id", university: "Institut Teknologi Bandung", faculty: "Sekolah Teknik Elektro dan Informatika", major: "Teknik Informatika", semester: 6, role: "Asisten Praktikum", interests: ["Kalkulus Dasar", "Matematika Diskrit", "Aljabar Linear Elementer"], bio: "Asisten Praktikum Matematika Dasar ITB. Menguasai konsep visual kalkulus dan penyelesaian soal analitik.", portfolio: "https://linkedin.com/in/nadyaputri-itb", method: "CAMPUS_EMAIL", joinedDaysAgo: 140 },
  { id: "user-tutor-dimas", name: "Dimas Arya", email: "dimas.arya@student.ub.ac.id", university: "Universitas Brawijaya", faculty: "Fakultas Ilmu Komputer", major: "Teknik Informatika", semester: 6, role: "Peer Tutor", interests: ["Struktur Data", "Akuntansi Keuangan Menengah", "Basis Data"], bio: "Tutor sebaya aktif FILKOM UB. Mengajarkan Struktur Data dan Akuntansi Dasar dengan studi kasus visual.", portfolio: "https://linkedin.com/in/dimas-arya-ub", method: "CAMPUS_EMAIL", joinedDaysAgo: 45 },
  { id: "user-tutor-sarah", name: "Sarah Nadya", email: "sarah.nadya@mail.ugm.ac.id", university: "Universitas Gadjah Mada", faculty: "Fakultas Matematika dan IPA", major: "Statistika", semester: 6, role: "Asisten Praktikum", interests: ["Statistika dan Probabilitas", "Kalkulus Dasar", "Metode Numerik"], bio: "Asisten Praktikum Statistika UGM. Peraih medali perak olimpiade sains mahasiswa.", portfolio: "https://sarahnadya.notion.site", method: "KTM", joinedDaysAgo: 120 },
  { id: "user-tutor-ahmad", name: "Ahmad Fauzi", email: "ahmad.fauzi@itb.ac.id", university: "Institut Teknologi Bandung", faculty: "Sekolah Teknik Elektro dan Informatika", major: "Teknik Informatika", semester: 8, role: "Asisten Dosen", interests: ["Basis Data", "Sistem Operasi", "Jaringan Komputer"], bio: "Asisten Dosen Basis Data ITB. Menguasai SQL kompleks, normalisasi schema, dan relasional aljabar.", portfolio: "https://linkedin.com/in/ahmadfauzi-itb", method: "CAMPUS_EMAIL", joinedDaysAgo: 200 },
  { id: "user-org-ui", name: "BEM Fasilkom UI", email: "akademik@fasilkom.ui.ac.id", university: "Universitas Indonesia", faculty: "Fakultas Ilmu Komputer", major: "Ilmu Komputer", semester: 6, role: "Himpunan Mahasiswa", interests: ["Struktur Data", "Algoritma dan Pemrograman", "Basis Data"], bio: "Departemen Akademik BEM Fasilkom UI. Menyelenggarakan pendampingan resmi mata kuliah wajib fakultas.", portfolio: "https://bem.cs.ui.ac.id", method: "CAMPUS_EMAIL", orgType: "ORGANIZATION", orgName: "BEM Fasilkom UI", joinedDaysAgo: 220 },
];

interface SeedClass {
  id: string; organizer: string; title: string; description: string; topic: string; category: string; programType: string; format: string;
  tags: string[]; coverStyle: number; university: string; location: string; meetingLink: string; price: number; earlyBird?: [number, number];
  quota: number; certificate: boolean; minAttendance: number; benefits: string[]; createdDaysAgo: number; start: number; end: number;
  sessions: [string, string, string, number, number, boolean][];
}

const classes: SeedClass[] = [
  { id: "cls-strukdat-raka", organizer: "user-tutor-raka", title: "Struktur Data", description: "Pendampingan intensif mata kuliah Struktur Data. Membahas representasi memori, Tree traversal, Graph algorithms, dan analisis kompleksitas waktu/ruang (Big-O).", topic: "Tree, Graph, & Analisis Kompleksitas", category: "TECH", programType: "STUDY_GROUP", format: "OFFLINE", tags: ["Struktur Data", "Tree", "Graph", "Algoritma"], coverStyle: 0, university: "Universitas Indonesia", location: "Lab Komputer Gedung B, Fasilkom UI", meetingLink: "", price: 25_000, quota: 20, certificate: true, minAttendance: 75, benefits: ["Rangkuman Materi PDF", "Latihan Soal & Pembahasan Coding", "Sesi Diskusi Tatap Muka"], createdDaysAgo: 10, start: 3 * DAY + 2 * HOUR, end: 14 * DAY,
    sessions: [["sr-1", "Pengantar Pointer & Linked List", "Review implementasi memori dinamis dan linked list.", 3 * DAY + 2 * HOUR, 90, false], ["sr-2", "Binary Search Tree & Balancing", "Konsep AVL Tree dan Red-Black Tree.", 7 * DAY + 2 * HOUR, 90, false], ["sr-3", "Graph Traversal: BFS vs DFS", "Aplikasi pencarian jalur terpendek dan deteksi siklus.", 11 * DAY + 2 * HOUR, 90, false], ["sr-4", "Bedah Soal Ujian & Analisis Kompleksitas", "Membahas 10 tipe soal ujian tersulit.", 14 * DAY + 2 * HOUR, 120, false]] },
  { id: "cls-kalkulus-nadya", organizer: "user-tutor-nadya", title: "Kalkulus Dasar", description: "Pendampingan konsep kalkulus untuk mahasiswa tingkat pertama. Bedah tuntas konsep intuitif limit, turunan implisit, integral tentu, dan aplikasinya.", topic: "Limit, Turunan, & Aplikasi Integral", category: "ACADEMIC", programType: "TUTORING", format: "ONLINE", tags: ["Kalkulus", "Limit", "Turunan", "Integral"], coverStyle: 1, university: "Institut Teknologi Bandung", location: "Google Meet Online", meetingLink: "https://meet.google.com/studmate-kalkulus", price: 20_000, earlyBird: [15_000, 2 * DAY], quota: 25, certificate: true, minAttendance: 75, benefits: ["Ringkasan Rumus PDF", "Rekaman Sesi Google Meet", "Review Tugas Mandiri"], createdDaysAgo: 12, start: 4 * DAY + 5.5 * HOUR, end: 12 * DAY,
    sessions: [["sk-1", "Limit Fungsi & Kekontinuan", "Teorema limit, limit tak hingga, dan kontinuitas.", 4 * DAY + 5.5 * HOUR, 90, false], ["sk-2", "Turunan & Aturan Rantai", "Laju yang berkaitan dan aproksimasi linear.", 8 * DAY + 5.5 * HOUR, 90, false], ["sk-3", "Integral Tentu & Aplikasi Luas Daerah", "Teknik substitusi dan integral parsial.", 12 * DAY + 5.5 * HOUR, 120, false]] },
  { id: "cls-strukdat-dimas", organizer: "user-tutor-dimas", title: "Struktur Data", description: "Kelas pendampingan Struktur Data dengan fokus implementasi kode program, binary search tree, heap, dan graph traversal secara interaktif.", topic: "Binary Search Tree & Graph Traversal", category: "TECH", programType: "STUDY_GROUP", format: "ONLINE", tags: ["Struktur Data", "BST", "Graph Traversal"], coverStyle: 2, university: "Universitas Brawijaya", location: "Zoom Meeting", meetingLink: "https://zoom.us/j/dimas-strukdat", price: 20_000, quota: 30, certificate: true, minAttendance: 75, benefits: ["Source Code Lengkap", "Sesi Q&A Live", "E-Sertifikat"], createdDaysAgo: 6, start: 5 * DAY + 5 * HOUR, end: 15 * DAY,
    sessions: [["sd-1", "Binary Search Tree & Operasi Dasar", "Insert, delete, dan searching pada BST.", 5 * DAY + 5 * HOUR, 90, false], ["sd-2", "Graph Representation & Traversal", "Adjacency matrix vs list, BFS dan DFS.", 9 * DAY + 5 * HOUR, 90, false]] },
  { id: "cls-basisdata-ahmad", organizer: "user-tutor-ahmad", title: "Basis Data", description: "Memahami perancangan ERD, normalisasi 1NF hingga BCNF, serta penulisan SQL query kompleks dengan JOIN, subquery, dan indexing.", topic: "Normalisasi, Relational Algebra, SQL Query Lanjut", category: "TECH", programType: "WORKSHOP", format: "ONLINE", tags: ["Basis Data", "SQL", "Normalisasi", "ERD"], coverStyle: 3, university: "Institut Teknologi Bandung", location: "Google Meet", meetingLink: "https://meet.google.com/studmate-db", price: 30_000, quota: 30, certificate: true, minAttendance: 75, benefits: ["Cheat Sheet SQL", "File Schema Praktikum", "Sertifikat"], createdDaysAgo: 15, start: 6 * DAY, end: 20 * DAY,
    sessions: [["sb-1", "ERD & Normalisasi 1NF–BCNF", "Merancang skema dari studi kasus nyata.", 6 * DAY, 120, false], ["sb-2", "SQL Lanjut: JOIN, Subquery, Index", "Optimasi query dan membaca query plan.", 13 * DAY, 120, false]] },
  { id: "cls-statistika-sarah", organizer: "user-tutor-sarah", title: "Statistika dan Probabilitas", description: "Bimbingan gratis mata kuliah Statistika & Probabilitas. Membahas distribusi probabilitas diskrit/kontinu, uji hipotesis, dan regresi linear sederhana.", topic: "Distribusi Probabilitas, Hipotesis, Regresi Linear", category: "ACADEMIC", programType: "STUDY_GROUP", format: "OFFLINE", tags: ["Statistika", "Probabilitas", "Hipotesis", "Regresi"], coverStyle: 4, university: "Universitas Gadjah Mada", location: "Gd. Kuliah Bersama R.302, Kampus UGM Yogyakarta", meetingLink: "", price: 0, quota: 35, certificate: false, minAttendance: 50, benefits: ["Modul Pembahasan Soal PDF", "Bimbingan Tatap Muka Bebas Tanya"], createdDaysAgo: 14, start: 1 * DAY + 4 * HOUR, end: 8 * DAY,
    sessions: [["ss-1", "Peluang & Variabel Acak", "Distribusi binomial, poisson, dan normal.", 1 * DAY + 4 * HOUR, 90, false], ["ss-2", "Pengujian Hipotesis Satu & Dua Sampel", "Uji t-student dan Z-test.", 4 * DAY, 90, false]] },
  { id: "cls-akuntansi-dimas", organizer: "user-tutor-dimas", title: "Akuntansi Keuangan Menengah", description: "Pendampingan mata kuliah akuntansi keuangan menengah bagi mahasiswa FEB. Membedah siklus pencatatan aset tetap, liabilitas lancar, dan penyusunan laporan arus kas.", topic: "Laporan Arus Kas, Aset Tetap, Liabilitas Lancar", category: "BUSINESS", programType: "STUDY_GROUP", format: "ONLINE", tags: ["Akuntansi", "Arus Kas", "Laporan Keuangan"], coverStyle: 5, university: "Universitas Brawijaya", location: "Google Meet Online", meetingLink: "https://meet.google.com/studmate-akuntansi", price: 20_000, quota: 25, certificate: true, minAttendance: 75, benefits: ["Template Excel Laporan Keuangan", "Sesi Pembahasan Kuis"], createdDaysAgo: 8, start: 7 * DAY, end: 15 * DAY,
    sessions: [["sak-1", "Aset Tetap & Penyusutan", "Metode garis lurus, saldo menurun, dan revaluasi.", 7 * DAY, 90, false], ["sak-2", "Laporan Arus Kas", "Metode langsung dan tidak langsung.", 14 * DAY, 90, false]] },
  { id: "cls-algoritma-raka", organizer: "user-tutor-raka", title: "Algoritma dan Pemrograman", description: "Pendampingan persiapan ujian praktikum pemrograman: rekursi, divide and conquer, sorting algorithms, serta array multidimensi.", topic: "Rekursi, Sorting, Array 2D, Analisis Kasus", category: "TECH", programType: "WORKSHOP", format: "OFFLINE", tags: ["Algoritma", "Pemrograman", "Sorting", "Rekursi"], coverStyle: 0, university: "Universitas Indonesia", location: "Gd. B Lab Komputer Fasilkom UI", meetingLink: "", price: 25_000, quota: 20, certificate: true, minAttendance: 100, benefits: ["Bank Soal Pemrograman", "Sertifikat", "Live Coding Review"], createdDaysAgo: 20, start: -10 * DAY, end: -2 * DAY,
    sessions: [["sa-1", "Rekursi & Divide and Conquer", "Memahami base case dan stack frame.", -9 * DAY, 90, true], ["sa-2", "Sorting & Array Multidimensi", "Quicksort, Mergesort, dan manipulasi matriks.", -3 * DAY, 90, true]] },
];

async function main() {
  const password = await bcrypt.hash(DEMO_PASSWORD, 12);

  for (const u of users) {
    const data = {
      email: u.email, fullName: u.name, password, campus: u.university, faculty: u.faculty, major: u.major, semester: String(u.semester),
      headline: u.role, interests: u.interests, bio: u.bio, portfolioUrl: u.portfolio, verificationStatus: "VERIFIED", verificationMethod: u.method,
      campusEmail: u.email, organizerType: u.orgType ?? "INDIVIDUAL", organizationName: u.orgName ?? null, onboarded: true,
      emailVerifiedAt: new Date(), roles: u.id === "user-learner-demo" ? ["MAHASISWA"] : ["MAHASISWA", "PEER_TUTOR"],
    };
    await prisma.user.upsert({ where: { id: u.id }, create: { id: u.id, ...data, createdAt: at(-u.joinedDaysAgo * DAY) }, update: data });
  }

  // Background participants so the catalog shows realistic seat counts and ratings.
  const dummyIds: Record<string, string[]> = { "cls-strukdat-raka": [], "cls-kalkulus-nadya": [], "cls-strukdat-dimas": [] };
  const groups: [string, string, number, number][] = [["cls-strukdat-raka", "sd", 16, 25_000], ["cls-kalkulus-nadya", "klk", 19, 20_000], ["cls-strukdat-dimas", "dim", 22, 20_000]];
  for (const [classId, tag, count] of groups) {
    for (let i = 1; i <= count; i++) {
      const id = `dummy-${tag}-${i}`;
      await prisma.user.upsert({ where: { id }, create: { id, email: `${id}@demo.studmate.app`, fullName: `Peserta ${tag.toUpperCase()} ${i}`, campus: "Universitas Indonesia", onboarded: true, emailVerifiedAt: new Date(), roles: ["MAHASISWA"] }, update: {} });
      dummyIds[classId].push(id);
    }
  }

  for (const c of classes) {
    const data = {
      creatorId: c.organizer, title: c.title, slug: c.id, description: c.description, shortDescription: c.topic, tutorGrade: "A" as const,
      category: LABEL[c.category], type: c.programType === "BOOTCAMP" ? ("BOOTCAMP" as const) : ("PEER_TUTORING" as const), programType: c.programType,
      format: c.format, tags: c.tags, coverStyle: c.coverStyle, campusTarget: c.university, location: c.location, meetingLink: c.meetingLink || null,
      price: c.price, earlyBirdPrice: c.earlyBird?.[0] ?? null, earlyBirdUntil: c.earlyBird ? at(c.earlyBird[1]) : null, maxQuota: c.quota,
      hasCertificate: c.certificate, minAttendancePercent: c.minAttendance, facilities: c.benefits, reviewStatus: "APPROVED",
      lifecycleStatus: c.end < 0 ? "COMPLETED" : "PUBLISHED", startsAt: at(c.start), endsAt: at(c.end),
    };
    await prisma.class.upsert({ where: { id: c.id }, create: { id: c.id, ...data, createdAt: at(-c.createdDaysAgo * DAY) }, update: data });
    for (const [index, [id, title, description, offset, minutes, done]] of c.sessions.entries()) {
      const s = { classId: c.id, orderIndex: index + 1, title, description, startsAt: at(offset), durationMinutes: minutes, isDone: done };
      await prisma.classSession.upsert({ where: { id }, create: { id, ...s }, update: s });
    }
  }

  const enrollments = [
    { id: "enr-strukdat-rian", classId: "cls-strukdat-raka", status: "ACTIVE", amount: 25_000, method: "QRIS", pay: "HELD", ref: "PAY-QRIS-99281A", ticket: "SM-STRUK01", daysAgo: 3 },
    { id: "enr-kalkulus-rian", classId: "cls-kalkulus-nadya", status: "ACTIVE", amount: 15_000, method: "GOPAY", pay: "HELD", ref: "PAY-GOPAY-55123", ticket: "SM-KLK088", daysAgo: 2 },
    { id: "enr-algoritma-rian", classId: "cls-algoritma-raka", status: "COMPLETED", amount: 25_000, method: "QRIS", pay: "RELEASED", ref: "PAY-QRIS-11204", ticket: "SM-ALGO77", daysAgo: 15, cert: "SMC-UI2026ALGO" },
  ];
  for (const e of enrollments) {
    const data = { classId: e.classId, userId: "user-learner-demo", status: e.status, amount: e.amount, paymentMethod: e.method, paymentStatus: e.pay, paymentRef: e.ref, ticketCode: e.ticket, paidAt: at(-e.daysAgo * DAY), certificateId: e.cert ?? null, certificateIssuedAt: e.cert ? at(-2 * DAY) : null };
    await prisma.enrollment.upsert({ where: { id: e.id }, create: { id: e.id, ...data, createdAt: at(-e.daysAgo * DAY) }, update: data });
  }
  for (const [classId, tag, , amount] of groups) {
    for (const [i, userId] of dummyIds[classId].entries()) {
      const id = `enr-${userId}`;
      const data = { classId, userId, status: "ACTIVE", amount, paymentStatus: "HELD", paymentMethod: "QRIS", ticketCode: `SM-${tag.toUpperCase()}-${i + 1}`, paidAt: at(-DAY) };
      await prisma.enrollment.upsert({ where: { id }, create: { id, ...data }, update: data });
    }
  }
  for (const sessionId of ["sa-1", "sa-2"]) {
    await prisma.attendance.upsert({ where: { enrollmentId_sessionId: { enrollmentId: "enr-algoritma-rian", sessionId } }, create: { enrollmentId: "enr-algoritma-rian", sessionId, method: "QR" }, update: {} });
  }

  const reviewComments: Record<string, string> = {
    "cls-strukdat-raka": "Materinya sangat relevan dengan soal UTS/UAS kampus.",
    "cls-kalkulus-nadya": "Bagus sekali penyampaiannya, sangat terbantu untuk kuis mingguan.",
    "cls-strukdat-dimas": "Bagus dan mudah dipahami kodingannya.",
  };
  await prisma.review.upsert({ where: { userId_classId: { userId: "user-learner-demo", classId: "cls-algoritma-raka" } }, create: { userId: "user-learner-demo", classId: "cls-algoritma-raka", rating: 5, comment: "Penjelasan Kak Raka sangat sistematis, rekursi yang awalnya membingungkan jadi sangat masuk akal!" }, update: {} });
  for (const [classId] of groups) {
    for (const [i, userId] of dummyIds[classId].entries()) {
      if (i > 17) break;
      await prisma.review.upsert({ where: { userId_classId: { userId, classId } }, create: { userId, classId, rating: i % 4 === 3 ? 4 : 5, comment: reviewComments[classId], createdAt: at(-(i + 1) * DAY / 2) }, update: {} });
    }
  }

  const materials = [
    ["mat-1", "cls-strukdat-raka", "Slide Modul 1: Pointer & Memory Allocation", "SLIDE", "https://docs.google.com/presentation/d/studmate-strukdat-1", 2],
    ["mat-2", "cls-strukdat-raka", "Rangkuman Pohon Biner & AVL Tree", "PDF", "https://visualgo.net/en/bst", 1],
    ["mat-3", "cls-kalkulus-nadya", "Rumus Limit & Turunan Fungsi", "PDF", "https://openstax.org/details/books/calculus-volume-1", 3],
    ["mat-4", "cls-algoritma-raka", "Bank Soal Ujian Algoritma & Pembahasan", "PDF", "https://visualgo.net/en/sorting", 8],
  ] as const;
  for (const [id, classId, title, type, uri, daysAgo] of materials) {
    await prisma.material.upsert({ where: { id }, create: { id, classId, title, type, uri, createdAt: at(-daysAgo * DAY) }, update: { title, type, uri } });
  }

  await prisma.forumPost.upsert({ where: { id: "post-1" }, create: { id: "post-1", classId: "cls-strukdat-raka", userId: "user-learner-demo", content: "Kak Raka, apakah di sesi 2 nanti akan dibahas perbedaan Red-Black Tree dengan AVL Tree?", createdAt: at(-2 * DAY) }, update: {} });
  await prisma.forumPost.upsert({ where: { id: "post-2" }, create: { id: "post-2", classId: "cls-strukdat-raka", userId: "user-tutor-raka", parentId: "post-1", content: "Halo Rian! Betul, kita akan bahas trade-off rotasi AVL vs Red-Black Tree ya.", createdAt: at(-1 * DAY) }, update: {} });

  await prisma.announcement.upsert({ where: { id: "ann-1" }, create: { id: "ann-1", classId: "cls-strukdat-raka", title: "Ruangan Praktikum Sesi 1", message: "Sesi pertama akan diadakan di Lab Komputer Gedung B Ruang 204. Harap bawa laptop masing-masing.", createdAt: at(-1 * DAY) }, update: {} });
  await prisma.announcement.upsert({ where: { id: "ann-2" }, create: { id: "ann-2", classId: "cls-algoritma-raka", title: "Sertifikat Kelulusan Siap Diunduh", message: "Selamat untuk seluruh peserta yang menyelesaikan sesi! E-Sertifikat resmi sudah terbit di tab Kelasku.", createdAt: at(-2 * DAY) }, update: {} });

  const notifs = [
    ["notif-1", "Pendaftaran Berhasil 🎉", "Kamu terdaftar di Struktur Data bersama Raka Pratama. Pembayaran Rp25.000 diamankan escrow StudMate.", "ENROLL", "studmate://hub/cls-strukdat-raka", 3, false],
    ["notif-2", "Pengingat Jadwal Kelas ⏰", "Kelas Struktur Data dimulai dalam 3 hari di Lab Komputer Fasilkom UI.", "REMINDER", "studmate://hub/cls-strukdat-raka", 1, false],
    ["notif-3", "Sertifikat Diterbitkan 🎓", "Selamat! Kehadiranmu 100% di Algoritma dan Pemrograman. E-Sertifikat digitalmu telah diterbitkan.", "CERTIFICATE", "studmate://hub/cls-algoritma-raka", 2, true],
  ] as const;
  for (const [id, title, message, type, linkUrl, daysAgo, isRead] of notifs) {
    await prisma.notification.upsert({ where: { id }, create: { id, userId: "user-learner-demo", title, message, type, linkUrl, isRead, createdAt: at(-daysAgo * DAY) }, update: {} });
  }

  await prisma.payout.upsert({ where: { id: "pay-1" }, create: { id: "pay-1", organizerId: "user-tutor-raka", amount: 20_000, destination: "BCA", accountNumber: "0128391823", status: "SUCCESS", createdAt: at(-1 * DAY) }, update: {} });
  await prisma.orgAdmin.upsert({ where: { organizerId_email: { organizerId: "user-org-ui", email: "panitia.bem@ui.ac.id" } }, create: { organizerId: "user-org-ui", email: "panitia.bem@ui.ac.id" }, update: {} });

  console.log(`StudMate seed selesai: ${users.length} akun demo (kata sandi: ${DEMO_PASSWORD}), ${classes.length} kelas.`);
}

main()
  .catch((error) => { console.error(error); process.exitCode = 1; })
  .finally(() => prisma.$disconnect());
