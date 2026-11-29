package com.example.studmate.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** `backend/src/mobile/mobile.controller.ts`, mounted under `/api/mobile`. */
interface StudMateApi {
    @POST("mobile/auth/register") suspend fun register(@Body body: RegisterRequest): AuthResponse
    @POST("mobile/auth/login") suspend fun login(@Body body: LoginRequest): AuthResponse
    @POST("mobile/auth/google") suspend fun google(@Body body: GoogleRequest): AuthResponse

    @GET("mobile/sync") suspend fun sync(): SyncResponse

    @PATCH("mobile/me") suspend fun updateMe(@Body body: UpdateMeRequest): OkResponse
    @POST("mobile/me/campus-email/request") suspend fun requestCampusOtp(@Body body: EmailRequest): OtpResponse
    @POST("mobile/me/campus-email/confirm") suspend fun confirmCampusOtp(@Body body: CodeRequest): OkResponse
    @POST("mobile/me/ktm") suspend fun submitKtm(@Body body: UriRequest): OkResponse

    @POST("mobile/classes/{classId}/enroll") suspend fun enroll(@Path("classId") classId: String): EnrollmentDto
    @POST("mobile/enrollments/{id}/pay") suspend fun pay(@Path("id") id: String, @Body body: PayRequest): EnrollmentDto
    @POST("mobile/enrollments/{id}/cancel") suspend fun cancel(@Path("id") id: String): OkResponse
    @POST("mobile/enrollments/{id}/certificate") suspend fun claimCertificate(@Path("id") id: String): EnrollmentDto
    @POST("mobile/classes/{classId}/reviews") suspend fun review(@Path("classId") classId: String, @Body body: ReviewRequest): OkResponse
    @POST("mobile/classes/{classId}/posts") suspend fun post(@Path("classId") classId: String, @Body body: PostRequest): OkResponse
    @POST("mobile/notifications/read-all") suspend fun readAll(): OkResponse

    @PUT("mobile/organizer/classes") suspend fun upsertClass(@Body body: UpsertClassRequest): IdResponse
    @DELETE("mobile/organizer/classes/{classId}") suspend fun deleteClass(@Path("classId") classId: String): OkResponse
    @POST("mobile/organizer/classes/{classId}/check-in") suspend fun checkIn(@Path("classId") classId: String, @Body body: CheckInRequest): CheckInResponse
    @PUT("mobile/organizer/attendance") suspend fun setAttendance(@Body body: AttendanceRequest): OkResponse
    @PATCH("mobile/organizer/sessions/{sessionId}") suspend fun setSessionDone(@Path("sessionId") sessionId: String, @Body body: DoneRequest): OkResponse
    @POST("mobile/organizer/classes/{classId}/announcements") suspend fun announce(@Path("classId") classId: String, @Body body: AnnouncementRequest): OkResponse
    @POST("mobile/organizer/classes/{classId}/materials") suspend fun addMaterial(@Path("classId") classId: String, @Body body: MaterialRequest): OkResponse
    @DELETE("mobile/organizer/materials/{id}") suspend fun deleteMaterial(@Path("id") id: String): OkResponse
    @POST("mobile/organizer/payouts") suspend fun payout(@Body body: PayoutRequest): PayoutDto
    @POST("mobile/organizer/admins") suspend fun addOrgAdmin(@Body body: EmailRequest): OkResponse
    @DELETE("mobile/organizer/admins/{id}") suspend fun removeOrgAdmin(@Path("id") id: String): OkResponse
}
