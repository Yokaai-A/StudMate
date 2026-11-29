-- AlterTable
ALTER TABLE "classes" ADD COLUMN     "coverStyle" INTEGER NOT NULL DEFAULT 0,
ADD COLUMN     "earlyBirdPrice" DECIMAL(12,2),
ADD COLUMN     "earlyBirdUntil" TIMESTAMP(3),
ADD COLUMN     "endsAt" TIMESTAMP(3),
ADD COLUMN     "format" VARCHAR(16) NOT NULL DEFAULT 'ONLINE',
ADD COLUMN     "hasCertificate" BOOLEAN NOT NULL DEFAULT true,
ADD COLUMN     "lifecycleStatus" VARCHAR(16) NOT NULL DEFAULT 'PUBLISHED',
ADD COLUMN     "location" TEXT,
ADD COLUMN     "minAttendancePercent" INTEGER NOT NULL DEFAULT 75,
ADD COLUMN     "programType" VARCHAR(32) NOT NULL DEFAULT 'STUDY_GROUP',
ADD COLUMN     "tags" JSONB;

-- AlterTable
ALTER TABLE "users" ADD COLUMN     "campusEmail" TEXT,
ADD COLUMN     "faculty" TEXT,
ADD COLUMN     "interests" JSONB,
ADD COLUMN     "ktmUrl" TEXT,
ADD COLUMN     "onboarded" BOOLEAN NOT NULL DEFAULT false,
ADD COLUMN     "organizerType" VARCHAR(16) NOT NULL DEFAULT 'INDIVIDUAL',
ADD COLUMN     "portfolioUrl" TEXT,
ADD COLUMN     "verificationMethod" VARCHAR(32),
ADD COLUMN     "verificationStatus" VARCHAR(16) NOT NULL DEFAULT 'NONE';

-- CreateTable
CREATE TABLE "class_sessions" (
    "id" TEXT NOT NULL,
    "classId" TEXT NOT NULL,
    "orderIndex" INTEGER NOT NULL,
    "title" TEXT NOT NULL,
    "description" TEXT,
    "startsAt" TIMESTAMP(3) NOT NULL,
    "durationMinutes" INTEGER NOT NULL DEFAULT 90,
    "isDone" BOOLEAN NOT NULL DEFAULT false,
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updatedAt" TIMESTAMP(3) NOT NULL,

    CONSTRAINT "class_sessions_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "enrollments" (
    "id" TEXT NOT NULL,
    "classId" TEXT NOT NULL,
    "userId" TEXT NOT NULL,
    "status" VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    "amount" DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    "paymentMethod" VARCHAR(32),
    "paymentStatus" VARCHAR(16) NOT NULL DEFAULT 'FREE',
    "paymentRef" VARCHAR(64),
    "ticketCode" VARCHAR(32) NOT NULL,
    "paidAt" TIMESTAMP(3),
    "certificateId" VARCHAR(32),
    "certificateIssuedAt" TIMESTAMP(3),
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updatedAt" TIMESTAMP(3) NOT NULL,

    CONSTRAINT "enrollments_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "attendances" (
    "enrollmentId" TEXT NOT NULL,
    "sessionId" TEXT NOT NULL,
    "method" VARCHAR(16) NOT NULL DEFAULT 'QR',
    "checkedInAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "attendances_pkey" PRIMARY KEY ("enrollmentId","sessionId")
);

-- CreateTable
CREATE TABLE "class_materials" (
    "id" TEXT NOT NULL,
    "classId" TEXT NOT NULL,
    "title" TEXT NOT NULL,
    "type" VARCHAR(16) NOT NULL DEFAULT 'LINK',
    "uri" TEXT NOT NULL,
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "class_materials_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "forum_posts" (
    "id" TEXT NOT NULL,
    "classId" TEXT NOT NULL,
    "userId" TEXT NOT NULL,
    "parentId" TEXT,
    "content" TEXT NOT NULL,
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "forum_posts_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "class_announcements" (
    "id" TEXT NOT NULL,
    "classId" TEXT NOT NULL,
    "title" TEXT NOT NULL,
    "message" TEXT NOT NULL,
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "class_announcements_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "payouts" (
    "id" TEXT NOT NULL,
    "organizerId" TEXT NOT NULL,
    "amount" DECIMAL(12,2) NOT NULL,
    "destination" VARCHAR(64) NOT NULL,
    "accountNumber" VARCHAR(64) NOT NULL,
    "status" VARCHAR(16) NOT NULL DEFAULT 'SUCCESS',
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "payouts_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "org_admins" (
    "id" TEXT NOT NULL,
    "organizerId" TEXT NOT NULL,
    "email" TEXT NOT NULL,
    "addedAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "org_admins_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "campus_email_otps" (
    "id" TEXT NOT NULL,
    "userId" TEXT NOT NULL,
    "email" TEXT NOT NULL,
    "codeHash" CHAR(64) NOT NULL,
    "expiresAt" TIMESTAMP(3) NOT NULL,
    "consumedAt" TIMESTAMP(3),
    "attempts" INTEGER NOT NULL DEFAULT 0,
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "campus_email_otps_pkey" PRIMARY KEY ("id")
);

-- CreateIndex
CREATE INDEX "class_sessions_classId_orderIndex_idx" ON "class_sessions"("classId", "orderIndex");

-- CreateIndex
CREATE UNIQUE INDEX "enrollments_ticketCode_key" ON "enrollments"("ticketCode");

-- CreateIndex
CREATE UNIQUE INDEX "enrollments_certificateId_key" ON "enrollments"("certificateId");

-- CreateIndex
CREATE INDEX "enrollments_userId_createdAt_idx" ON "enrollments"("userId", "createdAt");

-- CreateIndex
CREATE UNIQUE INDEX "enrollments_classId_userId_key" ON "enrollments"("classId", "userId");

-- CreateIndex
CREATE INDEX "attendances_sessionId_idx" ON "attendances"("sessionId");

-- CreateIndex
CREATE INDEX "class_materials_classId_createdAt_idx" ON "class_materials"("classId", "createdAt");

-- CreateIndex
CREATE INDEX "forum_posts_classId_createdAt_idx" ON "forum_posts"("classId", "createdAt");

-- CreateIndex
CREATE INDEX "class_announcements_classId_createdAt_idx" ON "class_announcements"("classId", "createdAt");

-- CreateIndex
CREATE INDEX "payouts_organizerId_createdAt_idx" ON "payouts"("organizerId", "createdAt");

-- CreateIndex
CREATE INDEX "org_admins_email_idx" ON "org_admins"("email");

-- CreateIndex
CREATE UNIQUE INDEX "org_admins_organizerId_email_key" ON "org_admins"("organizerId", "email");

-- CreateIndex
CREATE INDEX "campus_email_otps_userId_createdAt_idx" ON "campus_email_otps"("userId", "createdAt");

-- AddForeignKey
ALTER TABLE "class_sessions" ADD CONSTRAINT "class_sessions_classId_fkey" FOREIGN KEY ("classId") REFERENCES "classes"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "enrollments" ADD CONSTRAINT "enrollments_classId_fkey" FOREIGN KEY ("classId") REFERENCES "classes"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "enrollments" ADD CONSTRAINT "enrollments_userId_fkey" FOREIGN KEY ("userId") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "attendances" ADD CONSTRAINT "attendances_enrollmentId_fkey" FOREIGN KEY ("enrollmentId") REFERENCES "enrollments"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "attendances" ADD CONSTRAINT "attendances_sessionId_fkey" FOREIGN KEY ("sessionId") REFERENCES "class_sessions"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "class_materials" ADD CONSTRAINT "class_materials_classId_fkey" FOREIGN KEY ("classId") REFERENCES "classes"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "forum_posts" ADD CONSTRAINT "forum_posts_classId_fkey" FOREIGN KEY ("classId") REFERENCES "classes"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "forum_posts" ADD CONSTRAINT "forum_posts_userId_fkey" FOREIGN KEY ("userId") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "class_announcements" ADD CONSTRAINT "class_announcements_classId_fkey" FOREIGN KEY ("classId") REFERENCES "classes"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "payouts" ADD CONSTRAINT "payouts_organizerId_fkey" FOREIGN KEY ("organizerId") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "org_admins" ADD CONSTRAINT "org_admins_organizerId_fkey" FOREIGN KEY ("organizerId") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "campus_email_otps" ADD CONSTRAINT "campus_email_otps_userId_fkey" FOREIGN KEY ("userId") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;
