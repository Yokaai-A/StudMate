package com.example.studmate.data.repo

import android.content.Context
import androidx.room.withTransaction
import com.example.studmate.data.local.AppDatabase
import com.example.studmate.data.prefs.SessionStore
import com.example.studmate.data.remote.StudMateApi
import com.example.studmate.data.remote.SyncResponse
import com.example.studmate.data.remote.apiCall
import com.example.studmate.notif.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The server (`backend/`, NestJS + PostgreSQL) is the source of truth; Room is a read cache the UI observes.
 * Every change goes to the API first and is followed by [sync], which swaps the cache for a fresh snapshot.
 */
class SyncRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val api: StudMateApi,
    private val session: SessionStore,
) {
    private val mutex = Mutex()
    private val _syncing = MutableStateFlow(false)
    val syncing: StateFlow<Boolean> = _syncing.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    /** Last sync failure (e.g. backend offline), shown as a banner; cleared by the next successful sync. */
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    suspend fun sync(): Result<Unit> = mutex.withLock {
        if (session.tokenNow() == null) return@withLock Result.success(Unit)
        _syncing.value = true
        try {
            val snapshot = apiCall { api.sync() }
            store(snapshot)
            announceNew(snapshot)
            _lastError.value = null
            Result.success(Unit)
        } catch (e: Exception) {
            _lastError.value = e.message
            Result.failure(e)
        } finally {
            _syncing.value = false
        }
    }

    /** Runs [action] against the API, then refreshes the cache. A failed refresh does not fail the action. */
    suspend fun <T> mutate(action: suspend StudMateApi.() -> T): Result<T> = runCatching {
        apiCall { api.action() }
    }.onSuccess { sync() }

    suspend fun clear() = db.withTransaction { db.cacheDao().clearAll() }

    private suspend fun store(s: SyncResponse) = db.withTransaction {
        val cache = db.cacheDao()
        cache.clearAll()
        db.userDao().upsertAll(s.users.map { it.toEntity() } + s.me.toEntity())
        db.classDao().upsertAll(s.classes.map { it.toEntity() })
        db.classDao().upsertSessions(s.sessions.map { it.toEntity() })
        db.enrollmentDao().upsertAll(s.enrollments.map { it.toEntity() })
        db.enrollmentDao().insertAttendanceAll(s.attendance.map { it.toEntity() })
        db.communityDao().upsertReviews(s.reviews.map { it.toEntity() })
        cache.upsertMaterials(s.materials.map { it.toEntity() })
        db.communityDao().upsertPosts(s.posts.map { it.toEntity() })
        cache.upsertAnnouncements(s.announcements.map { it.toEntity() })
        db.communityDao().upsertNotifications(s.notifications.map { it.toEntity() })
        cache.upsertPayouts(s.payouts.map { it.toEntity() })
        cache.upsertOrgAdmins(s.orgAdmins.map { it.toEntity() })
    }

    /** Shows a system notification for unread items that arrived since the previous sync. */
    private suspend fun announceNew(s: SyncResponse) {
        val seen = session.lastNotificationSeen()
        val newest = s.notifications.maxOfOrNull { it.createdAt } ?: return
        if (seen > 0) {
            s.notifications.filter { !it.isRead && it.createdAt > seen }.take(3).forEach {
                NotificationHelper.show(context, it.title, it.body, it.deepLink ?: it.classId?.let { id -> "studmate://class/$id" })
            }
        }
        if (newest > seen) session.setLastNotificationSeen(newest)
    }
}
