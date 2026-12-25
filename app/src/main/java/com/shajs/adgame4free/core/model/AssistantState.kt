package com.shajs.adgame4free.core.model

enum class AssistantStatus { IDLE, PREPARING, OBSERVING, PAUSED, NEEDS_ATTENTION, ERROR }
enum class AssistantMode { SUPERVISED, SEMI_AUTOMATIC, AUTOMATIC }

data class AssistantState(
    val status: AssistantStatus = AssistantStatus.IDLE,
    val mode: AssistantMode = AssistantMode.SUPERVISED,
    val statusMessage: String = "Panel listo. Configura la app objetivo y activa los permisos que necesites.",
    val processedAds: Int = 0,
    val lastEventAtEpochMillis: Long? = null
)
