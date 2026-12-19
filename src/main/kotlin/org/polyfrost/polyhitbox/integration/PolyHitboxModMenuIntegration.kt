package org.polyfrost.polyhitbox.integration

import com.mojang.blaze3d.platform.InputConstants
import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigCategory
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder
import me.shedaniel.clothconfig2.api.Requirement
import net.minecraft.network.chat.Component.literal
import org.polyfrost.polyhitbox.config.HitboxCategory
import org.polyfrost.polyhitbox.config.HitboxConfig
import org.polyfrost.polyhitbox.config.ModConfig
import kotlin.math.roundToInt
import kotlin.reflect.KMutableProperty0
import kotlin.reflect.KMutableProperty1

class PolyHitboxModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> = ConfigScreenFactory { parent ->
        val builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(literal("PolyHitbox"))
            .setSavingRunnable(ModConfig.current::save)
        val entries = builder.entryBuilder()
        for (category in HitboxCategory.entries) {
            val tab = builder.getOrCreateCategory(literal(category.displayName))
            if (category == HitboxCategory.DEFAULT) addGeneral(tab, entries)
            addHitbox(tab, entries, category)
        }
        builder.build()
    }

    private fun addGeneral(tab: ConfigCategory, entries: ConfigEntryBuilder) {
        val config = ModConfig.current
        val defaults = ModConfig()
        fun toggle(label: String, setting: KMutableProperty0<Boolean>, default: Boolean, description: String) {
            tab.addEntry(entries.startBooleanToggle(literal(label), setting.get())
                .setDefaultValue(default).setSaveConsumer(setting::set)
                .setTooltip(literal(description)).build())
        }
        toggle("Enabled", config::enabled, defaults.enabled, "Replace vanilla hitboxes with PolyHitbox.")
        toggle("Hide with HUD (F1)", config::hideInF1, defaults.hideInF1, "Hide hitboxes while the HUD is hidden.")
        toggle("Thinner Lines Far Away", config::thinWithDistance, defaults.thinWithDistance, "Reduce line width with distance.")
        toggle("Retain Toggle State", config::retainToggle, defaults.retainToggle, "Remember the Toggled state across restarts.")

        fun key(label: String, setting: KMutableProperty0<String>, default: String, mouse: Boolean, description: String) {
            tab.addEntry(entries.startKeyCodeField(literal(label), InputConstants.getKey(setting.get()))
                .setAllowMouse(mouse).setDefaultValue(InputConstants.getKey(default))
                .setKeySaveConsumer { setting.set(it.name) }
                .setTooltip(literal(description)).build())
        }
        key("Toggle Modifier", config::toggleModifier, defaults.toggleModifier, false,
            "Hold this key while pressing the toggle key. Press Escape to use a single key.")
        key("Toggle Key", config::toggleKey, defaults.toggleKey, true,
            "Switch Toggled hitboxes on or off and hide or show Always hitboxes.")
    }

    private fun addHitbox(tab: ConfigCategory, entries: ConfigEntryBuilder, category: HitboxCategory) {
        val cfg = category.config
        val defaults = HitboxConfig()
        val active = if (category == HitboxCategory.DEFAULT) null else {
            val parent = if (HitboxCategory.inheritsProjectile(cfg)) "Projectile" else "General"
            val override = entries.startBooleanToggle(literal("Override $parent"), cfg.override)
                .setDefaultValue(false).setSaveConsumer { cfg.override = it }
                .setTooltip(literal("Use these settings for ${category.displayName} instead of inheriting from $parent.")).build()
            tab.addEntry(override)
            Requirement.isTrue(override)
        }
        if (category == HitboxCategory.ARROW) {
            tab.addEntry(entries.startBooleanToggle(literal("Show Grounded Arrows"), cfg.showGrounded)
                .setDefaultValue(defaults.showGrounded).setSaveConsumer { cfg.showGrounded = it }
                .setTooltip(literal("Draw hitboxes for arrows stuck in blocks.")).build())
        }

        fun choice(label: String, setting: KMutableProperty0<Int>, options: Array<String>) =
            entries.startSelector(literal(label), Array(options.size) { it }, setting.get())
                .setNameProvider { literal(options[it]) }.setDefaultValue(0)
                .setSaveConsumer(setting::set).setRequirement(active).build().also { tab.addEntry(it) }

        choice("Show Condition", cfg::showCondition, arrayOf("Always", "Toggled", "Hovered", "Never"))
        val style = choice("Line Style", cfg::lineMode, arrayOf("Normal", "Dashed"))
        tab.addEntry(entries.startIntSlider(literal("Dash Length"), cfg.dashFactor, 1, 20)
            .setDefaultValue(defaults.dashFactor).setSaveConsumer { cfg.dashFactor = it }
            .setRequirement(active).setDisplayRequirement(Requirement.isValue(style, HitboxConfig.DASHED)).build())

        fun toggle(label: String, setting: KMutableProperty1<HitboxConfig, Boolean>, description: String) =
            entries.startBooleanToggle(literal(label), setting.get(cfg))
                .setDefaultValue(setting.get(defaults)).setSaveConsumer { setting.set(cfg, it) }
                .setTooltip(literal(description)).setRequirement(active).build().also { tab.addEntry(it) }

        toggle("Draw Over Entity", HitboxConfig::drawOverEntity, "Blocks and other entities still cover the hitbox.")
        val hover = toggle("Different Color on Hover", HitboxConfig::hoverColor, "Highlight the target under your crosshair.")
        val iframe = toggle("Different Color After a Hit", HitboxConfig::iframeColor,
            "Highlight invulnerable entities after a hit. Takes priority over the hover color.")

        fun element(
            label: String, description: String, show: KMutableProperty1<HitboxConfig, Boolean>,
            normal: KMutableProperty1<HitboxConfig, Int>, hovered: KMutableProperty1<HitboxConfig, Int>,
            hit: KMutableProperty1<HitboxConfig, Int>, thickness: KMutableProperty1<HitboxConfig, Float>? = null,
        ) {
            val visible = Requirement.isTrue(toggle(label, show, description))
            fun color(name: String, setting: KMutableProperty1<HitboxConfig, Int>, display: Requirement) {
                tab.addEntry(entries.startAlphaColorField(literal(name), setting.get(cfg))
                    .setDefaultValue(setting.get(defaults)).setSaveConsumer { setting.set(cfg, it) }
                    .setRequirement(active).setDisplayRequirement(display).build())
            }
            color("$label Color", normal, visible)
            color("Hovered $label Color", hovered, Requirement.all(visible, Requirement.isTrue(hover)))
            color("After-Hit $label Color", hit, Requirement.all(visible, Requirement.isTrue(iframe)))
            if (thickness != null) {
                tab.addEntry(entries.startIntSlider(literal("$label Thickness"), (thickness.get(cfg) * 4).roundToInt(), 2, 12)
                    .setDefaultValue((thickness.get(defaults) * 4).roundToInt()).setTextGetter { literal("${it / 4f}×") }
                    .setTooltip(literal("Line width as a multiple of vanilla's 2.5 pixels."))
                    .setSaveConsumer { thickness.set(cfg, it / 4f) }
                    .setRequirement(active).setDisplayRequirement(visible).build())
            }
        }

        element("Outline", "The box around the hitbox.", HitboxConfig::showOutline,
            HitboxConfig::outlineColor, HitboxConfig::outlineHoverColor, HitboxConfig::outlineIframeColor, HitboxConfig::outlineThickness)
        element("Eye Height", "A line at the height the entity sees from.", HitboxConfig::showEyeHeight,
            HitboxConfig::eyeHeightColor, HitboxConfig::eyeHeightHoverColor, HitboxConfig::eyeHeightIframeColor, HitboxConfig::eyeHeightThickness)
        element("View Ray", "A line in the direction the entity is looking.", HitboxConfig::showViewRay,
            HitboxConfig::viewRayColor, HitboxConfig::viewRayHoverColor, HitboxConfig::viewRayIframeColor, HitboxConfig::viewRayThickness)
        element("Side", "Fill the faces of the hitbox.", HitboxConfig::showSide,
            HitboxConfig::sideColor, HitboxConfig::sideHoverColor, HitboxConfig::sideIframeColor)
    }
}
