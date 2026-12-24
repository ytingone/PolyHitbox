package org.polyfrost.polyhitbox.test

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import org.polyfrost.polyhitbox.config.HitboxConfig
import org.polyfrost.polyhitbox.config.ModConfig
import org.polyfrost.polyhitbox.render.HeldItems
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.Path

class ModConfigTest {
    @TempDir
    lateinit var dir: Path

    private val file get() = dir.resolve("polyhitbox.json")
    private val backup get() = dir.resolve("polyhitbox.json.bak")

    @Test
    fun `saving cannot overwrite a broken settings file`() {
        val config = ModConfig.read(file)
        for (invalid in listOf("{", "", "null", "[]", """{"categories":false}""", """{"categories":{"ARROW":null}}""")) {
            Files.writeString(file, invalid)
            assertThrows<JsonParseException> { config.write(file) }
            assertEquals(invalid, Files.readString(file))
            assertFalse(Files.exists(backup))
        }
    }

    @Test
    fun `saving keeps unknown settings and categories from other versions`() {
        Files.writeString(file, """{"categories":{"PLAYER":{"override":true,"extra":42},"FUTURE":{"color":5,"mode":null}}}""")
        val config = ModConfig.read(file)
        config.categories.getValue("PLAYER").showOutline = false
        val root = JsonParser.parseString(Files.readString(file)).asJsonObject
        root.addProperty("extra", "added after loading")
        root.addProperty("hideAll", true)
        Files.writeString(file, root.toString())
        config.write(file)

        val saved = JsonParser.parseString(Files.readString(file)).asJsonObject
        assertEquals(root["extra"], saved["extra"])
        assertEquals(root["hideAll"], saved["hideAll"])
        assertFalse(ModConfig.read(file).hideAll)
        val categories = saved.getAsJsonObject("categories")
        assertEquals(root.getAsJsonObject("categories")["FUTURE"], categories["FUTURE"])
        val player = categories.getAsJsonObject("PLAYER")
        assertEquals(42, player["extra"].asInt)
        assertTrue(player["override"].asBoolean)
        assertFalse(player["showOutline"].asBoolean)
        assertFalse(Files.exists(backup))
    }

    @Test
    fun `saving leaves other temporary files untouched`() {
        val existing = dir.resolve("polyhitbox.json.tmp")
        Files.writeString(existing, "previous attempt")
        ModConfig().write(file)
        assertEquals("previous attempt", Files.readString(existing))
        assertEquals(setOf(file, existing), Files.list(dir).use { it.toList().toSet() })
    }

    @Test
    fun `invalid fields use their own defaults without resetting valid settings`() {
        Files.writeString(file, """
            {
                "enabled": true, "hideInF1": "bad", "toggleKey": null,
                "categories": {
                    "ARROW": {"showGrounded": false, "showOutline": 1, "lineMode": "bad", "dashFactor": 30},
                    "PLAYER": {"override": true, "outlineThickness": 0.1}
                }
            }
        """.trimIndent())
        val config = ModConfig.read(file)
        assertTrue(config.enabled)
        assertTrue(config.hideInF1)
        assertEquals("key.keyboard.b", config.toggleKey)
        val arrow = config.categories.getValue("ARROW")
        assertFalse(arrow.showGrounded)
        assertTrue(arrow.showOutline)
        assertEquals(HitboxConfig.NORMAL, arrow.lineMode)
        assertEquals(20, arrow.dashFactor)
        val player = config.categories.getValue("PLAYER")
        assertTrue(player.override)
        assertEquals(1f, player.outlineThickness * HitboxConfig.VANILLA_WIDTH)
    }

    @Test
    fun `held items and screen space settings survive migration and saving`() {
        Files.writeString(file, """
            {
                "holdingItems": ["bow", "example:spear"], "includeOffhand": false, "keepShowingFor": 2.5,
                "DEFAULT": {
                    "DEFAULT_showCondition": 4, "DEFAULT_lineMode": 2, "DEFAULT_blendMode": 7,
                    "DEFAULT_flat": true, "DEFAULT_flatShape": 2, "DEFAULT_flatKeepOnScreen": true,
                    "DEFAULT_outlineThickness": 0.4
                }
            }
        """.trimIndent())
        ModConfig.read(file).write(file)
        val saved = ModConfig.read(file)
        assertEquals(listOf("bow", "example:spear"), saved.holdingItems)
        assertFalse(saved.includeOffhand)
        assertEquals(2.5f, saved.keepShowingFor)
        val cfg = saved.categories.getValue("DEFAULT")
        assertEquals(HitboxConfig.HOLDING, cfg.showCondition)
        assertEquals(HitboxConfig.CORNERS, cfg.lineMode)
        assertEquals(HitboxConfig.BLEND_LIGHTEN, cfg.blendMode)
        assertTrue(cfg.flat)
        assertEquals(HitboxConfig.FLAT_FITTED, cfg.flatShape)
        assertTrue(cfg.flatKeepOnScreen)
        assertEquals(0.4f, cfg.outlineThickness)
    }

    @Test
    fun `held item IDs accept short names and custom namespaces`() {
        assertEquals("minecraft:bow", HeldItems.normalize(" Bow "))
        assertEquals("example:spear", HeldItems.normalize("example:spear"))
        assertEquals("", HeldItems.normalize("  "))
    }

    @Test
    fun `invalid item entries and out of range rendering choices are safe`() {
        Files.writeString(file, """
            {
                "holdingItems": [null, 3, {}, "bow"], "keepShowingFor": 15,
                "categories": {"PLAYER": {"blendMode": 99, "flatShape": -1}}
            }
        """.trimIndent())
        val config = ModConfig.read(file)
        assertEquals(listOf("bow"), config.holdingItems)
        assertEquals(10f, config.keepShowingFor)
        val player = config.categories.getValue("PLAYER")
        assertEquals(HitboxConfig.BLEND_LIGHTEN, player.blendMode)
        assertEquals(HitboxConfig.FLAT_EXACT, player.flatShape)
    }

    @Test
    fun `a legacy file is backed up only once even when saving before a read`() {
        val legacy = """{"enabled":true,"other":42}"""
        Files.writeString(file, legacy)
        ModConfig().write(file)
        assertEquals(legacy, Files.readString(backup))
        assertEquals(42, JsonParser.parseString(Files.readString(file)).asJsonObject["other"].asInt)
        Files.writeString(file, """{"enabled":false}""")
        ModConfig.read(file).write(file)
        assertEquals(legacy, Files.readString(backup))
    }

    @Test
    fun `a blocked backup prevents overwriting legacy settings`() {
        val legacy = """{"enabled":true}"""
        Files.writeString(file, legacy)
        Files.createDirectory(backup)
        assertThrows<FileAlreadyExistsException> { ModConfig().write(file) }
        assertEquals(legacy, Files.readString(file))
    }

    @Test
    fun `new settings keep the default toggle and independent category colors`() {
        val config = ModConfig.read(file)
        assertFalse(config.enabled)
        assertEquals("key.keyboard.f3", config.toggleModifier)
        assertEquals("key.keyboard.b", config.toggleKey)
        config.categories["DEFAULT"] = HitboxConfig()
        config.categories["PLAYER"] = HitboxConfig().apply {
            override = true
            outlineThickness = 2.25f
            outlineColor = 0x80402010.toInt()
        }
        config.toggled = true
        config.hideAll = true
        config.write(file)

        val saved = ModConfig.read(file)
        assertTrue(saved.toggled)
        assertFalse(saved.hideAll)
        assertEquals(-1, saved.categories.getValue("DEFAULT").outlineColor)
        val player = saved.categories.getValue("PLAYER")
        assertTrue(player.override)
        assertEquals(2.25f, player.outlineThickness)
        assertEquals(0x80402010.toInt(), player.outlineColor)
    }

    @Test
    fun `toggle state resets on restart when retention is disabled`() {
        val config = ModConfig()
        config.retainToggle = false
        config.toggle()
        assertTrue(config.toggled)
        assertTrue(config.hideAll)
        config.write(file)
        val saved = ModConfig.read(file)
        assertFalse(saved.toggled)
        assertFalse(saved.hideAll)
    }

    @Test
    fun `imports and backs up nested settings with RGBA colors and a custom key`() {
        val original = """
            {
                "enabled": true,
                "toggleKeybind": {"keyCodes": ["key.keyboard.h"]},
                "DEFAULT": {"DEFAULT_showCondition": 1},
                "ARROW": {
                    "ARROW_override": true,
                    "ARROW_showGrounded": false,
                    "ARROW_sideColor": {"class": "org.polyfrost.compose.render.PolyColor", "value": [18, 52, 86, 128]},
                    "ARROW_outlineHoverColor": {"rgba": [255, 0, 0, 255], "chroma": true}
                }
            }
        """.trimIndent()
        Files.writeString(file, original)
        ModConfig.read(file).write(file)
        val saved = ModConfig.read(file)
        assertEquals(original, Files.readString(backup))
        assertTrue(saved.enabled)
        assertEquals("key.keyboard.h", saved.toggleKey)
        assertEquals("key.keyboard.unknown", saved.toggleModifier)
        assertEquals(1, saved.categories.getValue("DEFAULT").showCondition)
        val arrow = saved.categories.getValue("ARROW")
        assertTrue(arrow.override)
        assertFalse(arrow.showGrounded)
        assertEquals(0x80123456.toInt(), arrow.sideColor)
        assertEquals(0xFFFF0000.toInt(), arrow.outlineHoverColor)
    }

    @Test
    fun `imports flat categories and split overrides from earlier saves`() {
        Files.writeString(file, """
            {
                "DEFAULT_lineStyle": 2, "DEFAULT_outlineThickness": 3,
                "DEFAULT_showCondition": 2, "PLAYER_overwriteLogic": true,
                "PLAYER_showCondition": 3, "MOB_overwriteVisuals": true
            }
        """.trimIndent())
        val categories = ModConfig.read(file).categories
        val player = categories.getValue("PLAYER")
        assertTrue(player.override)
        assertEquals(3, player.showCondition)
        assertEquals(HitboxConfig.DASHED, player.lineMode)
        assertEquals(1.75f, player.outlineThickness)
        assertEquals(2, categories.getValue("MOB").showCondition)
    }
}
