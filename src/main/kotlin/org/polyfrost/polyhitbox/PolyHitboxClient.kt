package org.polyfrost.polyhitbox

import com.mojang.blaze3d.platform.InputConstants
import net.fabricmc.api.ClientModInitializer
import net.minecraft.client.Minecraft
import org.polyfrost.polyhitbox.config.ModConfig

object PolyHitboxClient : ClientModInitializer {

    override fun onInitializeClient() {
        ModConfig.load()
        val config = ModConfig.current
        // A saved key name can be unavailable after switching between GLFW and SDL.
        try {
            InputConstants.getKey(config.toggleKey)
            InputConstants.getKey(config.toggleModifier)
        } catch (_: IllegalArgumentException) {
            val defaults = ModConfig()
            config.toggleKey = defaults.toggleKey
            config.toggleModifier = defaults.toggleModifier
        }
    }

    @JvmStatic
    fun onPress(key: InputConstants.Key) {
        val config = ModConfig.current
        if (!config.enabled || key == InputConstants.UNKNOWN || key.name != config.toggleKey) return
        val mc = Minecraft.getInstance()
        //? if >=26.2 {
        if (mc.gui.screen() != null) return
        //?} else
        //if (mc.screen != null) return
        val modifier = InputConstants.getKey(config.toggleModifier)
        if (modifier != InputConstants.UNKNOWN) {
            //? if >=26.3 {
            if (!InputConstants.isKeyDown(modifier.value)) return
            //?} elif >=1.21.11 {
            /*if (!InputConstants.isKeyDown(mc.window, modifier.value)) return
            *///?} else
            //if (!InputConstants.isKeyDown(mc.window.window, modifier.value)) return
        }
        config.toggle()
    }
}
