# ZENYX Java Engine Integration

## Purpose

Keep the Jetpack Compose launcher independent from the Minecraft Java engine. UI screens call a small Kotlin contract in `com.zenyx.launcher.engine`; a reviewed engine adapter will implement that contract later.

## Current status

- The `GameEngine` interface is an integration boundary only.
- There is no engine adapter connected yet.
- ZENYX does not currently download game files, install Java runtimes, authenticate Microsoft accounts, or launch Minecraft.
- The dashboard must continue to show the engine as unavailable until a real adapter reports otherwise.

## Planned adapter work

1. Review the FoldCraftLauncher and ZalithLauncher source repositories, exact licenses, notices, dependency requirements, and Android compatibility.
2. Select a compatible engine integration approach and preserve all required license notices.
3. Implement an adapter for status, version installation, launch, and stop operations.
4. Add runtime provisioning, profile directories, loader configuration, and progress reporting.
5. Test installation, launch, shutdown, and failure recovery on physical Android devices.

## Safety and account requirements

- Never ask users to enter Microsoft passwords into ZENYX.
- Use a supported Microsoft public-client authentication flow when account integration is implemented.
- Verify Minecraft ownership/entitlement before official Java launch.
- Local profiles are not a substitute for paid ownership or official multiplayer authentication.
- Do not bundle proprietary Minecraft game files or Java runtime binaries without appropriate rights.

## Performance

Do not promise a fixed FPS. Measure performance on actual devices and report tested game version, renderer, resolution, memory allocation, and device class.
