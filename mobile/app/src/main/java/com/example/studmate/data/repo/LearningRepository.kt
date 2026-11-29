package com.example.studmate.data.repo

import com.example.studmate.data.local.AppDatabase
import com.example.studmate.data.local.AttendanceEntity
import com.example.studmate.data.local.ClassEntity
import com.example.studmate.data.local.EnrollmentEntity
import com.example.studmate.data.local.ForumPostEntity
import com.example.studmate.data.local.UserEntity
import com.example.studmate.domain.EnrollmentStatus
import com.example.studmate.domain.LearningItem
import com.example.studmate.domain.PaymentMethod
import com.example.studmate.notif.ReminderScheduler
import com.example.studmate.data.remote.PayRequest
import com.example.studmate.data.remote.PostRequest
import com.example.studmate.data.remote.ReviewRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class PostItem(val post: ForumPostEntity, val user: UserEntity?, val isOrganizer: Boolean)

class LearningRepository(
    private val db: AppDatabase,
    private val catalog: CatalogRepository,
    private val sync: SyncRepository,
    private val reminders: ReminderScheduler,
) {
    private val classes = db.classDao()
    private val enrollments = db.enrollmentDao()
    private val community = db.communityDao()
    private val users = db.userDao()

    fun enrollmentFor(classId: String, userId: String): Flow<EnrollmentEntity?> = enrollments.observeFor(classId, userId)
    fun enrollment(id: String): Flow<EnrollmentEntity?> = enrollments.observe(id)
    fun attendance(enrollmentId: String): Flow<List<AttendanceEntity>> = enrollments.observeAttendance(enrollmentId)

    fun myLearning(userId: String): Flow<List<LearningItem>> = combine(
        enrollments.observeByUser(userId), catalog.allSummaries, catalog.allSessions, enrollments.observeAttendanceCounts(),
    ) { ens, sums, sessions, att ->
        val sumMap = sums.associateBy { it.cls.id }
        val now = System.currentTimeMillis()
        val bySession = sessions.groupBy { it.classId }
        val attMap = att.associate { it.enrollmentId to it.cnt }
        ens.filter { it.status != EnrollmentStatus.CANCELLED }.mapNotNull { e ->
            val s = sumMap[e.classId] ?: return@mapNotNull null
            val next = bySession[e.classId].orEmpty().filter { !it.isDone && it.startAt + it.durationMinutes * 60_000L > now }
                .minOfOrNull { it.startAt }
            LearningItem(e, s, next, attMap[e.id] ?: 0)
        }
    }

    suspend fun enroll(classId: String, @Suppress("UNUSED_PARAMETER") user: UserEntity): Result<EnrollmentEntity> =
        sync.mutate { enroll(classId) }.map { it.toEntity() }.onSuccess { if (it.status == EnrollmentStatus.ACTIVE) scheduleReminders(it) }

    /** Simulated escrow checkout handled by the backend (Midtrans is not wired to the app yet). */
    suspend fun confirmPayment(enrollmentId: String, method: PaymentMethod): Result<EnrollmentEntity> =
        sync.mutate { pay(enrollmentId, PayRequest(method.name)) }.map { it.toEntity() }.onSuccess { scheduleReminders(it) }

    private suspend fun scheduleReminders(e: EnrollmentEntity) {
        val cls = classes.get(e.classId) ?: return
        reminders.schedule(e.id, e.userId, cls.id, cls.title, classes.sessions(cls.id))
    }

    suspend fun cancelEnrollment(enrollmentId: String): Result<Unit> =
        sync.mutate { cancel(enrollmentId) }.map { reminders.cancel(enrollmentId) }

    suspend fun submitReview(classId: String, @Suppress("UNUSED_PARAMETER") userId: String, rating: Int, comment: String): Result<Unit> {
        if (rating !in 1..5) return Result.failure(IllegalArgumentException("Pilih rating 1–5 bintang"))
        return sync.mutate { review(classId, ReviewRequest(rating, comment.trim())) }.map { }
    }

    data class CertificateEligibility(val eligible: Boolean, val reason: String, val attendancePercent: Int)

    fun eligibility(cls: ClassEntity, totalSessions: Int, doneSessions: Int, attended: Int): CertificateEligibility {
        val pct = if (totalSessions == 0) 0 else attended * 100 / totalSessions
        return when {
            !cls.hasCertificate -> CertificateEligibility(false, "Kelas ini tidak menyediakan sertifikat", pct)
            doneSessions < totalSessions -> CertificateEligibility(false, "Sertifikat terbit setelah semua sesi selesai ($doneSessions/$totalSessions)", pct)
            pct < cls.minAttendancePercent -> CertificateEligibility(false, "Kehadiran $pct% belum memenuhi minimal ${cls.minAttendancePercent}%", pct)
            else -> CertificateEligibility(true, "Kehadiran $pct% memenuhi syarat", pct)
        }
    }

    suspend fun claimCertificate(enrollmentId: String): Result<EnrollmentEntity> =
        sync.mutate { claimCertificate(enrollmentId) }.map { it.toEntity() }

    fun materials(classId: String) = community.observeMaterials(classId)
    fun announcements(classId: String) = community.observeAnnouncements(classId)

    fun posts(classId: String): Flow<List<PostItem>> = combine(
        community.observePosts(classId), users.observeAll(), classes.observe(classId),
    ) { posts, us, cls ->
        val m = us.associateBy { it.id }
        posts.map { PostItem(it, m[it.userId], it.userId == cls?.organizerId) }
    }

    suspend fun addPost(classId: String, @Suppress("UNUSED_PARAMETER") userId: String, content: String, parentId: String?): Result<Unit> {
        if (content.isBlank()) return Result.failure(IllegalArgumentException("Tulis pertanyaan atau balasanmu"))
        return sync.mutate { post(classId, PostRequest(content.trim(), parentId)) }.map { }
    }

    fun notifications(userId: String) = community.observeNotifications(userId)
    fun unreadCount(userId: String) = community.observeUnread(userId)
    suspend fun markAllRead(userId: String) {
        community.markAllRead(userId) // instant feedback; the server copy follows
        sync.mutate { readAll() }
    }
}
