package com.zenyx.launcher.engine

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UnavailableGameEngineTest {
    private val engine = UnavailableGameEngine()

    @Test
    fun statusAlwaysReportsEngineUnavailable() = runBlocking {
        val status = engine.getStatus()

        assertEquals(false, status.available)
        assertTrue(status.message.contains("not connected"))
    }

    @Test
    fun installNeverReportsSuccessWithoutAnAdapter() = runBlocking {
        val result = engine.install(InstallRequest("1.21.4", "default"))

        assertTrue(result is EngineResult.Failure)
    }

    @Test
    fun launchNeverReportsSuccessWithoutAnAdapter() = runBlocking {
        val result = engine.launch(LaunchRequest("default", memoryMegabytes = 1024))

        assertTrue(result is EngineResult.Failure)
    }

    @Test
    fun coordinatorKeepsLauncherUnavailableUntilAnAdapterIsConnected() = runBlocking {
        val coordinator = EngineCoordinator(engine)

        val snapshot = coordinator.refresh()

        assertEquals(EnginePhase.UNAVAILABLE, snapshot.phase)
        assertEquals(engine.engineId, snapshot.engineId)
    }

    @Test
    fun coordinatorRejectsLaunchInsteadOfShowingRunningState() = runBlocking {
        val coordinator = EngineCoordinator(engine)

        val snapshot = coordinator.launch(LaunchRequest("default", memoryMegabytes = 1024))

        assertEquals(EnginePhase.FAILED, snapshot.phase)
        assertTrue(snapshot.message.contains("no game engine"))
    }
}
