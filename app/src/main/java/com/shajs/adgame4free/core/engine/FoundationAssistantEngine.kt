package com.shajs.adgame4free.core.engine

import com.shajs.adgame4free.core.model.AssistantState
import com.shajs.adgame4free.core.model.AssistantStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FoundationAssistantEngine : AssistantEngine {
    private val mutableState = MutableStateFlow(AssistantState())
    override val state: StateFlow<AssistantState> = mutableState.asStateFlow()

    override fun pause() {
        mutableState.value = mutableState.value.copy(
            status = AssistantStatus.PAUSED,
            statusMessage = "Asistente en pausa."
        )
    }

    override fun reset() {
        mutableState.value = AssistantState()
    }
}
