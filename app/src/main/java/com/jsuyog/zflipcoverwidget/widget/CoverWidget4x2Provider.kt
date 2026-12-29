package com.jsuyog.zflipcoverwidget.widget

/**
 * Dedicated 4×2 wide banner widget provider. Renders at 900×450 so the clock,
 * date, battery, background, and shortcuts fit cleanly with zero cropping.
 */
class CoverWidget4x2Provider : CoverWidgetProvider() {
    override val isWide4x2: Boolean = true
}
