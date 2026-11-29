package com.example.studmate.data.remote

import com.example.studmate.data.local.AnnouncementEntity
import com.example.studmate.data.local.AttendanceEntity
import com.example.studmate.data.local.ClassEntity
import com.example.studmate.data.local.EnrollmentEntity
import com.example.studmate.data.local.ForumPostEntity
import com.example.studmate.data.local.MaterialEntity
import com.example.studmate.data.local.NotificationEntity
import com.example.studmate.data.local.OrgAdminEntity
import com.example.studmate.data.local.PayoutEntity
import com.example.studmate.data.local.ReviewEntity
import com.example.studmate.data.local.SessionEntity
import com.example.studmate.data.local.UserEntity
import com.example.studmate.domain.Category
import com.example.studmate.domain.ClassFormat
import com.example.studmate.domain.ClassStatus
import com.example.studmate.domain.EnrollmentStatus
import com.example.studmate.domain.MaterialType
import com.example.studmate.domain.OrganizerType
import com.example.studmate.domain.PaymentStatus
import com.example.studmate.domain.ProgramType
import com.example.studmate.domain.VerificationStatus
import kotlinx.serialization.Serializable

// Shapes of `backend/src/mobile/mobile.mapper.ts`. Keep the two files in step.

private inline fun <reified T : Enum<T>> enumOr(value: String?, fallback: T): T =
    value?.let { v -> enumValues<T>().firstOrNull { it.name == v } } ?: fallback

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String = "",
    val authProvider: String = "EMAIL",
    val university: String = "",
    val faculty: String = "",
    val major: String = "",
    val semester: Int = 1,
    val academicRole: String = "Mahasiswa",
    val interests: List<String> = emptyList(),
    val bio: String = "",
    val portfolioUrl: String = "",
    val avatarUri: String? = null,
    val verificationStatus: String = "NONE",
    val verificationMethod: String? = null,
    val campusEmail: String? = null,
    val ktmUri: String? = null,
    val organizerType: String = "INDIVIDUAL",
    val organizationName: String = "",
    val onboarded: Boolean = false,
    val joinedAt: Long = 0,
) {
    // The server hides other people's email; the cache has a unique email index, so use a per-user placeholder.
    fun toEntity() = UserEntity(
        id = id, name = name, email = email.ifBlank { "hidden+$id@studmate.local" }, authProvider = authProvider, university = university, faculty = faculty,
        major = major, semester = semester, academicRole = academicRole, interests = interests, bio = bio,
        portfolioUrl = portfolioUrl, avatarUri = avatarUri,
        verificationStatus = enumOr(verificationStatus, VerificationStatus.NONE), verificationMethod = verificationMethod,
        campusEmail = campusEmail, ktmUri = ktmUri, organizerType = enumOr(organizerType, OrganizerType.INDIVIDUAL),
        organizationName = organizationName, onboarded = onboarded, joinedAt = joinedAt,
    )
}

@Serializable
data class ClassDto(
    val id: String,
    val organizerId: String,
    val title: String,
    val description: String,
    val topicSummary: String = "",
    val courseGrade: String = "A",
    val category: String = "ACADEMIC",
    val programType: String = "STUDY_GROUP",
    val format: String = "ONLINE",
    val tags: List<String> = emptyList(),
    val coverUri: String? = null,
    val coverStyle: Int = 0,
    val university: String = "",
    val location: String = "",
    val meetingLink: String = "",
    val price: Long = 0,
    val earlyBirdPrice: Long? = null,
    val earlyBirdUntil: Long? = null,
    val quota: Int = 20,
    val hasCertificate: Boolean = true,
    val minAttendancePercent: Int = 75,
    val benefits: List<String> = emptyList(),
    val status: String = "PUBLISHED",
    val createdAt: Long = 0,
    val startAt: Long = 0,
    val endAt: Long = 0,
    val enrolledCount: Int = 0,
) {
    fun toEntity() = ClassEntity(
        id = id, organizerId = organizerId, title = title, description = description, topicSummary = topicSummary,
        courseGrade = courseGrade, category = enumOr(category, Category.ACADEMIC),
        programType = enumOr(programType, ProgramType.STUDY_GROUP), format = enumOr(format, ClassFormat.ONLINE),
        tags = tags, coverUri = coverUri, coverStyle = coverStyle, university = university, location = location,
        meetingLink = meetingLink, price = price, earlyBirdPrice = earlyBirdPrice, earlyBirdUntil = earlyBirdUntil,
        quota = quota, hasCertificate = hasCertificate, minAttendancePercent = minAttendancePercent, benefits = benefits,
        status = enumOr(status, ClassStatus.PUBLISHED), createdAt = createdAt, startAt = startAt, endAt = endAt,
        enrolledCount = enrolledCount,
    )
}

@Serializable
data class SessionDto(
    val id: String, val classId: String, val orderIndex: Int, val title: String, val description: String = "",
    val startAt: Long, val durationMinutes: Int = 90, val isDone: Boolean = false,
) {
    fun toEntity() = SessionEntity(id, classId, orderIndex, title, description, startAt, durationMinutes, isDone)
}

@Serializable
data class EnrollmentDto(
    val id: String, val classId: String, val userId: String, val status: String, val amount: Long,
    val paymentMethod: String? = null, val paymentStatus: String, val paymentRef: String? = null, val ticketCode: String,
    val createdAt: Long = 0, val paidAt: Long? = null, val certificateId: String? = null, val certificateIssuedAt: Long? = null,
) {
    fun toEntity() = EnrollmentEntity(
        id = id, classId = classId, userId = userId, status = enumOr(status, EnrollmentStatus.ACTIVE), amount = amount,
        paymentMethod = paymentMethod, paymentStatus = enumOr(paymentStatus, PaymentStatus.FREE), paymentRef = paymentRef,
        ticketCode = ticketCode, createdAt = createdAt, paidAt = paidAt, certificateId = certificateId,
        certificateIssuedAt = certificateIssuedAt,
    )
}

@Serializable
data class AttendanceDto(val enrollmentId: String, val sessionId: String, val checkedInAt: Long, val method: String = "QR") {
    fun toEntity() = AttendanceEntity(enrollmentId, sessionId, checkedInAt, method)
}

@Serializable
data class ReviewDto(val id: String, val classId: String, val userId: String, val rating: Int, val comment: String = "", val createdAt: Long = 0) {
    fun toEntity() = ReviewEntity(id, classId, userId, rating, comment, createdAt)
}

@Serializable
data class MaterialDto(val id: String, val classId: String, val title: String, val type: String, val uri: String, val createdAt: Long = 0) {
    fun toEntity() = MaterialEntity(id, classId, title, enumOr(type, MaterialType.LINK), uri, createdAt)
}

@Serializable
data class PostDto(val id: String, val classId: String, val userId: String, val parentId: String? = null, val content: String, val createdAt: Long = 0) {
    fun toEntity() = ForumPostEntity(id, classId, userId, parentId, content, createdAt)
}

@Serializable
data class AnnouncementDto(val id: String, val classId: String, val title: String, val message: String, val createdAt: Long = 0) {
    fun toEntity() = AnnouncementEntity(id, classId, title, message, createdAt)
}

@Serializable
data class NotificationDto(
    val id: String, val userId: String, val title: String, val body: String, val classId: String? = null,
    val type: String = "INFO", val deepLink: String? = null, val createdAt: Long = 0, val isRead: Boolean = false,
) {
    fun toEntity() = NotificationEntity(id, userId, title, body, classId, type, createdAt, isRead, deepLink)
}

@Serializable
data class PayoutDto(
    val id: String, val organizerId: String, val amount: Long, val destination: String, val accountNumber: String,
    val status: String = "SUCCESS", val createdAt: Long = 0,
) {
    fun toEntity() = PayoutEntity(id, organizerId, amount, destination, accountNumber, status, createdAt)
}

@Serializable
data class OrgAdminDto(val id: String, val organizerId: String, val email: String, val addedAt: Long = 0) {
    fun toEntity() = OrgAdminEntity(id, organizerId, email, addedAt)
}

@Serializable
data class SyncResponse(
    val serverTime: Long,
    val me: UserDto,
    val users: List<UserDto> = emptyList(),
    val classes: List<ClassDto> = emptyList(),
    val sessions: List<SessionDto> = emptyList(),
    val enrollments: List<EnrollmentDto> = emptyList(),
    val attendance: List<AttendanceDto> = emptyList(),
    val reviews: List<ReviewDto> = emptyList(),
    val materials: List<MaterialDto> = emptyList(),
    val announcements: List<AnnouncementDto> = emptyList(),
    val posts: List<PostDto> = emptyList(),
    val notifications: List<NotificationDto> = emptyList(),
    val payouts: List<PayoutDto> = emptyList(),
    val orgAdmins: List<OrgAdminDto> = emptyList(),
)

// ---------------------------------------------------------------- requests / responses

@Serializable data class RegisterRequest(val name: String, val email: String, val password: String)
@Serializable data class LoginRequest(val email: String, val password: String)
@Serializable data class GoogleRequest(val idToken: String)

/** Login/register result. `accessToken` is absent when the server asks for email verification first. */
@Serializable
data class AuthResponse(
    val accessToken: String? = null,
    val user: UserDto? = null,
    val emailVerificationRequired: Boolean = false,
    val email: String? = null,
)

@Serializable
data class UpdateMeRequest(
    val name: String? = null,
    val university: String? = null,
    val faculty: String? = null,
    val major: String? = null,
    val semester: Int? = null,
    val academicRole: String? = null,
    val interests: List<String>? = null,
    val bio: String? = null,
    val portfolioUrl: String? = null,
    val avatarUri: String? = null,
    val organizerType: String? = null,
    val organizationName: String? = null,
    val onboarded: Boolean? = null,
)

@Serializable data class EmailRequest(val email: String)
@Serializable data class CodeRequest(val code: String)
@Serializable data class UriRequest(val uri: String)
@Serializable data class PayRequest(val method: String)
@Serializable data class ReviewRequest(val rating: Int, val comment: String)
@Serializable data class PostRequest(val content: String, val parentId: String? = null)
@Serializable data class OtpResponse(val success: Boolean = true, val delivery: String = "IN_APP")
@Serializable data class OkResponse(val success: Boolean = true)

@Serializable
data class SessionInput(val id: String? = null, val title: String, val description: String = "", val startAt: Long, val durationMinutes: Int)

@Serializable
data class UpsertClassRequest(
    val id: String,
    val title: String,
    val description: String,
    val topicSummary: String = "",
    val courseGrade: String = "A",
    val category: String,
    val programType: String,
    val format: String,
    val tags: List<String> = emptyList(),
    val coverUri: String? = null,
    val coverStyle: Int = 0,
    val university: String,
    val location: String = "",
    val meetingLink: String = "",
    val price: Long,
    val earlyBirdPrice: Long? = null,
    val earlyBirdUntil: Long? = null,
    val quota: Int,
    val hasCertificate: Boolean,
    val minAttendancePercent: Int,
    val benefits: List<String> = emptyList(),
    val publish: Boolean,
    val sessions: List<SessionInput>,
)

@Serializable data class IdResponse(val id: String)
@Serializable data class CheckInRequest(val sessionId: String, val ticket: String)

@Serializable
data class CheckInResponse(val userId: String, val name: String, val enrollmentId: String, val ticketCode: String, val alreadyCheckedIn: Boolean)

@Serializable data class AttendanceRequest(val enrollmentId: String, val sessionId: String, val attended: Boolean)
@Serializable data class DoneRequest(val done: Boolean)
@Serializable data class AnnouncementRequest(val title: String, val message: String)
@Serializable data class MaterialRequest(val title: String, val type: String, val uri: String)
@Serializable data class PayoutRequest(val amount: Long, val destination: String, val accountNumber: String)

/** NestJS error body: `message` is a string, or a list of validation messages. */
@Serializable
data class ApiError(val statusCode: Int = 0, val message: kotlinx.serialization.json.JsonElement? = null, val error: String? = null)
