package org.polyfrost.polyhitbox.config

class HitboxConfig {
    companion object {
        const val NORMAL = 0
        const val DASHED = 1

        // Vanilla line width in framebuffer pixels which is what one thickness unit draws
        const val VANILLA_WIDTH = 2.5f
    }

    // 0 Always 1 Toggled 2 Hovered 3 Never
    var showCondition = 0

    var showGrounded = true

    var override = false

    var lineMode = NORMAL
    var dashFactor = 10

    var drawOverEntity = false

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
