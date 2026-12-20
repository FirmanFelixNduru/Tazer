package com.tazer.taskorganizer.domain

import java.net.URI

/**
 * Validation of a private Google Calendar iCal (.ics) feed address (v2.1.0). The address is a secret: it is kept on
 * the device only and [redact] is the only form allowed in messages or logs.
 */
object CalendarFeedUrl {
    private const val MAX_LENGTH = 2048

    /** Returns the https address to download, or null when [raw] is not a usable feed address. */
    fun normalize(raw: String): String? {
        val text = raw.trim()
        if (text.isEmpty() || text.length > MAX_LENGTH || text.any { it.isWhitespace() || it.isISOControl() }) return null
        val https = when {
            text.startsWith("webcal://", ignoreCase = true) -> "https://" + text.substring("webcal://".length)
            else -> text
        }
        val uri = runCatching { URI(https) }.getOrNull() ?: return null
        if (!"https".equals(uri.scheme, ignoreCase = true) || uri.host.isNullOrBlank() || uri.userInfo != null) return null
        return uri.toString()
    }

    /** Host only: safe to show in the UI and logs. */
    fun redact(url: String): String = runCatching { URI(url).host }.getOrNull()?.let { "$it/…" } ?: "(alamat disembunyikan)"
}
