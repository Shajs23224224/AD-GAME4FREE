package com.shajs.adgame4free.core.model

enum class ScreenKind { UNKNOWN, POSSIBLE_AD_FULLSCREEN, POSSIBLE_AD_EMBEDDED, NO_AD_SIGNAL }

data class ScreenObservation(
    val kind: ScreenKind = ScreenKind.UNKNOWN,
    val confidence: Float = 0f,
    val closeControlCandidates: Int = 0,
    val skipTextDetected: Boolean = false,
    val analyzedAtEpochMillis: Long = System.currentTimeMillis(),
    val summary: String = "Esperando el primer análisis."
)
