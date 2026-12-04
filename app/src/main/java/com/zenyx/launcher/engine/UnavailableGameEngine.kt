package com.zenyx.launcher.engine

/**
 * Safe default used until a real, reviewed Minecraft engine adapter is connected.
 *
 * It deliberately rejects every game operation instead of reporting fake success.
 */
class UnavailableGameEngine : GameEngine {
    override val engineId: String = "engine-not-connected"

    override suspend fun getStatus(): EngineStatus = EngineStatus(
        available = false,
        message = "Minecraft Java engine is not connected yet."
    )

    override suspend fun install(request: InstallRequest): EngineResult =
        EngineResult.Failure("Cannot install Minecraft: no game engine is connected.")

    override suspend fun launch(request: LaunchRequest): EngineResult =
        EngineResult.Failure("Cannot launch Minecraft: no game engine is connected.")

    override suspend fun stop(): EngineResult =
        EngineResult.Failure("Cannot stop Minecraft: no game engine is connected.")
}
