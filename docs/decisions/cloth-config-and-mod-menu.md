# 0001. Replace OneConfig with Cloth Config and Mod Menu

**Status** — Implemented, [released in 1.4.8.1](../../CHANGELOG.md#1481).

## 1. Context and objectives

OneConfig supplied the settings screen, persistence, color objects and input handling.
Replacing it requires preserving how saved settings reach the renderer, including
per-entity overrides and the default **F3+B** shortcut.

The [build targets](../../settings.gradle.kts) are Minecraft 1.21.1, 1.21.11 and
26.1–26.4 on Fabric. Dropping 1.8.9 on Ornithe lets all supported versions use the
same Cloth Config screen and removes the need for a separate legacy UI.

## 2. Design decisions

| Decision | Rationale and trade-off |
| --- | --- |
| Require Cloth Config and Fabric Language Kotlin. Suggest Mod Menu. | Mod Menu provides the in-game entry point. Players without it can use saved settings or edit the file between sessions. Cloth Config remains a required dependency in either case. |
| Keep persistence in PolyHitbox using Gson. | The client can load settings and save toggle changes without opening a screen. PolyHitbox owns format compatibility and error handling. |
| Store colors as signed 32-bit ARGB integers. | Cloth's alpha color fields and the renderer can exchange values directly. Animated colors lose their animation. |
| Store a trigger and an optional keyboard modifier by Minecraft key name. | This represents F3+B, a single key or a mouse button. It limits the combinations that can be imported. |

[Fabric metadata](../../src/main/resources/fabric.mod.json) declares the entry points
and runtime dependencies. The [Gradle build](../../build.gradle.kts) and
[Stonecutter properties](../../stonecutter.properties.toml) select compatible
library versions and publish the same dependency requirements.

Mod Menu requires a square PNG for the mod icon. Fabric metadata points to the
[128×128 PNG](../../src/main/resources/assets/polyhitbox/polyhitbox.png).
Re-export it whenever the [source SVG](../../src/main/resources/assets/polyhitbox/polyhitbox.svg) changes.

## 3. Loading, migration and saving

At client startup, [PolyHitboxClient](../../src/main/kotlin/org/polyfrost/polyhitbox/PolyHitboxClient.kt)
calls [ModConfig.load](../../src/main/kotlin/org/polyfrost/polyhitbox/config/ModConfig.kt).
Global settings live at the root of `config/polyhitbox.json`. The `categories`
map uses enum names such as `DEFAULT` and `ARROW` as keys, independent of tab labels.

| File at startup | Result |
| --- | --- |
| Missing | Populate all categories and write defaults. Custom rendering starts disabled. |
| Contains `categories` | Read the current format and supply defaults for missing categories in memory. |
| Lacks `categories` | Import legacy fields in memory. After successful conversion, copy the original to `polyhitbox.json.bak` if that backup is absent. |

For each legacy category, the importer reads its nested object if present and
falls back to the root otherwise. It strips the category prefix, so
`ARROW_showGrounded` becomes `categories.ARROW.showGrounded`.

- **Colors.** Read the RGBA array from `value` or `rgba`. For example,
  `[18, 52, 86, 128]` becomes `0x80123456`, with alpha in the high byte.
- **Line settings.** When `lineStyle` exists, value 2 means dashed and all other
  values mean normal. Convert old pixel widths to multiples of the vanilla
  2.5-pixel width using `round(pixels × 1.4 / 2.5 × 4) / 4`. The factor 1.4
  accounts for the legacy renderer's width scaling. Three pixels become 1.75×.
- **Split overrides.** Either a logic or a visual override enables the combined
  override. For logic alone, copy General's visuals. For visuals alone, copy
  General's show condition. These copies capture General's values at import time.
- **Key bindings.** The last named input becomes the trigger. A preceding key
  becomes the modifier. For a single trigger with a modifier bit, the importer
  maps Shift, Control, Alt or Super to the corresponding left-hand key.

When a setting has the wrong type, the client uses that setting's default.
It clamps show conditions to 0–4, line modes to 0–2, blend modes to 0–7,
2D shapes to 0–2, dash lengths to 1–20 and thicknesses to 0.4–3×.
Held item IDs accept an optional namespace that defaults to `minecraft`.
The delay after switching items ranges from 0 to 10 seconds.

The client binds each category to the same
[HitboxConfig](../../src/main/kotlin/org/polyfrost/polyhitbox/config/HitboxConfig.kt)
instance held in the map. This lets the screen and renderer share saved edits.

**The first save replaces the legacy file.** Saving the screen always writes the
configuration. A toggle press also saves it when retention is enabled. In either
case, `ModConfig` rereads the file and merges its settings into the existing JSON.
This keeps unknown fields and categories from other versions. It writes the result
to a unique temporary file in the same directory, then moves it over
`polyhitbox.json`. Before that first save, restarting repeats the import and
leaves an existing backup untouched.

## 4. Screen, input and rendering behavior

### Editing and inheritance

The [Mod Menu factory](../../src/main/kotlin/org/polyfrost/polyhitbox/integration/PolyHitboxModMenuIntegration.kt)
passes the caller's screen to Cloth Config as the parent. It builds 17 tabs from
[HitboxCategory](../../src/main/kotlin/org/polyfrost/polyhitbox/config/HitboxCategory.kt).
General includes global controls and the fallback style. Cloth evaluates display
requirements against the edited entries, so selecting Dashed reveals Dash Length
immediately. Entry save callbacks update the shared objects, then the screen's
save callback writes them to disk.

The category matcher caches the highest-priority match by entity class and
resolves overrides on each lookup. A local override wins. Ender pearls, snowballs,
eggs and wind charges next inherit an active Projectile override. All other
unoverridden categories use General. For example, an arrow inherits General even
when Projectile overrides it. The Arrow tab's **Show Grounded Arrows** setting
applies independently because the renderer checks it before resolving overrides.

### Toggle state

The [keyboard](../../src/main/java/org/polyfrost/polyhitbox/mixin/VanillaHitboxKeyMixin.java)
and [mouse](../../src/main/java/org/polyfrost/polyhitbox/mixin/MouseButtonMixin.java)
mixins forward press events only. The client requires an enabled mod, a matching
bound trigger, no open screen and any configured modifier held down. Each accepted
press inverts both `hideAll` and `toggled`.

| Show condition | Visibility rule | After restart |
| --- | --- | --- |
| 0 · Always | `!hideAll` | Visible because `hideAll` is transient |
| 1 · Toggled | `toggled` | Restore the saved value if retention is enabled, otherwise start hidden |
| 2 · Hovered | Entity under the crosshair | Re-evaluate each frame |
| 3 · Never | Hidden | Hidden |
| 4 · Held | A listed item is held or the delay is still active | Check the held items again |

For example, enable PolyHitbox with retention on and both flags initially false.
Pressing F3+B hides Always and shows Toggled. On restart, only `toggled` stays
true, so both modes now show hitboxes.

While enabled, PolyHitbox suppresses the vanilla hitbox shortcut and
[vanilla drawing](../../src/main/java/org/polyfrost/polyhitbox/mixin/VanillaHitboxMixin.java)
to preserve Minecraft's own toggle state. The
[renderer](../../src/main/kotlin/org/polyfrost/polyhitbox/render/HitboxRenderer.kt)
also respects reduced debug information and the Hide with HUD option. For each
visible element, enabled after-hit colors take precedence over hover colors,
then the base color. Registered color providers can adjust that selection.

## 5. Known limitations and recovery

- The importer identifies formats by the presence of `categories`. A future change
  to that field needs an explicit compatibility plan.
- Legacy bindings with more than two inputs, counting modifier bits, fall back
  to F3+B. If Minecraft rejects either saved key name at startup, the client
  resets both keys in memory. Clearing the modifier permits a single trigger.
- A read or backup failure logs an error and loads defaults. Saves stop if the
  file still cannot be read, imported or backed up. The importer never refreshes
  an existing backup or restores it automatically.
- A failed save leaves edits active in memory. Once Minecraft's GUI is ready,
  a notification directs the player to the log. The temporary file reduces
  the risk of partial writes, but the move does not request atomic replacement.
