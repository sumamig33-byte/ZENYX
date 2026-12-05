# ZENYX Development Roadmap

This roadmap distinguishes the current code from planned work. A checkbox is marked complete only after implementation and verification.

## Phase 1 — Android launcher foundation

- [x] Kotlin / Jetpack Compose Android application shell
- [x] ZENYX dashboard foundation
- [x] Bottom navigation: Home, Versions, Downloads, Mods, Settings
- [x] Secondary side navigation drawer
- [x] GitHub Actions debug APK workflow
- [x] Read-only device diagnostics and refreshable memory metrics screens
- [x] Add an account selection screen foundation with clear Microsoft and local-profile limitations
- [x] Verify the latest application code build and unit tests on GitHub Actions
- [ ] Install and smoke-test on physical Android devices

## Phase 2 — Architecture and game engine

- [x] Compare pinned FoldCraftLauncher and ZalithLauncher releases and record SDK, toolchain, and ABI constraints
- [ ] Complete source, dependency, notice, and license review for the selected engine
- [x] Define the Kotlin engine integration contract and document the adapter boundary
- [x] Add a serialized engine lifecycle coordinator with observable state
- [x] Extract the engine contract, coordinator, and safe fallback into a dedicated Android library module
- [x] Move engine lifecycle unit tests into the dedicated module
- [x] Record the initial FoldCraftLauncher license and dependency review
- [ ] Decide whether ZENYX minimum Android version should move from API 24 to API 26
- [x] Separate app UI module from the engine API module
- [ ] Integrate a compatible Minecraft Java launcher engine
- [ ] Implement game file installation and Java runtime management
- [x] Load recent release and snapshot version IDs from Mojang's official version manifest
- [ ] Implement versioned game directories, loader installation, and launch configuration
- [ ] Test real game launch and shutdown on supported devices

## Phase 3 — Accounts and Bedrock handoff

- [ ] Implement Microsoft OAuth using a supported public-client flow
- [ ] Store tokens using Android secure storage; never collect Microsoft passwords
- [ ] Check account identity and Minecraft entitlement before official Java launch
- [ ] Add local/offline profiles with clear limitations
- [x] Detect the official Minecraft Android app and provide a safe Bedrock handoff

## Phase 4 — Content and in-game services

- [ ] Implement mod, shader, resource-pack, map, and modpack management
- [ ] Build the ZENYX building library and supported structure import pipeline
- [ ] Add background downloads, integrity checks, and compatibility warnings
- [ ] Add an in-game center using supported game/mod integration points
- [ ] Clearly separate content that can be applied live from changes requiring restart

## Phase 5 — Cloud and website

- [ ] Design a separate backend and API
- [ ] Implement Microsoft-linked ZENYX account identity
- [ ] Add encrypted backup and sync services
- [ ] Build the official responsive website and cloud dashboard
- [ ] Add community, creator, support, and administration services

## Phase 6 — Quality, security, and release

- [x] Add JVM unit tests for memory metrics and engine lifecycle behavior
- [ ] Add UI and device integration tests
- [x] Run JVM unit tests before every Android debug build in GitHub Actions
- [ ] Add signed release and distribution checks
- [ ] Verify downloaded files and publish signed releases
- [ ] Test Android versions and supported CPU architectures
- [ ] Benchmark low-memory devices, including 2 GB RAM devices
- [ ] Document known limitations and publish release notes

## Performance policy

A fixed FPS target cannot be guaranteed. Performance depends on hardware, renderer, Minecraft version, resolution, world complexity, mods, and thermal limits. ZENYX will use measured device testing rather than promise a specific frame rate.
