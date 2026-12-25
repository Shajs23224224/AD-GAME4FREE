package com.shajs.adgame4free.core.learning

import android.content.Context

/** Stores only coarse screen signatures and verified outcome counts; never content or screenshots. */
class AdaptiveLearningStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun signature(kind: String, closeCandidates: Int, skipDetected: Boolean): String {
        val closeBucket = when {
            closeCandidates <= 0 -> "none"
            closeCandidates == 1 -> "one"
            else -> "many"
        }
        return "${kind.lowercase()}_${closeBucket}_${if (skipDetected) "skip" else "noskip"}"
    }

    fun adjustConfidence(signature: String, rawConfidence: Float): Float {
        val safeRaw = rawConfidence.coerceIn(0f, 1f)
        val successes = prefs.getInt(key(signature, SUCCESS), 0)
        val failures = prefs.getInt(key(signature, FAILURE), 0)
        val samples = successes + failures
        if (samples < MIN_SAMPLES) return safeRaw
        val reliability = (successes + 2f) / (samples + 4f)
        val adjustment = ((reliability - 0.5f) * MAX_ADJUSTMENT)
            .coerceIn(-MAX_ADJUSTMENT / 2f, MAX_ADJUSTMENT / 2f)
        return (safeRaw + adjustment).coerceIn(0f, 1f)
    }

    fun recordOutcome(signature: String, success: Boolean) {
        if (signature.isBlank() || signature.length > 96) return
        val field = key(signature, if (success) SUCCESS else FAILURE)
        prefs.edit().putInt(field, (prefs.getInt(field, 0) + 1).coerceAtMost(MAX_COUNT)).apply()
    }

    private fun key(signature: String, outcome: String): String =
        "adaptive_${outcome}_${signature.hashCode().toUInt().toString(16)}"

    companion object {
        const val PREFS = "ad_game4free_settings"
        private const val SUCCESS = "success"
        private const val FAILURE = "failure"
        private const val MIN_SAMPLES = 3
        private const val MAX_COUNT = 500
        private const val MAX_ADJUSTMENT = 0.16f
    }
}
