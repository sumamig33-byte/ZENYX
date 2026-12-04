# Third-party engine review: Android Minecraft Java launchers

Review date: 2026-12-05

This is an engineering and license inventory, not legal advice or a complete audit of every transitive dependency and binary.

## FoldCraftLauncher — pinned release 1.3.4.9

- Repository: https://github.com/FCL-Team/FoldCraftLauncher
- Exact release: https://github.com/FCL-Team/FoldCraftLauncher/releases/tag/1.3.4.9
- Tag commit: `bc0f903de2721b722742a4a1d72e5d77b8afc1a8`
- License: GNU GPL-3.0 (confirmed from the license file at this tag).
- Android configuration at this tag: minSdk 26, compileSdk 35, targetSdk 34.
- Build toolchain at this tag: Android Gradle Plugin 8.13.2, Kotlin 2.4.10, NDK 27.0.12077973, Java source/target 17, and CMake-based native build.
- ABI packaging supports arm64-v8a, armeabi-v7a, x86, and x86_64, with architecture-specific build selection.
- The release publishes architecture-specific APKs as well as an all-architecture APK.

FCL's upstream README describes an Android Minecraft Java launcher using HMCL-related functionality and the Amethyst-Android backend. Its feature surface includes game versions, mod loaders, Java runtimes, resource management, and renderer plugins.

### Selected dependency license inventory

The upstream dependency list includes components under several different licenses, including:
- Amethyst-Android — GPL-3.0
- Caciocavallo / cacio-tta — GPL-2.0 with Classpath Exception
- MobileGlues — LGPL-2.1
- OpenAL Soft — LGPL-2.1
- Terracotta — AGPL-3.0
- TouchController — LGPL-3.0
- OpenJDK builds — GPL-2.0 with Classpath Exception
- Other components under Apache-2.0, MIT, BSD, Zlib, 0BSD, and other terms.

This list is not exhaustive. Every component and bundled native library must be inventoried at the exact revision selected for integration.

## ZalithLauncher — pinned release 1.4.1.4 (tag 141400)

- Repository: https://github.com/ZalithLauncher/ZalithLauncher
- Exact release: https://github.com/ZalithLauncher/ZalithLauncher/releases/tag/141400
- Tag commit: `6550846bb8e9496d8c83ed8b3b8d924a1e7b3e1d`
- License: GNU GPL-3.0 (confirmed from the license file at this tag).
- Android configuration at this tag: minSdk 26, compileSdk 34, targetSdk 34.
- Build toolchain at this tag: Kotlin 2.0.21, NDK 25.2.9519653, Java source/target 8, and ndk-build native integration.
- ABI packaging supports arm64-v8a, armeabi-v7a, x86, and x86_64.
- Its README describes the launcher as based on PojavLauncher and lists additional code libraries, including HMCL-derived source.

Zalith's release source also contains project-specific build configuration and bundled native/runtime assets. Those files, keys, signing material, app identity, and assets must not be copied into ZENYX.

## ZENYX compatibility comparison

Current ZENYX app configuration:
- minSdk 24, compileSdk 35, targetSdk 35.
- Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Java 17.
- No NDK/CMake/ndk-build engine configuration is currently enabled.

Compatibility findings:
1. Both pinned launcher releases require Android API 26 or newer. ZENYX currently declares API 24. A direct integration would therefore require raising ZENYX minSdk to 26, or designing and maintaining a separate lower-API fallback.
2. FCL 1.3.4.9 uses a newer Android/Kotlin/NDK toolchain than ZENYX. Its build cannot be assumed to drop into the current single-module app unchanged.
3. Zalith 1.4.1.4 has a closer Kotlin version but still has its own native build, runtime assets, dependencies, and app-level assumptions.
4. Both engines need ABI-specific native libraries and Java runtime assets. A successful ZENYX dashboard build does not validate those native components.
5. A launcher engine is a substantial subsystem, not a small Maven dependency. Integration needs a dedicated module/adapter, native packaging plan, runtime storage plan, and physical-device testing.

## License and distribution gate

- GPL-3.0 permits commercial use, modification, and distribution when its conditions are met; it is not a permissive license.
- If ZENYX incorporates or distributes a covered derivative/combined work, the applicable GPL obligations must be reviewed and satisfied, including source availability, license/copyright notices, and user rights.
- Review each dependency and native binary under its own license. AGPL-3.0 and LGPL components need particular attention to their separate obligations.
- Do not reuse upstream signing keys, private credentials, branded assets, proprietary service agreements, or project identity.
- Do not bundle Minecraft game files or proprietary assets without permission.
- Obtain a qualified legal review before publishing a combined or modified engine distribution.

## ZENYX integration status

- ZENYX has not copied or vendored FCL or Zalith source code.
- ZENYX contains its own engine interface and lifecycle coordinator.
- No real Java engine adapter is connected.
- No third-party engine dependency or native binary is bundled.
- The app must continue to report the engine as unavailable until a real adapter is implemented and tested.

## Next engineering checks

1. Choose which upstream project, if any, is technically and legally suitable.
2. Complete a file-level source and dependency/license inventory at the pinned commit.
3. Decide whether ZENYX will adopt API 26 as its minimum supported Android version.
4. Design the separate engine module and ABI/runtime packaging boundary.
5. Add license texts, notices, source links, and reproducible-build information before redistribution.
6. Build and test on physical devices across supported ABIs and Android versions.
