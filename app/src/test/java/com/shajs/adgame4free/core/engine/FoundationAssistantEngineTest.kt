package com.shajs.adgame4free.core.engine

import com.shajs.adgame4free.core.model.AssistantStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class FoundationAssistantEngineTest {
    @Test fun initialStateIsIdleAndSafe() {
        val engine = FoundationAssistantEngine()
        assertEquals(AssistantStatus.IDLE, engine.state.value.status)
        assertEquals(0, engine.state.value.processedAds)
    }

    @Test fun pauseMovesEngineToPausedState() {
        val engine = FoundationAssistantEngine()
        engine.pause()
        assertEquals(AssistantStatus.PAUSED, engine.state.value.status)
    }

    @Test fun resetRestoresInitialState() {
        val engine = FoundationAssistantEngine()
        engine.pause()
        engine.reset()
        assertEquals(AssistantStatus.IDLE, engine.state.value.status)
    }
}
