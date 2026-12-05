# ZENYX

**ZENYX** is an Android Minecraft launcher project focused on Java Edition, with a safe handoff to the official Minecraft Android app for Bedrock Edition.

## Current implementation

- Android application foundation using Kotlin and Jetpack Compose
- ZENYX home dashboard
- Bottom navigation for Home, Versions, Downloads, Mods, and Settings
- Side navigation for secondary launcher sections
- Initial navigation and feature-status screens
- Minecraft version discovery from Mojang's official version manifest, with offline preset fallback
- Read-only device diagnostics and refreshable memory metrics
- Pocket Edition screen that detects and opens the official Minecraft Android app when installed
- Engine integration contract with a safe disconnected-engine state
- Unit tests for memory calculations and engine lifecycle behavior
- GitHub Actions workflow that runs unit tests before building the debug APK

The launcher UI and official Bedrock app handoff are implemented. Minecraft Java engine integration, Microsoft authentication, Java game downloads, mod installation, and cloud services are **not** connected yet. Version discovery currently reads metadata only; it does not download or install game files.

## Planned platform

- Minecraft Java integration based on a reviewed and compatible launcher engine
- Microsoft sign-in and entitlement-aware account handling
- Version, profile, mod-loader, mod, shader, and resource-pack management
- In-game content center and building downloader
- Cloud backup, sync, and web dashboard
- Low-memory optimization and real-device performance testing

## Build

The GitHub Actions workflow runs JVM unit tests and builds a debug APK on pushes to `main` and on manual dispatch.

Open **Actions → Android Debug Build**, then download the `zenyx-debug-apk` artifact from a successful run. Extract the ZIP and install the contained `app-debug.apk`; the artifact ZIP itself is not an APK.

## Important notes

- A ZENYX account does not grant Minecraft ownership. Microsoft authentication and valid game entitlements are required for supported official account flows.
- Bedrock gameplay uses the official Minecraft app when installed and licensed.
- Performance depends on the device, renderer, game version, resolution, mods, and settings. No fixed FPS is guaranteed.
- Planned features are not considered complete until implemented and tested.
