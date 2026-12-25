package com.shajs.adgame4free.core.diagnostics

import android.content.Context

/** Privacy-safe local counters and short event history. Stores no UI text, ad content, or screenshots. */
class LocalStatsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun recordObservation(kind: String, confidence: Float) {
        prefs.edit().putInt(KEY_OBSERVATIONS, observations() + 1).apply()
        if (kind == "POSSIBLE_AD_FULLSCREEN" || kind == "POSSIBLE_AD_EMBEDDED") {
            prefs.edit().putInt(KEY_DETECTIONS, detections() + 1).apply()
            addEvent("Posible anuncio detectado · ${(confidence.coerceIn(0f, 1f) * 100).toInt()}%")
        }
    }

    fun recordCloseAttempt() {
        prefs.edit().putInt(KEY_ATTEMPTS, attempts() + 1).apply()
        addEvent("Intento de cierre asistido")
    }

    fun recordCloseResult(success: Boolean) {
        val key = if (success) KEY_VERIFIED else KEY_FAILED
        prefs.edit().putInt(key, prefs.getInt(key, 0) + 1).apply()
        addEvent(if (success) "Cierre verificado" else "Cierre no verificado")
    }

    fun observations() = prefs.getInt(KEY_OBSERVATIONS, 0)
    fun detections() = prefs.getInt(KEY_DETECTIONS, 0)
    fun attempts() = prefs.getInt(KEY_ATTEMPTS, 0)
    fun verified() = prefs.getInt(KEY_VERIFIED, 0)
    fun failed() = prefs.getInt(KEY_FAILED, 0)

    fun recentEvents(): List<String> = (1..MAX_EVENTS)
        .mapNotNull { prefs.getString("event_$it", null) }

    private fun addEvent(event: String) {
        val editor = prefs.edit()
        for (i in MAX_EVENTS downTo 2) {
            val previous = prefs.getString("event_${i - 1}", null)
            if (previous == null) editor.remove("event_$i") else editor.putString("event_$i", previous)
        }
        editor.putString("event_1", "${System.currentTimeMillis()}|$event").apply()
    }

    companion object {
        const val PREFS = "ad_game4free_diagnostics"
        private const val KEY_OBSERVATIONS = "observations"
        private const val KEY_DETECTIONS = "detections"
        private const val KEY_ATTEMPTS = "close_attempts"
        private const val KEY_VERIFIED = "verified_closes"
        private const val KEY_FAILED = "unverified_closes"
        private const val MAX_EVENTS = 8
    }
}
