# PolyHitbox

This independent fork of [Polyfrost/PolyHitbox](https://github.com/Polyfrost/PolyHitbox) uses Cloth Config and Mod Menu. Download the JAR for your Minecraft version from [GitHub Releases](https://github.com/ytingone/PolyHitbox/releases).

PolyHitbox replaces Minecraft's hitboxes with ones you can style, down to which entities get one.

![Styled hitboxes](.github/images/hitboxes.gif)

### What you can change

- Toggle the outline, filled sides, eye height ring and view ray separately
- Custom color and line thickness for each of them
- Solid, dashed or corners-only lines, starting at 1 pixel wide
- 3D boxes or 2D shapes with an option to keep them on screen
- Eight blend modes for mixing hitbox colors with the background
- A different color for the entity you are looking at
- A different color while an entity is in i-frames, so you can see when it can be hit again
- Draw hitboxes on top of their entity

### When they show

- Always, only for the entity under your crosshair, or toggled with a keybind
- Only while you hold items you choose
- Hidden together with the HUD when you press F1
- Hide the hitboxes of arrows stuck in blocks

### Per entity type

All of the above can be set differently for players, yourself, mobs, monsters, projectiles, arrows, fireballs, wither skulls, ender pearls, snowballs and eggs, wind charges, item frames, armor stands, items, end crystals and XP orbs.

## Configuration

Install [Cloth Config](https://modrinth.com/mod/cloth-config) and [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin). To edit settings in-game, install [Mod Menu](https://modrinth.com/mod/modmenu), select **PolyHitbox** in the Mods list, and click **Configure**.

Turn on **Enabled** in General and save. **F3+B** toggles hitboxes by default. To use one key, clear **Toggle Modifier** with Escape and set **Toggle Key**.

To show hitboxes while holding an item, set **Show Condition** to **Held**. In General, add one item ID per row under **Held Items**, such as `bow` or `minecraft:trident`. **Include Offhand** and **Keep Showing For** apply to all categories using Held.

Settings are stored in `config/polyhitbox.json`. When importing an older configuration, PolyHitbox keeps a copy in `config/polyhitbox.json.bak`. Animated colors import as their base color.

## Compatibility

PolyHitbox doesn't work together with Combat Hitboxes.

## Supported versions

Minecraft 1.21.1, 1.21.11, and 26.1–26.4 on Fabric.
