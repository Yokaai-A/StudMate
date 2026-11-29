package com.example.studmate.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studmate.data.local.UserEntity
import com.example.studmate.data.repo.AuthRepository
import com.example.studmate.data.repo.RegisterOutcome
import com.example.studmate.util.GoogleSignIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val infoMessage: String? = null,
    val otpSent: Boolean = false,
)

class AuthViewModel(
    private val authRepo: AuthRepository,
) : ViewModel() {

    val currentUser: StateFlow<UserEntity?> = authRepo.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private fun loading() { _uiState.value = _uiState.value.copy(isLoading = true, error = null, infoMessage = null) }
    private fun failed(t: Throwable, fallback: String, otpSent: Boolean = false) {
        _uiState.value = AuthUiState(error = t.localizedMessage ?: fallback, otpSent = otpSent)
    }

    fun login(email: String, pass: String) = viewModelScope.launch {
        loading()
        authRepo.login(email, pass).fold(
            onSuccess = { _uiState.value = AuthUiState() },
            onFailure = { failed(it, "Gagal masuk") },
        )
    }

    fun register(name: String, email: String, pass: String) = viewModelScope.launch {
        loading()
        authRepo.register(name, email, pass).fold(
            onSuccess = { outcome ->
                _uiState.value = when (outcome) {
                    RegisterOutcome.SignedIn -> AuthUiState()
                    is RegisterOutcome.VerifyEmail -> AuthUiState(infoMessage = "Akun dibuat! Buka tautan verifikasi yang dikirim ke ${outcome.email}, lalu masuk.")
                }
            },
            onFailure = { failed(it, "Gagal mendaftar") },
        )
    }

    fun loginDemo(email: String) = viewModelScope.launch {
        loading()
        authRepo.loginDemo(email).fold(
            onSuccess = { _uiState.value = AuthUiState(infoMessage = "Masuk sebagai akun demo") },
            onFailure = { failed(it, "Akun demo tidak tersedia. Jalankan seed backend dulu.") },
        )
    }

    /** [activityContext] must be an Activity so Credential Manager can show the account picker. */
    fun signInWithGoogle(activityContext: Context) = viewModelScope.launch {
        loading()
        GoogleSignIn.idToken(activityContext)
            .mapCatching { token -> authRepo.signInWithGoogle(token).getOrThrow() }
            .fold(
                onSuccess = { _uiState.value = AuthUiState() },
                onFailure = { failed(it, "Masuk dengan Google gagal") },
            )
    }

    fun completeOnboarding(
        university: String,
        faculty: String = "",
        major: String,
        semester: Int = 4,
        interests: List<String>,
    ) = viewModelScope.launch {
        loading()
        authRepo.completeOnboarding(university, faculty, major, semester, interests).fold(
            onSuccess = { _uiState.value = AuthUiState() },
            onFailure = { failed(it, "Profil gagal disimpan") },
        )
    }

    fun requestCampusOtp(campusEmail: String) = viewModelScope.launch {
        loading()
        authRepo.requestCampusEmailCode(campusEmail).fold(
            onSuccess = { delivery ->
                _uiState.value = AuthUiState(
                    otpSent = true,
                    infoMessage = if (delivery == "EMAIL") "Kode 6 digit dikirim ke $campusEmail." else "Kode 6 digit dikirim ke kotak notifikasi aplikasi.",
                )
            },
            onFailure = { failed(it, "Kode gagal dikirim") },
        )
    }

    fun verifyCampusOtp(code: String) = viewModelScope.launch {
        loading()
        authRepo.confirmCampusEmail(code).fold(
            onSuccess = { _uiState.value = AuthUiState(infoMessage = "Kampus terverifikasi! Badge Verified Campus aktif.") },
            onFailure = { failed(it, "Kode salah", otpSent = true) },
        )
    }

    fun submitKtm(uri: String) = viewModelScope.launch {
        loading()
        authRepo.submitKtm(uri).fold(
            onSuccess = { _uiState.value = AuthUiState(infoMessage = "Foto KTM terkirim untuk ditinjau.") },
            onFailure = { failed(it, "KTM gagal dikirim") },
        )
    }

    fun logout() = viewModelScope.launch { authRepo.logout() }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, infoMessage = null)
    }
}
