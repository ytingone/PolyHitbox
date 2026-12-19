package org.polyfrost.polyhitbox.config

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.math.roundToInt

class ModConfig {
    var enabled = false
    var hideInF1 = true
    var thinWithDistance = true
    var toggleModifier = "key.keyboard.f3"
    var toggleKey = "key.keyboard.b"
    var retainToggle = true
    var toggled = false
    @Transient var hideAll = false
    val categories = mutableMapOf<String, HitboxConfig>()

    fun toggle() {
        toggled = !toggled
        hideAll = !hideAll
        if (retainToggle) save()
    }

    fun save() {
        try {
            write(path)
        } catch (e: Exception) {
            logger.error("Could not save PolyHitbox settings", e)
        }
    }

    internal fun write(file: Path) {
        val temp = file.resolveSibling("${file.fileName}.tmp")
        Files.writeString(temp, gson.toJson(this))
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING)
    }

    companion object {
        private val logger = LoggerFactory.getLogger("PolyHitbox")
        private val gson = GsonBuilder().setPrettyPrinting().create()
        private val path get() = FabricLoader.getInstance().configDir.resolve("polyhitbox.json")

        @JvmStatic
        var current = ModConfig()
            private set

        fun load() {
            current = try {
                read(path)
            } catch (e: Exception) {
                logger.error("Could not load PolyHitbox settings, using defaults", e)
                ModConfig()
            }
            for (category in HitboxCategory.entries) {
                category.config = current.categories.getOrPut(category.name) { HitboxConfig() }
            }
            if (Files.notExists(path)) current.save()
        }

        internal fun read(file: Path): ModConfig {
            if (!Files.exists(file)) return ModConfig()
            val root = gson.fromJson(Files.readString(file), JsonObject::class.java)
            val config = gson.fromJson(root, ModConfig::class.java)
            if (!root.has("categories")) {
                config.importLegacy(root)
                val backup = file.resolveSibling("${file.fileName}.bak")
                if (!Files.exists(backup)) Files.copy(file, backup)
            }
            if (!config.retainToggle) config.toggled = false
            for (cfg in config.categories.values) {
                cfg.showCondition = cfg.showCondition.coerceIn(0, 3)
                cfg.lineMode = cfg.lineMode.coerceIn(HitboxConfig.NORMAL, HitboxConfig.DASHED)
                cfg.dashFactor = cfg.dashFactor.coerceIn(1, 20)
                cfg.outlineThickness = cfg.outlineThickness.coerceIn(0.5f, 3f)
                cfg.eyeHeightThickness = cfg.eyeHeightThickness.coerceIn(0.5f, 3f)
                cfg.viewRayThickness = cfg.viewRayThickness.coerceIn(0.5f, 3f)
            }
            return config
        }
    }

    // OneConfig stored prefixed fields inside each category, or at the root before 1.4.
    private fun importLegacy(root: JsonObject) {
        root.getAsJsonObject("toggleKeybind")?.let { bind ->
            val keys = listOf("keyCodes", "mouseBtns").flatMap { name ->
                bind.getAsJsonArray(name)?.map { it.asString }.orEmpty()
            }
            val mods = bind["mods"]?.asInt ?: 0
            if (keys.all { it.startsWith("key.") } && keys.size + mods.countOneBits() <= 2) {
                toggleKey = keys.lastOrNull() ?: "key.keyboard.unknown"
                toggleModifier = if (keys.size == 2) keys.first() else when (mods) {
                    1 -> "key.keyboard.left.shift"
                    2 -> "key.keyboard.left.control"
                    4 -> "key.keyboard.left.alt"
                    8 -> "key.keyboard.left.win"
                    else -> "key.keyboard.unknown"
                }
            } else {
                logger.warn("Unsupported legacy toggle binding, using F3+B")
            }
        }
        for (category in HitboxCategory.entries) {
            val prefix = "${category.name}_"
            val fields = JsonObject()
            for ((key, value) in (root.getAsJsonObject(category.name) ?: root).entrySet()) {
                if (!key.startsWith(prefix)) continue
                val name = key.removePrefix(prefix)
                if (name.endsWith("Color") && value.isJsonObject) {
                    val color = value.asJsonObject
                    val rgba = (color["value"] ?: color["rgba"]).asJsonArray
                    val (r, g, b, a) = rgba.map { it.asInt }
                    fields.addProperty(name, (a shl 24) or (r shl 16) or (g shl 8) or b)
                } else {
                    fields.add(name, value)
                }
            }

            val cfg = gson.fromJson(fields, HitboxConfig::class.java)
            categories[category.name] = cfg
            fields["lineStyle"]?.let {
                cfg.lineMode = if (it.asInt == 2) HitboxConfig.DASHED else HitboxConfig.NORMAL
                fun thickness(name: String): Float {
                    val pixels = fields[name]?.asFloat ?: return 1f
                    return (pixels * 1.4f / HitboxConfig.VANILLA_WIDTH * 4).roundToInt() / 4f
                }
                cfg.outlineThickness = thickness("outlineThickness")
                cfg.eyeHeightThickness = thickness("eyeHeightThickness")
                cfg.viewRayThickness = thickness("viewRayThickness")
            }
            if (category == HitboxCategory.DEFAULT) continue
            val legacy = fields["overwriteDefault"]?.asBoolean
            val logic = fields["overwriteLogic"]?.asBoolean ?: legacy
            val visuals = fields["overwriteVisuals"]?.asBoolean ?: legacy
            if (logic == null && visuals == null) continue
            val general = categories.getValue(HitboxCategory.DEFAULT.name)
            cfg.override = logic == true || visuals == true
            if (logic == true && visuals != true) cfg.copyVisualsFrom(general)
            if (visuals == true && logic != true) cfg.showCondition = general.showCondition
        }
    }
}
