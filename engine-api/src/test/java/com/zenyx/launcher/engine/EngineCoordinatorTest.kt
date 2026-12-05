package com.zenyx.launcher.engine

import kotlinx.coroutines.CancellationException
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
    fun installSuccessMovesCoordinatorToReady() = runBlocking {
        val coordinator = EngineCoordinator(FakeGameEngine())

        val snapshot = coordinator.install(InstallRequest("1.21.4", "default"))

        assertEquals(EnginePhase.READY, snapshot.phase)
        assertEquals("Engine operation completed.", snapshot.message)
        assertEquals(listOf("1.21.4"), snapshot.installedGameVersions)
    }

    @Test
    fun pendingInstallKeepsInstallingPhaseAndMessage() = runBlocking {
        val coordinator = EngineCoordinator(
            FakeGameEngine(installResult = EngineResult.Pending("Downloading game files…"))
        )

        val snapshot = coordinator.install(InstallRequest("1.21.4", "default"))

        assertEquals(EnginePhase.INSTALLING, snapshot.phase)
        assertEquals("Downloading game files…", snapshot.message)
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
        assertEquals("default", snapshot.activeProfileId)
        assertTrue(snapshot.message.contains("accepted"))
    }

    @Test
    fun failedLaunchMovesCoordinatorToFailed() = runBlocking {
        val coordinator = EngineCoordinator(
            FakeGameEngine(launchResult = EngineResult.Failure("Runtime could not start."))
        )

        val snapshot = coordinator.launch(LaunchRequest("default", memoryMegabytes = 1024))

        assertEquals(EnginePhase.FAILED, snapshot.phase)
        assertEquals("Runtime could not start.", snapshot.message)
    }

    @Test
    fun stopSuccessMovesCoordinatorToReadyAndClearsActiveProfile() = runBlocking {
        val coordinator = EngineCoordinator(FakeGameEngine())
        val launched = coordinator.launch(LaunchRequest("default", memoryMegabytes = 1024))
        assertEquals("default", launched.activeProfileId)

        val snapshot = coordinator.stop()

        assertEquals(EnginePhase.READY, snapshot.phase)
        assertEquals(null, snapshot.activeProfileId)
        assertEquals("Engine operation completed.", snapshot.message)
    }

    @Test
    fun engineExceptionBecomesFailedSnapshot() = runBlocking {
        val coordinator = EngineCoordinator(FakeGameEngine(launchError = IllegalStateException("Runtime crashed.")))

        val snapshot = coordinator.launch(LaunchRequest("default", memoryMegabytes = 1024))

        assertEquals(EnginePhase.FAILED, snapshot.phase)
        assertEquals("Runtime crashed.", snapshot.message)
    }

    @Test
    fun cancellationIsPropagatedInsteadOfConvertedToFailure() = runBlocking {
        val coordinator = EngineCoordinator(FakeGameEngine(launchError = CancellationException("Cancelled.")))

        var cancellationPropagated = false
        try {
            coordinator.launch(LaunchRequest("default", memoryMegabytes = 1024))
        } catch (_: CancellationException) {
            cancellationPropagated = true
        }

        assertTrue(cancellationPropagated)
        assertEquals(
            "Cancelled operations must restore the previous stable state.",
            EnginePhase.IDLE,
            coordinator.state.value.phase
        )
    }

    @Test
    fun refreshExceptionBecomesFailedSnapshot() = runBlocking {
        val coordinator = EngineCoordinator(
            FakeGameEngine(statusError = IllegalStateException("Status check failed."))
        )

        val snapshot = coordinator.refresh()

        assertEquals(EnginePhase.FAILED, snapshot.phase)
        assertEquals("Status check failed.", snapshot.message)
    }

    @Test
    fun installFailureIsReportedWithoutMarkingReady() = runBlocking {
        val coordinator = EngineCoordinator(
            FakeGameEngine(installResult = EngineResult.Failure("Download verification failed."))
        )

        val snapshot = coordinator.install(InstallRequest("1.21.4", "default"))

        assertEquals(EnginePhase.FAILED, snapshot.phase)
        assertEquals("Download verification failed.", snapshot.message)
    }

    @Test
    fun stopFailureIsReportedWithoutMarkingReady() = runBlocking {
        val coordinator = EngineCoordinator(
            FakeGameEngine(stopResult = EngineResult.Failure("Could not stop the game process."))
        )

        val snapshot = coordinator.stop()

        assertEquals(EnginePhase.FAILED, snapshot.phase)
        assertEquals("Could not stop the game process.", snapshot.message)
    }

    private class FakeGameEngine(
        private val status: EngineStatus = EngineStatus(available = true),
        private val installResult: EngineResult = EngineResult.Success,
        private val launchResult: EngineResult = EngineResult.Success,
        private val stopResult: EngineResult = EngineResult.Success,
        private val launchError: Exception? = null,
        private val statusError: Exception? = null
    ) : GameEngine {
        override val engineId: String = "test-engine"
        var installCalled = false
        var launchCalled = false

        override suspend fun getStatus(): EngineStatus {
            statusError?.let { throw it }
            return status
        }

        override suspend fun install(request: InstallRequest): EngineResult {
            installCalled = true
            return installResult
        }

        override suspend fun launch(request: LaunchRequest): EngineResult {
            launchCalled = true
            launchError?.let { throw it }
            return launchResult
        }

        override suspend fun stop(): EngineResult = stopResult
    }
}
