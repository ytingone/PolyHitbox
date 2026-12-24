package org.polyfrost.polyhitbox.config

class HitboxConfig {
    companion object {
        const val NORMAL = 0
        const val DASHED = 1
        const val CORNERS = 2

        const val BLEND_NORMAL = 0
        const val BLEND_ADDITIVE = 1
        const val BLEND_MULTIPLY = 2
        const val BLEND_SCREEN = 3
        const val BLEND_INVERT = 4
        const val BLEND_SUBTRACT = 5
        const val BLEND_DARKEN = 6
        const val BLEND_LIGHTEN = 7

        const val FLAT_EXACT = 0
        const val FLAT_SURROUNDING = 1
        const val FLAT_FITTED = 2

        const val HOLDING = 4

        // Vanilla line width in framebuffer pixels which is what one thickness unit draws
        const val VANILLA_WIDTH = 2.5f
    }

    // 0 Always 1 Toggled 2 Hovered 3 Never 4 Holding
    var showCondition = 0

    var showGrounded = true

    var override = false

    var lineMode = NORMAL
    var dashFactor = 10

    val innerLineMode get() = if (lineMode == CORNERS) NORMAL else lineMode

    var drawOverEntity = false

    var blendMode = BLEND_NORMAL

    var flat = false
    var flatShape = FLAT_EXACT
    var flatKeepOnScreen = false

    var hoverColor = false

    var iframeColor = false

    var showSide = false
    var sideColor = 0x3FFFFFFF
    var sideHoverColor = 0x3FFF5555
    var sideIframeColor = 0x3F55FF55

    var showOutline = true
    var outlineColor = 0xFFFFFFFF.toInt()
    var outlineHoverColor = 0xFFFF5555.toInt()
    var outlineIframeColor = 0xFF55FF55.toInt()
    var outlineThickness = 1f

    var showEyeHeight = true
    var eyeHeightColor = 0xFFFF0000.toInt()
    var eyeHeightHoverColor = 0xFFFF0000.toInt()
    var eyeHeightIframeColor = 0xFF55FF55.toInt()
    var eyeHeightThickness = 1f

    var showViewRay = true
    var viewRayColor = 0xFF0000FF.toInt()
    var viewRayHoverColor = 0xFF0000FF.toInt()
    var viewRayIframeColor = 0xFF55FF55.toInt()
    var viewRayThickness = 1f

    fun copyVisualsFrom(other: HitboxConfig) {
        lineMode = other.lineMode
        dashFactor = other.dashFactor
        drawOverEntity = other.drawOverEntity
        blendMode = other.blendMode
        flat = other.flat
        flatShape = other.flatShape
        flatKeepOnScreen = other.flatKeepOnScreen
        hoverColor = other.hoverColor
        iframeColor = other.iframeColor
        showSide = other.showSide
        sideColor = other.sideColor
        sideHoverColor = other.sideHoverColor
        sideIframeColor = other.sideIframeColor
        showOutline = other.showOutline
        outlineColor = other.outlineColor
        outlineHoverColor = other.outlineHoverColor
        outlineIframeColor = other.outlineIframeColor
        outlineThickness = other.outlineThickness
        showEyeHeight = other.showEyeHeight
        eyeHeightColor = other.eyeHeightColor
        eyeHeightHoverColor = other.eyeHeightHoverColor
        eyeHeightIframeColor = other.eyeHeightIframeColor
        eyeHeightThickness = other.eyeHeightThickness
        showViewRay = other.showViewRay
        viewRayColor = other.viewRayColor
        viewRayHoverColor = other.viewRayHoverColor
        viewRayIframeColor = other.viewRayIframeColor
        viewRayThickness = other.viewRayThickness
    }
}
