package com.zenyx.launcher.engine

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex

/**
 * Serializes engine operations and exposes lifecycle state for Compose screens.
 * A real GameEngine implementation is required before any game operation can work.
 */
class EngineCoordinator(private val engine: GameEngine) {
    private val operationLock = Mutex()
    private val _state = MutableStateFlow(EngineSnapshot(engineId = engine.engineId))
    val state: StateFlow<EngineSnapshot> = _state.asStateFlow()

    suspend fun refresh(): EngineSnapshot = serialized {
        _state.value = _state.value.copy(
            phase = EnginePhase.CHECKING,
            engineId = engine.engineId,
            message = "Checking Minecraft Java engine…"
        )
        try {
            val status = engine.getStatus()
            _state.value = EngineSnapshot(
                phase = when {
                    !status.available -> EnginePhase.UNAVAILABLE
                    status.activeProfileId != null -> EnginePhase.RUNNING
                    else -> EnginePhase.READY
                },
                engineId = engine.engineId,
                installedGameVersions = status.installedGameVersions,
                activeProfileId = status.activeProfileId,
                message = status.message.ifBlank {
                    if (status.available) "Engine is ready." else "No compatible game engine is connected."
                }
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            fail(error.message ?: "Could not check engine status.")
        }
        _state.value
    }

    suspend fun install(request: InstallRequest): EngineSnapshot = serialized {
        if (request.minecraftVersion.isBlank() || request.profileId.isBlank()) {
            return@serialized fail("A Minecraft version and profile are required.")
        }
        _state.value = _state.value.copy(
            phase = EnginePhase.INSTALLING,
            engineId = engine.engineId,
            message = "Preparing ${request.minecraftVersion}…"
        )
        val result = applyResult({ engine.install(request) }, EnginePhase.READY, EnginePhase.INSTALLING)
        if (result.phase == EnginePhase.READY) {
            _state.value = result.copy(
                installedGameVersions = (result.installedGameVersions + request.minecraftVersion).distinct()
            )
        }
        _state.value
    }

    suspend fun launch(request: LaunchRequest): EngineSnapshot = serialized {
        if (request.profileId.isBlank()) {
            return@serialized fail("Choose a game profile before launching.")
        }
        if (request.memoryMegabytes != null && request.memoryMegabytes < 512) {
            return@serialized fail("Memory allocation must be at least 512 MB.")
        }
        _state.value = _state.value.copy(
            phase = EnginePhase.LAUNCHING,
            engineId = engine.engineId,
            message = "Starting Minecraft…"
        )
        val result = applyResult({ engine.launch(request) }, EnginePhase.RUNNING, EnginePhase.LAUNCHING)
        if (result.phase == EnginePhase.RUNNING) {
            _state.value = result.copy(activeProfileId = request.profileId)
        }
        _state.value
    }

    suspend fun stop(): EngineSnapshot = serialized {
        _state.value = _state.value.copy(
            phase = EnginePhase.STOPPING,
            engineId = engine.engineId,
            message = "Stopping Minecraft…"
        )
        val result = applyResult({ engine.stop() }, EnginePhase.READY, EnginePhase.STOPPING)
        if (result.phase == EnginePhase.READY) {
            _state.value = result.copy(activeProfileId = null)
        }
        _state.value
    }

    private suspend fun <T> serialized(block: suspend () -> T): T {
        operationLock.lock()
        val previousState = _state.value
        try {
            return block()
        } catch (cancelled: CancellationException) {
            // Do not leave the UI stuck in CHECKING/INSTALLING/LAUNCHING after cancellation.
            _state.value = previousState
            throw cancelled
        } finally {
            operationLock.unlock()
        }
    }

    private suspend fun applyResult(
        operation: suspend () -> EngineResult,
        successPhase: EnginePhase,
        pendingPhase: EnginePhase
    ): EngineSnapshot {
        return try {
            applyResult(operation(), successPhase, pendingPhase)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            fail(error.message ?: "The engine operation failed.")
        }
    }

    private fun applyResult(
        result: EngineResult,
        successPhase: EnginePhase,
        pendingPhase: EnginePhase
    ): EngineSnapshot {
        _state.value = when (result) {
            EngineResult.Success -> _state.value.copy(
                phase = successPhase,
                message = if (successPhase == EnginePhase.RUNNING) {
                    "Minecraft launch was accepted by the engine."
                } else {
                    "Engine operation completed."
                }
            )
            is EngineResult.Pending -> _state.value.copy(
                phase = pendingPhase,
                message = result.message
            )
            is EngineResult.Failure -> _state.value.copy(
                phase = EnginePhase.FAILED,
                message = result.message
            )
        }
        return _state.value
    }

    private fun fail(message: String): EngineSnapshot {
        _state.value = _state.value.copy(phase = EnginePhase.FAILED, message = message)
        return _state.value
    }
}
