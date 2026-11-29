package com.example.studmate.data.repo

import com.example.studmate.data.local.UserDao
import com.example.studmate.data.local.UserEntity
import com.example.studmate.data.prefs.SessionStore
import com.example.studmate.data.remote.ApiException
import com.example.studmate.data.remote.AuthResponse
import com.example.studmate.data.remote.CodeRequest
import com.example.studmate.data.remote.EmailRequest
import com.example.studmate.data.remote.GoogleRequest
import com.example.studmate.data.remote.LoginRequest
import com.example.studmate.data.remote.RegisterRequest
import com.example.studmate.data.remote.StudMateApi
import com.example.studmate.data.remote.UpdateMeRequest
import com.example.studmate.data.remote.UriRequest
import com.example.studmate.data.remote.apiCall
import com.example.studmate.domain.OrganizerType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/** Demo accounts created by `npm run prisma:seed:studmate` in `backend/`. */
object DemoAccounts {
    const val PASSWORD = "studmate123"
    data class Account(val email: String, val name: String, val role: String)

    val all = listOf(
        Account("rian.pratama@ui.ac.id", "Rian Pratama", "Peserta"),
        Account("raka.pratama@ui.ac.id", "Raka Pratama", "Tutor"),
        Account("nadya.putri@itb.ac.id", "Nadya Putri", "Tutor"),
        Account("dimas.arya@student.ub.ac.id", "Dimas Arya", "Tutor"),
        Account("sarah.nadya@mail.ugm.ac.id", "Sarah Nadya", "Tutor"),
        Account("akademik@fasilkom.ui.ac.id", "BEM Fasilkom UI", "Organisasi"),
    )
}

sealed interface RegisterOutcome {
    data object SignedIn : RegisterOutcome
    data class VerifyEmail(val email: String) : RegisterOutcome
}

class AuthRepository(
    private val users: UserDao,
    private val session: SessionStore,
    private val api: StudMateApi,
    private val sync: SyncRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = session.currentUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else users.observe(id)
    }

    private suspend fun signedIn(res: AuthResponse) {
        val token = res.accessToken ?: throw ApiException("Server tidak mengirim token masuk.")
        val user = res.user ?: throw ApiException("Server tidak mengirim data akun.")
        sync.clear()
        users.upsert(user.toEntity())
        session.signIn(user.id, token)
        sync.sync()
    }

    suspend fun register(name: String, email: String, password: String): Result<RegisterOutcome> = runCatching {
        require(name.isNotBlank()) { "Nama wajib diisi" }
        require(EMAIL_REGEX.matches(email.trim())) { "Format email tidak valid" }
        require(password.length >= 6) { "Kata sandi minimal 6 karakter" }
        val res = apiCall { api.register(RegisterRequest(name.trim(), email.trim().lowercase(), password)) }
        if (res.emailVerificationRequired) {
            RegisterOutcome.VerifyEmail(res.email ?: email)
        } else {
            signedIn(res)
            RegisterOutcome.SignedIn
        }
    }

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        require(email.isNotBlank() && password.isNotBlank()) { "Isi email dan kata sandi" }
        signedIn(apiCall { api.login(LoginRequest(email.trim().lowercase(), password)) })
    }

    suspend fun loginDemo(email: String): Result<Unit> = login(email, DemoAccounts.PASSWORD)

    /** [idToken] comes from Android Credential Manager; the backend verifies it with Google. */
    suspend fun signInWithGoogle(idToken: String): Result<Unit> = runCatching {
        signedIn(apiCall { api.google(GoogleRequest(idToken)) })
    }

    suspend fun logout() {
        session.signOut()
        sync.clear()
    }

    suspend fun completeOnboarding(university: String, faculty: String, major: String, semester: Int, interests: List<String>): Result<Unit> =
        sync.mutate {
            updateMe(UpdateMeRequest(university = university, faculty = faculty, major = major, semester = semester, interests = interests, onboarded = true))
        }.map { }

    suspend fun updateProfile(bio: String, portfolio: String, orgType: OrganizerType, orgName: String): Result<Unit> =
        sync.mutate {
            updateMe(UpdateMeRequest(bio = bio.trim(), portfolioUrl = portfolio.trim(), organizerType = orgType.name, organizationName = orgName.trim()))
        }.map { }

    /** Returns where the code went: "EMAIL" (campus inbox) or "IN_APP" (notification, when the server has no mail provider). */
    suspend fun requestCampusEmailCode(campusEmail: String): Result<String> {
        val mail = campusEmail.trim().lowercase()
        if (!EMAIL_REGEX.matches(mail)) return Result.failure(IllegalArgumentException("Format email tidak valid"))
        if (!mail.endsWith(".ac.id")) return Result.failure(IllegalArgumentException("Gunakan email resmi kampus berakhiran .ac.id"))
        return sync.mutate { requestCampusOtp(EmailRequest(mail)) }.map { it.delivery }
    }

    suspend fun confirmCampusEmail(code: String): Result<Unit> = sync.mutate { confirmCampusOtp(CodeRequest(code.trim())) }.map { }

    suspend fun submitKtm(uri: String): Result<Unit> = sync.mutate { submitKtm(UriRequest(uri)) }.map { }

    companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
