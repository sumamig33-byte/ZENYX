package com.zenyx.launcher.engine

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineCoordinatorConcurrencyTest {
    @Test
    fun engineOperationsAreSerialized() = runBlocking {
        val statusEntered = CompletableDeferred<Unit>()
        val releaseStatus = CompletableDeferred<Unit>()
        var stopCalled = false

        val engine = object : GameEngine {
            override val engineId: String = "serialization-test"

            override suspend fun getStatus(): EngineStatus {
                statusEntered.complete(Unit)
                releaseStatus.await()
                return EngineStatus(available = false)
            }

            override suspend fun install(request: InstallRequest): EngineResult = EngineResult.Success
            override suspend fun launch(request: LaunchRequest): EngineResult = EngineResult.Success

            override suspend fun stop(): EngineResult {
                stopCalled = true
                return EngineResult.Success
            }
        }

        val coordinator = EngineCoordinator(engine)
        val refresh = async(start = CoroutineStart.UNDISPATCHED) { coordinator.refresh() }
        statusEntered.await()

        val stop = async(start = CoroutineStart.UNDISPATCHED) { coordinator.stop() }
        yield()
        assertFalse("stop must wait while refresh owns the operation lock", stopCalled)

        releaseStatus.complete(Unit)
        refresh.await()
        val stopped = stop.await()

        assertTrue(stopCalled)
        assertEquals(EnginePhase.READY, stopped.phase)
        assertEquals(null, stopped.activeProfileId)
    }
}
