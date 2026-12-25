package com.shajs.adgame4free.data.settings

import com.shajs.adgame4free.core.model.AssistantMode

data class AssistantSettings(
    val preferredMode: AssistantMode = AssistantMode.SUPERVISED,
    val hapticsEnabled: Boolean = true,
    val diagnosticsEnabled: Boolean = true
)
