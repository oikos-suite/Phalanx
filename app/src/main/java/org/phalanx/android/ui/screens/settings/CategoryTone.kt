package org.phalanx.android.ui.screens.settings

import org.phalanx.android.ui.theme.Hue

/** Each category's own hue, which its icon sits on in the settings list. */
internal fun hueOf(category: SettingsCategory): Hue = when (category) {
    SettingsCategory.Notifications -> Hue.Coral
    SettingsCategory.Appearance -> Hue.Magenta
    SettingsCategory.Conversations -> Hue.Blue
    SettingsCategory.Storage -> Hue.Sky
    SettingsCategory.Ai -> Hue.Violet
    SettingsCategory.Privacy -> Hue.Teal
    SettingsCategory.Security -> Hue.Green
}

/** The connected accounts have no settings category of their own, but sit in the same list. */
internal val AccountsHue = Hue.Amber
