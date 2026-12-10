package com.momoit.momolife.core

import android.util.Log
import com.momoit.momolife.BuildConfig

/**
 * Privacy-by-design logger: suppresses debug traces in release builds and never logs
 * free-form personal text, notes, titles, monetary values, or policy references.
 */
object PrivacyLogger {
    private const val TAG = "MomoLifeVault"

    fun debugEvent(event: String, metadata: Map<String, String> = emptyMap()) {
        if (!BuildConfig.DEBUG) return
        val safeLine = formatSafeLine(event, metadata)
        runCatching { Log.d(TAG, safeLine) }
    }

    fun warnEvent(event: String, errorType: String) {
        val safeLine = formatSafeLine(event, mapOf("errorType" to sanitizeToken(errorType)))
        runCatching { Log.w(TAG, safeLine) }
    }

    fun formatSafeLine(event: String, metadata: Map<String, String> = emptyMap()): String {
        val allowedKeys = setOf(
            "recordId", "draftId", "opId", "operation",
            "kind", "version", "count", "errorType", "status", "tier", "outcome"
        )
        val filtered = metadata.entries
            .filter { it.key in allowedKeys }
            .joinToString(" ") { "${it.key}=${sanitizeToken(it.value)}" }
        val cleanEvent = sanitizeToken(event)
        return if (filtered.isBlank()) "event=$cleanEvent" else "event=$cleanEvent $filtered"
    }

    private fun sanitizeToken(raw: String): String {
        return raw.replace(Regex("[^A-Za-z0-9_.-]"), "_").take(48)
    }
}
