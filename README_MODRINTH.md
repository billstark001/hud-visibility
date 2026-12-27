# HUD Visibility

Hide or keep individual world overlays and first-person hands when pressing F1, and configure the same features while the HUD is visible.

Independent switches for entity hitboxes (F3+B), chunk borders (F3+G), player names, other entity names, text-display custom names, text-display content, and hands with held items.
The two F1 states have separate settings. Defaults allow normal rendering with the HUD visible and hide these features with F1.
F3 toggle states are preserved. Octrees and other debug renderers are unaffected.

Requires **Cloth Config**, plus **Fabric API** on Fabric. Configure through **Options → HUD Visibility**, Mod Menu, or NeoForge's Mods screen.
Supports English, Simplified Chinese, Traditional Chinese, and Japanese.

Minecraft 1.21.1, 1.21.11, 26.2, 26.3, 26.4, and 26.4.1 on Fabric and NeoForge. Select a file listing your game version and loader.
When the Fabric download lists both 26.4 and 26.4.1, the same JAR works for either patch. NeoForge downloads remain separate.
On 26.4 and 26.4.1, use Java 25 and Cloth Config 26.4.173 or newer. Fabric requires Fabric Loader 0.20.0 or newer.
Shader compatibility is designed around narrow geometry-generation hooks but has not been tested with Iris/Sodium or shader packs.
