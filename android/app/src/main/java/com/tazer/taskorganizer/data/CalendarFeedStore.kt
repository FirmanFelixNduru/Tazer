package com.tazer.taskorganizer.data

import android.content.Context
import com.tazer.taskorganizer.domain.CalendarFeedUrl
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Langganan URL iCal/ICS Google Calendar (v2.1.0). The private address lives in app-private SharedPreferences, which
 * Android backup rules exclude, and it is never written to logs, the sync journal, backups or exports.
 */
class CalendarFeedStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("tazer_calendar_feed", Context.MODE_PRIVATE)

    fun url(uid: String): String? = preferences.getString("url_$uid", null)

    fun lastSyncAt(uid: String): Long = preferences.getLong("synced_$uid", 0L)

    fun save(uid: String, raw: String): Boolean {
        val url = CalendarFeedUrl.normalize(raw) ?: return false
        return preferences.edit().putString("url_$uid", url).remove("synced_$uid").commit()
    }

    fun remove(uid: String) = preferences.edit().remove("url_$uid").remove("synced_$uid").commit()

    fun markSynced(uid: String, at: Long) = preferences.edit().putLong("synced_$uid", at).commit()

    /** Downloads the feed into memory; a redirect, non-200 or an oversized body is rejected. */
    suspend fun download(url: String): ByteArray = withContext(Dispatchers.IO) {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 20_000
            connection.instanceFollowRedirects = false
            check(connection.responseCode == 200) { "feed status" }
            connection.inputStream.use { input ->
                val bytes = input.readNBytes(MAX_BYTES + 1)
                check(bytes.size <= MAX_BYTES) { "feed too large" }
                bytes
            }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val MAX_BYTES = 2 * 1024 * 1024
    }
}
