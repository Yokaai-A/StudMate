package com.example.studmate.data.repo

import com.example.studmate.data.local.AppDatabase
import com.example.studmate.data.local.ClassEntity
import com.example.studmate.data.local.EnrollmentEntity
import com.example.studmate.data.local.OrgAdminEntity
import com.example.studmate.data.local.PayoutEntity
import com.example.studmate.data.local.SessionEntity
import com.example.studmate.data.local.UserEntity
import com.example.studmate.data.remote.AnnouncementRequest
import com.example.studmate.data.remote.ApiException
import com.example.studmate.data.remote.AttendanceRequest
import com.example.studmate.data.remote.CheckInRequest
import com.example.studmate.data.remote.DoneRequest
import com.example.studmate.data.remote.EmailRequest
import com.example.studmate.data.remote.MaterialRequest
import com.example.studmate.data.remote.PayoutRequest
import com.example.studmate.data.remote.SessionInput
import com.example.studmate.data.remote.UpsertClassRequest
import com.example.studmate.domain.AppConfig
import com.example.studmate.domain.ClassSummary
import com.example.studmate.domain.EnrollmentStatus
import com.example.studmate.domain.MaterialType
import com.example.studmate.domain.PaymentStatus
import com.example.studmate.util.newId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class AttendeeItem(
    val enrollment: EnrollmentEntity,
    val user: UserEntity?,
    val attendedSessionIds: Set<String>,
)

data class WalletSummary(
    val grossTotal: Long,
    val escrowHeld: Long,
    val released: Long,
    val paidOut: Long,
    val availableToWithdraw: Long,
    val platformFee: Long,
)

class OrganizerRepository(
    db: AppDatabase,
    private val catalog: CatalogRepository,
    private val sync: SyncRepository,
) {
    private val classes = db.classDao()
    private val enrollments = db.enrollmentDao()
    private val users = db.userDao()
    private val wallet = db.walletDao()

    fun observeMyClasses(organizerId: String, email: String): Flow<List<ClassSummary>> =
        catalog.allSummaries.combine(wallet.observeManagedOrgIds(email)) { list, managedIds ->
            val allIds = setOf(organizerId) + managedIds.toSet()
            list.filter { it.cls.organizerId in allIds }.sortedByDescending { it.cls.createdAt }
        }

    fun observeClassAttendees(classId: String): Flow<List<AttendeeItem>> = combine(
        enrollments.observeByClass(classId),
        users.observeAll(),
        enrollments.observeClassAttendance(classId),
    ) { ens, us, atts ->
        val userMap = us.associateBy { it.id }
        val attByEnrollment = atts.groupBy { it.enrollmentId }.mapValues { (_, v) -> v.map { it.sessionId }.toSet() }
        ens.filter { it.status != EnrollmentStatus.CANCELLED }.map { e ->
            AttendeeItem(enrollment = e, user = userMap[e.userId], attendedSessionIds = attByEnrollment[e.id].orEmpty())
        }
    }

    data class CheckInResult(val user: UserEntity?, val enrollment: EnrollmentEntity?, val name: String, val alreadyCheckedIn: Boolean)

    /** Validated on the server: ticket must belong to this class and be active. */
    suspend fun checkInByTicket(classId: String, sessionId: String, rawTicket: String): Result<CheckInResult> =
        sync.mutate { checkIn(classId, CheckInRequest(sessionId, rawTicket.trim())) }.map { r ->
            CheckInResult(users.get(r.userId), enrollments.get(r.enrollmentId), r.name, r.alreadyCheckedIn)
        }

    suspend fun toggleAttendance(enrollmentId: String, sessionId: String, attended: Boolean): Result<Unit> =
        sync.mutate { setAttendance(AttendanceRequest(enrollmentId, sessionId, attended)) }.map { }

    suspend fun saveClass(cls: ClassEntity, sessions: List<SessionEntity>, publish: Boolean): Result<String> {
        if (cls.title.isBlank()) return Result.failure(IllegalArgumentException("Judul kelas tidak boleh kosong"))
        if (cls.description.isBlank()) return Result.failure(IllegalArgumentException("Deskripsi kelas tidak boleh kosong"))
        if (sessions.isEmpty()) return Result.failure(IllegalArgumentException("Minimal sediakan 1 pertemuan/sesi"))
        val request = UpsertClassRequest(
            id = cls.id.ifBlank { newId() },
            title = cls.title.trim(),
            description = cls.description.trim(),
            topicSummary = cls.topicSummary,
            courseGrade = cls.courseGrade,
            category = cls.category.name,
            programType = cls.programType.name,
            format = cls.format.name,
            tags = cls.tags,
            coverUri = cls.coverUri,
            coverStyle = cls.coverStyle,
            university = cls.university,
            location = cls.location,
            meetingLink = cls.meetingLink,
            price = cls.price,
            earlyBirdPrice = cls.earlyBirdPrice,
            earlyBirdUntil = cls.earlyBirdUntil,
            quota = cls.quota,
            hasCertificate = cls.hasCertificate,
            minAttendancePercent = cls.minAttendancePercent,
            benefits = cls.benefits,
            publish = publish,
            sessions = sessions.map { SessionInput(it.id.ifBlank { newId() }, it.title, it.description, it.startAt, it.durationMinutes) },
        )
        return sync.mutate { upsertClass(request) }.map { it.id }
    }

    suspend fun deleteClass(classId: String): Result<Unit> = sync.mutate { deleteClass(classId) }.map { }

    /** Marking the last session done completes the class and releases escrow (server side). */
    suspend fun setSessionDone(@Suppress("UNUSED_PARAMETER") classId: String, sessionId: String, done: Boolean): Result<Unit> =
        sync.mutate { setSessionDone(sessionId, DoneRequest(done)) }.map { }

    suspend fun broadcastAnnouncement(classId: String, title: String, message: String): Result<Unit> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Judul pengumuman wajib diisi"))
        if (message.isBlank()) return Result.failure(IllegalArgumentException("Pesan pengumuman wajib diisi"))
        return sync.mutate { announce(classId, AnnouncementRequest(title.trim(), message.trim())) }.map { }
    }

    suspend fun addMaterial(classId: String, title: String, type: MaterialType, uri: String): Result<Unit> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Judul materi wajib diisi"))
        if (uri.isBlank()) return Result.failure(IllegalArgumentException("Tautan/file materi wajib diisi"))
        return sync.mutate { addMaterial(classId, MaterialRequest(title.trim(), type.name, uri.trim())) }.map { }
    }

    suspend fun deleteMaterial(id: String): Result<Unit> = sync.mutate { deleteMaterial(id) }.map { }

    /** Mirrors the server's balance rule (released escrow minus 5% fee minus payouts). */
    fun observeWallet(organizerId: String): Flow<WalletSummary> = combine(
        enrollments.observeAll(),
        classes.observeAll(),
        wallet.observePayouts(organizerId),
    ) { allEns, allCls, payouts ->
        val orgClassIds = allCls.filter { it.organizerId == organizerId }.map { it.id }.toSet()
        val orgEns = allEns.filter { it.classId in orgClassIds }
        val escrowHeld = orgEns.filter { it.paymentStatus == PaymentStatus.HELD }.sumOf { it.amount }
        val released = orgEns.filter { it.paymentStatus == PaymentStatus.RELEASED }.sumOf { it.amount }
        val grossTotal = escrowHeld + released
        val withdrawn = payouts.filter { it.status == "SUCCESS" }.sumOf { it.amount }
        val netReleased = released * (100 - AppConfig.PLATFORM_FEE_PERCENT) / 100
        WalletSummary(
            grossTotal = grossTotal,
            escrowHeld = escrowHeld,
            released = released,
            paidOut = withdrawn,
            availableToWithdraw = (netReleased - withdrawn).coerceAtLeast(0L),
            platformFee = grossTotal * AppConfig.PLATFORM_FEE_PERCENT / 100,
        )
    }

    suspend fun requestPayout(@Suppress("UNUSED_PARAMETER") organizerId: String, amount: Long, destination: String, accountNumber: String): Result<PayoutEntity> {
        if (amount < 20_000) return Result.failure(ApiException("Minimal penarikan saldo adalah Rp20.000"))
        if (destination.isBlank()) return Result.failure(ApiException("Pilih bank atau e-wallet tujuan"))
        if (accountNumber.isBlank()) return Result.failure(ApiException("Nomor rekening/e-wallet wajib diisi"))
        return sync.mutate { payout(PayoutRequest(amount, destination.trim(), accountNumber.trim())) }.map { it.toEntity() }
    }

    fun observePayouts(organizerId: String): Flow<List<PayoutEntity>> = wallet.observePayouts(organizerId)

    fun observeOrgAdmins(organizerId: String): Flow<List<OrgAdminEntity>> = wallet.observeAdmins(organizerId)

    suspend fun addOrgAdmin(@Suppress("UNUSED_PARAMETER") organizerId: String, email: String): Result<Unit> {
        val mail = email.trim().lowercase()
        if (!AuthRepository.EMAIL_REGEX.matches(mail)) return Result.failure(IllegalArgumentException("Format email tidak valid"))
        return sync.mutate { addOrgAdmin(EmailRequest(mail)) }.map { }
    }

    suspend fun removeOrgAdmin(adminId: String): Result<Unit> = sync.mutate { removeOrgAdmin(adminId) }.map { }
}
