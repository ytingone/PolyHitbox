package org.polyfrost.polyhitbox.config

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonSyntaxException
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.toasts.SystemToast
import net.minecraft.network.chat.Component.translatable
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.math.roundToInt

class ModConfig {
    var enabled = false
    var hideInF1 = true
    var thinWithDistance = true
    var holdingItems: List<String> = emptyList()
    var includeOffhand = true
    var keepShowingFor = 0f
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
        if (trySave()) return
        val client = Minecraft.getInstance()
        //? if >=26.2 {
        val toasts = client.gui.toastManager()
        //?} elif >=1.21.11 {
        /*val toasts = client.toastManager
        *///?} else {
        /*val toasts = client.toasts
        *///?}
        SystemToast.addOrUpdate(
            toasts, saveFailedToast,
            translatable("polyhitbox.saveFailed.title"),
            translatable("polyhitbox.saveFailed.message"),
        )
    }

    private fun trySave(): Boolean = try {
        write(path)
        true
    } catch (e: Exception) {
        logger.error("Could not save PolyHitbox settings", e)
        false
    }

    internal fun write(file: Path) {
        // Re-read before saving so a broken file is never replaced with startup defaults.
        val root = settings(file)
        root.merge(gson.toJsonTree(this).asJsonObject)
        val temp = Files.createTempFile(file.toAbsolutePath().parent, "polyhitbox-", ".tmp")
        try {
            Files.writeString(temp, gson.toJson(root) + "\n")
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temp)
        }
    }

    private fun JsonObject.merge(settings: JsonObject) {
        for ((key, value) in settings.entrySet()) {
            val existing = get(key)
            if (value.isJsonObject && existing?.isJsonObject == true) {
                existing.asJsonObject.merge(value.asJsonObject)
            } else {
                add(key, value)
            }
        }
    }

    companion object {
        private val logger = LoggerFactory.getLogger("PolyHitbox")
        private val saveFailedToast = SystemToast.SystemToastId(10_000L)
        private val gson = GsonBuilder().setPrettyPrinting().serializeNulls().create()
        private val globalDefaults = gson.toJsonTree(ModConfig()).asJsonObject
        private val categoryDefaults = gson.toJsonTree(HitboxConfig()).asJsonObject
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
            // Minecraft's GUI may not be ready to show a toast during initialization.
            if (Files.notExists(path)) current.trySave()
        }

        private fun settings(file: Path): JsonObject {
            if (Files.notExists(file)) return JsonObject()
            val root = gson.fromJson(Files.readString(file), JsonObject::class.java)
                ?: throw JsonSyntaxException("Expected a PolyHitbox settings object")
            if (root.has("categories")) {
                val categories = root["categories"]
                if (!categories.isJsonObject) throw JsonSyntaxException("Expected a categories object")
                for (category in HitboxCategory.entries) {
                    if (categories.asJsonObject[category.name]?.isJsonObject == false) {
                        throw JsonSyntaxException("Expected a settings object for ${category.name}")
                    }
                }
            } else {
                val legacy = ModConfig()
                legacy.importLegacy(root)
                val backup = file.resolveSibling("${file.fileName}.bak")
                if (!Files.isRegularFile(backup)) Files.copy(file, backup)
                root.add("categories", gson.toJsonTree(legacy.categories))
                if (root.remove("toggleKeybind") != null) {
                    root.addProperty("toggleKey", legacy.toggleKey)
                    root.addProperty("toggleModifier", legacy.toggleModifier)
                }
                root.keySet().removeIf { key ->
                    HitboxCategory.entries.any { key == it.name || key.startsWith("${it.name}_") }
                }
            }
            return root
        }

        // Gson otherwise coerces strings to booleans and one bad number can reset the whole file.
        private fun JsonObject.validFields(defaults: JsonObject): JsonObject {
            val fields = JsonObject()
            for ((key, default) in defaults.entrySet()) {
                if (!default.isJsonPrimitive) continue
                val value = get(key)?.takeIf { it.isJsonPrimitive }?.asJsonPrimitive ?: continue
                val expected = default.asJsonPrimitive
                val valid = when {
                    expected.isBoolean -> value.isBoolean
                    expected.isString -> value.isString
                    expected.asNumber is Float -> value.isNumber && value.asFloat.isFinite()
                    else -> value.isNumber && value.asString.toIntOrNull() != null
                }
                if (valid) fields.add(key, value)
            }
            return fields
        }

        internal fun read(file: Path): ModConfig {
            val root = settings(file)
            val config = gson.fromJson(root.validFields(globalDefaults), ModConfig::class.java)
            if (!config.retainToggle) config.toggled = false
            config.holdingItems = root["holdingItems"]?.takeIf { it.isJsonArray }?.asJsonArray
                ?.filter { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.map { it.asString }.orEmpty()
            config.keepShowingFor = config.keepShowingFor.coerceIn(0f, 10f)
            val categories = root.getAsJsonObject("categories") ?: return config
            for (category in HitboxCategory.entries) {
                val fields = categories.getAsJsonObject(category.name) ?: continue
                val cfg = gson.fromJson(fields.validFields(categoryDefaults), HitboxConfig::class.java)
                config.categories[category.name] = cfg
                cfg.showCondition = cfg.showCondition.coerceIn(0, HitboxConfig.HOLDING)
                cfg.lineMode = cfg.lineMode.coerceIn(HitboxConfig.NORMAL, HitboxConfig.CORNERS)
                cfg.blendMode = cfg.blendMode.coerceIn(HitboxConfig.BLEND_NORMAL, HitboxConfig.BLEND_LIGHTEN)
                cfg.flatShape = cfg.flatShape.coerceIn(HitboxConfig.FLAT_EXACT, HitboxConfig.FLAT_FITTED)
                cfg.dashFactor = cfg.dashFactor.coerceIn(1, 20)
                cfg.outlineThickness = cfg.outlineThickness.coerceIn(1f / HitboxConfig.VANILLA_WIDTH, 3f)
                cfg.eyeHeightThickness = cfg.eyeHeightThickness.coerceIn(1f / HitboxConfig.VANILLA_WIDTH, 3f)
                cfg.viewRayThickness = cfg.viewRayThickness.coerceIn(1f / HitboxConfig.VANILLA_WIDTH, 3f)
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

            val cfg = gson.fromJson(fields.validFields(categoryDefaults), HitboxConfig::class.java)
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
