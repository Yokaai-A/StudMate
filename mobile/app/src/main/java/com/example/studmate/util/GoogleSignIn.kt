package com.example.studmate.util

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.studmate.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

object GoogleSignIn {
    val isConfigured: Boolean get() = BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()

    /**
     * Opens the Google account picker and returns an ID token for the backend to verify.
     * Needs `GOOGLE_WEB_CLIENT_ID` in local.properties (the same Web client id as the backend's GOOGLE_CLIENT_ID).
     */
    suspend fun idToken(activityContext: Context): Result<String> {
        if (!isConfigured) return Result.failure(IllegalStateException("Masuk dengan Google belum dikonfigurasi (GOOGLE_WEB_CLIENT_ID kosong)."))
        val option = GetGoogleIdOption.Builder()
            .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .setFilterByAuthorizedAccounts(false)
            .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        return try {
            val credential = CredentialManager.create(activityContext).getCredential(activityContext, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                Result.success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                Result.failure(IllegalStateException("Jenis akun tidak didukung."))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(IllegalStateException("Masuk dengan Google dibatalkan."))
        } catch (e: NoCredentialException) {
            Result.failure(IllegalStateException("Tidak ada akun Google di perangkat ini."))
        } catch (e: GetCredentialException) {
            Result.failure(IllegalStateException(e.message ?: "Masuk dengan Google gagal."))
        }
    }
}
