package com.shajs.adgame4free.presentation

import androidx.lifecycle.ViewModel
import com.shajs.adgame4free.core.engine.FoundationAssistantEngine
import com.shajs.adgame4free.core.model.AssistantState
import kotlinx.coroutines.flow.StateFlow

class DashboardViewModel : ViewModel() {
    private val engine = FoundationAssistantEngine()
    val uiState: StateFlow<AssistantState> = engine.state
    fun pause() = engine.pause()
    fun reset() = engine.reset()
}
