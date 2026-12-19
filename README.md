# PolyHitbox

[![Modrinth downloads](https://img.shields.io/modrinth/dt/Mptc0jo6?style=flat&logo=modrinth&label=Modrinth&color=1bd96a)](https://modrinth.com/mod/hitbox)
[![CurseForge downloads](https://img.shields.io/curseforge/dt/1148007?style=flat&logo=curseforge&label=CurseForge&color=f16436)](https://www.curseforge.com/minecraft/mc-mods/polyhitbox)

PolyHitbox replaces Minecraft's hitboxes with ones you can style, down to which entities get one.

![Styled hitboxes](.github/images/hitboxes.gif)

### What you can change

- Toggle the outline, filled sides, eye height ring and view ray separately
- Custom color and line thickness for each of them
- Solid or dashed lines
- A different color for the entity you are looking at
- A different color while an entity is in i-frames, so you can see when it can be hit again
- Draw hitboxes on top of their entity

### When they show

- Always, only for the entity under your crosshair, or toggled with a keybind
- Hidden together with the HUD when you press F1
- Hide the hitboxes of arrows stuck in blocks

### Per entity type

All of the above can be set differently for players, yourself, mobs, monsters, projectiles, arrows, fireballs, wither skulls, item frames, armor stands, items, end crystals and XP orbs.

## Configuration

Install [Cloth Config](https://modrinth.com/mod/cloth-config) and [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin). To edit settings in-game, install [Mod Menu](https://modrinth.com/mod/modmenu), select **PolyHitbox** in the Mods list, and click **Configure**.

Turn on **Enabled** in General and save. **F3+B** toggles hitboxes by default. To use one key, clear **Toggle Modifier** with Escape and set **Toggle Key**.

Settings are stored in `config/polyhitbox.json`. When importing an older configuration, PolyHitbox keeps a copy in `config/polyhitbox.json.bak`. Animated colors import as their base color.

## Compatibility

PolyHitbox doesn't work together with Combat Hitboxes.

## Supported versions

Minecraft 1.21.1, 1.21.11, and 26.1–26.4 on Fabric.

## Support

- Report bugs and ask questions on the [Polyfrost Discord](https://polyfrost.org/discord).
- Check [Polyfrost Status](https://status.polyfrost.org/) if a Polyfrost service is down.
