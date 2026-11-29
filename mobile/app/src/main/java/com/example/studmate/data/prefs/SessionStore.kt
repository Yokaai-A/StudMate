package com.example.studmate.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.studmate.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "studmate_prefs")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
)

class SessionStore(private val context: Context) {
    private object Keys {
        val userId = stringPreferencesKey("current_user_id")
        val organizerMode = booleanPreferencesKey("organizer_mode")
        val themeMode = stringPreferencesKey("theme_mode")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val radarLocal = booleanPreferencesKey("radar_local")
        val accessToken = stringPreferencesKey("access_token")
        val lastNotifSeen = longPreferencesKey("last_notification_seen")
    }

    val currentUserId: Flow<String?> = context.dataStore.data.map { it[Keys.userId] }
    val organizerMode: Flow<Boolean> = context.dataStore.data.map { it[Keys.organizerMode] ?: false }
    val radarLocal: Flow<Boolean> = context.dataStore.data.map { it[Keys.radarLocal] ?: false }
    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            themeMode = p[Keys.themeMode]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            dynamicColor = p[Keys.dynamicColor] ?: false,
        )
    }

    suspend fun currentUserIdNow(): String? = currentUserId.first()

    suspend fun tokenNow(): String? = context.dataStore.data.first()[Keys.accessToken]

    /** Stores the signed-in user and their API token together. */
    suspend fun signIn(userId: String, token: String) = context.dataStore.edit {
        it[Keys.userId] = userId
        it[Keys.accessToken] = token
    }

    suspend fun signOut() = context.dataStore.edit {
        it.remove(Keys.userId)
        it.remove(Keys.accessToken)
        it.remove(Keys.lastNotifSeen)
        it[Keys.organizerMode] = false
    }

    suspend fun lastNotificationSeen(): Long = context.dataStore.data.first()[Keys.lastNotifSeen] ?: 0L
    suspend fun setLastNotificationSeen(at: Long) = context.dataStore.edit { it[Keys.lastNotifSeen] = at }

    suspend fun setOrganizerMode(enabled: Boolean) = context.dataStore.edit { it[Keys.organizerMode] = enabled }
    suspend fun setRadarLocal(local: Boolean) = context.dataStore.edit { it[Keys.radarLocal] = local }
    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[Keys.themeMode] = mode.name }
    suspend fun setDynamicColor(enabled: Boolean) = context.dataStore.edit { it[Keys.dynamicColor] = enabled }
}
