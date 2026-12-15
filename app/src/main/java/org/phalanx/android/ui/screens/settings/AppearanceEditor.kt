package org.phalanx.android.ui.screens.settings

import org.phalanx.android.data.model.TextSize
import org.phalanx.android.data.model.ThemeMode

/** What the appearance page changes: the settings view model saves it, a capture ignores it. */
interface AppearanceEditor {
    fun setThemeMode(mode: ThemeMode)

    fun setMessageTextSize(size: TextSize)

    fun setDynamicColor(enabled: Boolean)

    fun setFrostedGlass(enabled: Boolean)

    fun setAmoledBlack(enabled: Boolean)

    fun setReduceMotion(enabled: Boolean)

    fun setHaptics(enabled: Boolean)

    fun setSounds(enabled: Boolean)
}
