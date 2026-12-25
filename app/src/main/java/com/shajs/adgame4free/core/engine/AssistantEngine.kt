package com.shajs.adgame4free.core.engine

import com.shajs.adgame4free.core.model.AssistantState
import kotlinx.coroutines.flow.StateFlow

/** Orchestration contract. Capture and UI interaction are intentionally absent in Phase 1. */
interface AssistantEngine {
    val state: StateFlow<AssistantState>
    fun pause()
    fun reset()
}
