# ZENYX Java Engine Integration

## Purpose

Keep the Jetpack Compose launcher independent from the Minecraft Java engine. The app consumes a small Kotlin contract in the separate `:engine-api` Android library module. A reviewed engine adapter will implement that contract later.

## Current status

- The `:engine-api` module owns the `GameEngine` contract, request/result models, lifecycle coordinator, and safe unavailable-engine implementation.
- The app depends on `:engine-api`; engine lifecycle tests run inside that module.
- `UnavailableGameEngine` is the safe default: it reports unavailable and rejects install/launch/stop rather than simulating success.
- There is no real Minecraft engine adapter connected yet.
- ZENYX does not currently download game files, install Java runtimes, authenticate Microsoft accounts, or launch Minecraft.
- The dashboard must continue to show the engine as unavailable until a real adapter reports otherwise.
- The module is deliberately independent of the Compose UI and currently uses only Kotlin, coroutines, and Android library packaging.

## Pinned upstream compatibility findings

The two source releases previously selected for research have now been checked at their exact tags:

| Project | Release tag | minSdk | Key native/build requirements |
|---|---|---:|---|
| FoldCraftLauncher | 1.3.4.9 | 26 | AGP 8.13.2, Kotlin 2.4.10, NDK 27.0.12077973, CMake, Java 17 |
| ZalithLauncher | 141400 / 1.4.1.4 | 26 | Kotlin 2.0.21, NDK 25.2.9519653, ndk-build, Java 8 bytecode |

ZENYX currently uses minSdk 24, AGP 8.7.3, Kotlin 2.0.21, Java 17, and has no engine NDK build configured. Neither upstream engine can be dropped into the current app unchanged.

**Compatibility decision still required:** choose whether ZENYX will raise minSdk to 26 (Android 8.0) for engine support, or keep API 24 support with a separate unsupported-engine/fallback experience. Do not change minSdk until the product support decision and dependency review are complete.

## Planned adapter work

1. Finish the source, license, dependency, and native-binary inventory for the chosen pinned upstream revision.
2. Select a GPL-compatible integration and distribution approach.
3. Add a separately reviewed adapter module that implements the `:engine-api` contract.
4. Plan ABI-specific native packaging, Java runtime provisioning, app-private game directories, and storage cleanup.
5. Implement status, version installation, launch, and stop operations.
6. Add progress, cancellation, error reporting, and recovery behavior.
7. Test installation, launch, and shutdown on physical Android devices for each supported ABI and Android API level.

## Safety and account requirements

- Never ask users to enter Microsoft passwords into ZENYX.
- Use a supported Microsoft public-client authentication flow when account integration is implemented.
- Verify Minecraft ownership/entitlement before official Java launch.
- Local profiles are not a substitute for paid ownership or official multiplayer authentication.
- Do not bundle proprietary Minecraft game files or Java runtime binaries without appropriate rights.
- Never reuse upstream projects' signing keys, credentials, branded assets, or private service configuration.

## Performance

Do not promise a fixed FPS. Measure performance on actual devices and report tested game version, renderer, resolution, memory allocation, and device class.
