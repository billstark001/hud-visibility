# Packaged Fabric compatibility test

Use JDK 25 on a machine with a graphical session. Run both clients in sequence.

```powershell
.\gradlew.bat :versions:fabric-26.4:runClientGameTest :versions:fabric-26.4.1:runClientGameTest --no-parallel --max-workers=3
```

By default Gradle builds the 26.4 JAR. To test a trusted CI download byte-for-byte,
append `"-PtestJar=build/candidates/hud-visibility-0.1.0+26.4-fabric.jar"` to that command,
substituting the actual path relative to the project root or an absolute path.

Each Fabric Client GameTest uses its own game directory at
`versions/fabric-<minecraft>/build/run/packaged-<id>/`. Neither test uses the regular development saves.
The test checks the actual game version, Fabric's mod origin, and the loaded client class's code source.
Both runs must print `HUD packaged client PASS` with the **same SHA-256** for the 26.4 JAR.
Compare that hash with the file to be published. A changed binary requires a fresh test.

The test presses F1 and re-enables hands with the HUD hidden. It compares the right-hand
area of three screenshots under `screenshots/`. A named pig fixture also exercises the game
renderer with names enabled and disabled, checking distance and shadow extraction near and
far from the camera. This checks render state for the pig. Use the following checklist for
visual review, held items, debug overlays, other entities, the settings screen and other loaders.

## Acceptance checklist

Run each supported Minecraft/loader pair with its matching Cloth Config (and Fabric API on Fabric).
Build with `releaseChecks --no-parallel` before starting runtime checks.

1. Open Options → HUD Visibility. Check both categories and seven toggles each. Change one toggle, cancel, reopen: unchanged. Save, restart, reopen: persisted.
2. Repeat opening the screen in `en_us`, `zh_cn`, `zh_tw`, and `ja_jp`; check translated labels/tooltips and long Japanese text.
3. In a creative test world, enable F3+B and F3+G. Verify both display with HUD visible, both disappear with F1, and both return after F1 without retoggling either shortcut.
4. Hide only hitboxes in the HUD-visible category: borders stay visible. Reverse the settings: hitboxes stay visible. Toggle F3+B/G while F1 is active, then restore the HUD: the latest vanilla states are respected.
5. Use a second player (or LAN test client), a named mob, a named armor stand, and a `text_display` with both text and a visible custom name. Verify each of the four name/content switches independently in both HUD states. Include below-name scores and team visibility rules.
6. Enable hands in the F1 category: hands/items remain visible while HUD is hidden. Disable hands in the HUD-visible category: both disappear with the HUD still visible. Verify maps, both hands, first/third person, sleeping, and spectator mode.
7. Change unrelated debug settings (such as the octree) and verify that this mod does not suppress them.
8. Optional future compatibility pass: repeat with version-matched Iris/Sodium and a shader pack. This is not part of the initial verified claims.
9. On 26.4 and 26.4.1, enable entity shadows and hide a named mob's name. Walk toward and away from it and verify that its shadow fades at the same distance with the name shown and hidden.

Example text display commands (adapt NBT component syntax to the game's version):
`/summon minecraft:text_display ~ ~1 ~ {text:'"HUD Visibility test"',CustomName:'"Display name"',CustomNameVisible:1b}`

Startup smoke checks validate initialization and Mixin application errors; they do not by themselves prove in-world visual behavior.
