package com.zenyx.launcher.engine

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineCoordinatorTest {
    @Test
    fun refreshReportsUnavailableWhenNoEngineIsConnected() = runBlocking {
        val coordinator = EngineCoordinator(FakeGameEngine(status = EngineStatus(available = false)))

        val snapshot = coordinator.refresh()

        assertEquals(EnginePhase.UNAVAILABLE, snapshot.phase)
        assertEquals("test-engine", snapshot.engineId)
        assertTrue(snapshot.message.isNotBlank())
    }

    @Test
    fun refreshReportsReadyWhenEngineIsAvailable() = runBlocking {
        val coordinator = EngineCoordinator(
            FakeGameEngine(status = EngineStatus(available = true, installedGameVersions = listOf("1.21.4")))
        )

        val snapshot = coordinator.refresh()

        assertEquals(EnginePhase.READY, snapshot.phase)
        assertEquals(listOf("1.21.4"), snapshot.installedGameVersions)
    }

    @Test
    fun installRejectsBlankVersionBeforeCallingEngine() = runBlocking {
        val engine = FakeGameEngine()
        val coordinator = EngineCoordinator(engine)

        val snapshot = coordinator.install(InstallRequest(" ", "default"))

        assertEquals(EnginePhase.FAILED, snapshot.phase)
        assertFalse(engine.installCalled)
    }

    @Test
    fun launchRejectsMemoryBelowMinimumBeforeCallingEngine() = runBlocking {
        val engine = FakeGameEngine()
        val coordinator = EngineCoordinator(engine)

        val snapshot = coordinator.launch(LaunchRequest("default", memoryMegabytes = 511))

        assertEquals(EnginePhase.FAILED, snapshot.phase)
        assertFalse(engine.launchCalled)
    }

    @Test
    fun successfulLaunchMovesCoordinatorToRunning() = runBlocking {
        val coordinator = EngineCoordinator(FakeGameEngine())
        
        val snapshot = coordinator.launch(LaunchRequest("default", memoryMegabytes = 1024))

        assertEquals(EnginePhase.RUNNING, snapshot.phase)
        assertTrue(snapshot.message.contains("accepted"))
    }
    
    private class FakeGameEngine(
        private val status: EngineStatus = EngineStatus(available = true)
    ) : GameEngine {
        override val engineId: String = "test-engine"
        var installCalled = false
        var launchCalled = false

        override suspend fun getStatus(): EngineStatus = status

        override suspend fun install(request: InstallRequest): EngineResult {
            installCalled = true
            return EngineResult.Success
        }

        override suspend fun launch(request: LaunchRequest): EngineResult {
            launchCalled = true
            return EngineResult.Success
        }

        override suspend fun stop(): EngineResult = EngineResult.Success
    }
}
