# Third-party engine review: FoldCraftLauncher

Review date: 2026-12-05

## Upstream project

- Project: FoldCraftLauncher (FCL Team)
- Repository: https://github.com/FCL-Team/FoldCraftLauncher
- English overview: https://github.com/FCL-Team/FoldCraftLauncher/blob/main/README_EN.md
- License file: https://github.com/FCL-Team/FoldCraftLauncher/blob/main/LICENSE
- Declared project license: GNU General Public License v3.0 (GPL-3.0).

The upstream README describes FCL as an Android Minecraft Java launcher based on HMCL core functionality and the Amethyst-Android backend. It lists support for Minecraft versions, multiple mod loaders, Java runtimes, resource management, and renderer plugins.

## Dependency and license notes

The upstream README lists components with separate licenses, including:
- Amethyst-Android — GPL-3.0
- Caciocavallo / cacio-tta — GPL-2.0 with Classpath Exception
- MobileGlues — LGPL-2.1
- OpenAL Soft — LGPL-2.1
- Terracotta — AGPL-3.0
- TouchController — LGPL-3.0
- OpenJDK builds — GPL-2.0 with Classpath Exception
- Other components under Apache-2.0, MIT, BSD, Zlib, 0BSD, and other terms.

This is an initial review of upstream project metadata, not a complete legal review of every transitive dependency or binary.

## ZENYX integration status

- ZENYX has not copied or vendored FCL source code.
- ZENYX contains its own engine interface and lifecycle coordinator.
- No FCL engine adapter is connected.
- No FCL dependency or native binary is bundled.
- Before adopting or distributing FCL-derived code, ZENYX must preserve copyright and license notices, provide corresponding source, and meet GPL-3.0 obligations for covered derivative works. Separate dependency licenses must also be reviewed individually.
- A distribution/release review is required before publishing a combined launcher build.

## Next engineering checks

1. Review the exact FCL release/tag selected for integration, not just the moving main branch.
2. Map the smallest viable Android engine boundary and required native/runtime components.
3. Check Android SDK/NDK, ABI, minSdk, and Gradle compatibility against ZENYX.
4. Decide the appropriate GPL-compatible integration and distribution arrangement.
5. Add license texts, notices, source links, and reproducible-build information as required before redistribution.
