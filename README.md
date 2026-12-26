# HUD Visibility

A client-side Fabric / NeoForge mod that controls world overlays, name tags, text displays, and first-person hands in both F1 states.

客户端可见性控制：对每项功能分别设置「HUD 显示时」与「HUD 隐藏时（F1）」是否显示。默认正常显示，按 F1 后全部隐藏。

| Independent feature | What it controls |
| --- | --- |
| Entity hitboxes (F3+B) | Boxes, eye-height, direction lines, and the integrated-server hitbox helper |
| Chunk borders (F3+G) | Chunk border geometry only |
| Player name tags | Player names and below-name scores |
| Other entity name tags | Non-player entities except `text_display` |
| Text display name tags | The optional custom name of a `text_display` |
| Text display content | The actual text and background of a `text_display`, independently of its name |
| First-person hands and items | Both hands and held items |

Each feature has two boolean switches. **ON** allows otherwise eligible content; **OFF** suppresses it.
F3+B and F3+G still need to be enabled manually. Changing F1 never changes or resets those debug switches.
Enabling names or hands in the F1 category allows them to remain visible with the HUD hidden.
Name distance, team visibility, invisibility, first-person camera, sleep, and spectator restrictions remain in effect.
Other debug renderers, including octrees, are outside this version's scope.

## Install and configure

Install the matching JAR and **Cloth Config** for your Minecraft version and loader. Fabric also requires **Fabric API**.
Open **Options → HUD Visibility**. Fabric's optional Mod Menu and NeoForge's Mods configuration button open the same Cloth Config screen.
Changes apply when you save; cancelling leaves the active configuration unchanged. No restart is needed.

Languages: English, 简体中文, 繁體中文, 日本語. Minecraft's language selection controls the interface.
Settings are saved as UTF-8 in `config/hud_visibility.properties`. `*.with_hud` and `*.without_hud` correspond to the two categories.
Invalid settings are logged and the existing file is preserved; defaults are used until the file is corrected or explicitly saved through the UI.

## Version matrix

Each Minecraft version has separate Fabric and NeoForge builds.

| Minecraft | Java | Fabric API | NeoForge | Cloth Config |
| --- | --- | --- | --- | --- |
| 1.21.1 | 21 | 0.116.17+1.21.1 | 21.1.262 | 15.0.140 |
| 1.21.11 | 21 | 0.141.4+1.21.11 | 21.11.44 | 21.11.160 |
| 26.2 | 25 | 0.152.2+26.2 | 26.2.0.37-beta | 26.2.155 |
| 26.3 | 25 | 0.161.0+26.3 | 26.3.0.6-beta | 26.3.159 |
| 26.4 | 25 | 0.169.4+26.4 | 26.4.0.34-beta | 26.4.173 |
| 26.4.1 | 25 | 0.170.1+26.4.1 | 26.4.1.5-beta | 26.4.173 |

Choose the JAR for your exact Minecraft version, including the patch number.
Fabric builds for 26.4 and 26.4.1 require Fabric Loader 0.20.0 or newer.

## Build and verify

Run Gradle with JDK 25. Toolchains select Java 21 or 25 for each target.

```powershell
.\gradlew.bat testAll collectArtifacts --no-parallel
```

Use `./gradlew` on Linux/macOS. Output: `build/distributions/hud-visibility-0.1.0+<minecraft>-<loader>.jar`.
Individual tasks look like `:versions:fabric-26.4:build` or `:versions:neoforge-26.4.1:runClient`.
`verifyArtifacts` checks all artifacts, their dependencies, entrypoints, mixins, translations, and Java levels.
Unit tests cover policy combinations, independent feature switches, staged edits, persistence, missing settings, and malformed files.

`scripts/run-local-client-smoke.ps1` launches the selected graphical clients, checks startup logs for initialization and Mixin errors, and stops only the processes it started.
This is a startup check; see [docs/TESTING.md](docs/TESTING.md) for in-world acceptance steps.

## Implementation and compatibility

Shared source uses the template's Manifold `MC_VERSION` preprocessing. `gradle/targets.gradle` owns the dependency matrix.
Mixins cancel the individual F3+B / F3+G producer, rather than the aggregate debug renderer or final line-rendering pass.
1.21.1 uses the two hitbox helpers and `ChunkBorderRenderer.render`; newer targets use the two individual `emitGizmos` methods.
Names are suppressed during extraction (or at the eligibility query in 1.21.x); `text_display` content is suppressed before its text nodes are generated.
Hands alter only the hand-specific HUD predicate and use the frame's HUD snapshot on 26.x.
No framebuffer, shader uniform, depth state, global HUD flag, or F3 setting is changed.

These narrow hooks are intended to reduce shader conflicts. **Iris/Sodium/shader-pack compatibility has not been tested.**
Third-party mods that replace these producers or draw their own overlays may need separate integration.

Based on [billstark001/multi-version-loader-example-mod](https://github.com/billstark001/multi-version-loader-example-mod). MIT license; upstream notices retained.

## CI and releases

CI checks workflow syntax, the Gradle wrapper, unit tests, all builds, Mixin targets, metadata, translations and release packaging.
Tagging `v<mod_version>` publishes a GitHub Release with all matching JARs, SHA-256 checksums and a source/artifact manifest.
Supplemental releases use a separate tag such as `mc-26.4-v0.1.0` and include only the selected Minecraft series.
Modrinth publishing is an explicit option on a manual release run; configure `MODRINTH_PROJECT_ID` and `MODRINTH_TOKEN` first.
See [docs/RELEASING.md](docs/RELEASING.md) for validation, tagging and retry instructions.
