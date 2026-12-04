package com.zenyx.launcher.engine

/**
 * Stable boundary between the ZENYX UI and a Minecraft Java launcher engine.
 *
 * Implementations must be supplied by a separately reviewed engine adapter.
 * This interface does not itself install or launch Minecraft.
 */
interface GameEngine {
    val engineId: String

    suspend fun getStatus(): EngineStatus

    suspend fun install(request: InstallRequest): EngineResult

    suspend fun launch(request: LaunchRequest): EngineResult

    suspend fun stop(): EngineResult
}

data class EngineStatus(
    val available: Boolean,
    val installedGameVersions: List<String> = emptyList(),
    val activeProfileId: String? = null,
    val message: String = ""
)

data class InstallRequest(
    val minecraftVersion: String,
    val profileId: String,
    val loader: ModLoader = ModLoader.VANILLA
)

data class LaunchRequest(
    val profileId: String,
    val javaArguments: List<String> = emptyList(),
    val memoryMegabytes: Int? = null
)

enum class ModLoader {
    VANILLA,
    FABRIC,
    FORGE,
    NEOFORGE,
    QUILT
}

sealed interface EngineResult {
    data object Success : EngineResult
    data class Pending(val message: String) : EngineResult
    data class Failure(val message: String, val cause: Throwable? = null) : EngineResult
}
