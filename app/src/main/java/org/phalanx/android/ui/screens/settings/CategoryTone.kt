package org.phalanx.android.ui.screens.settings

import androidx.compose.ui.graphics.Color

/** Each category's own colour, which its icon sits on in the settings list. */
internal fun toneOf(category: SettingsCategory): Color = when (category) {
    SettingsCategory.Security -> ToneSecurity
    SettingsCategory.Notifications -> ToneNotifications
    SettingsCategory.Appearance -> ToneAppearance
    SettingsCategory.Conversations -> ToneConversations
    SettingsCategory.Storage -> ToneStorage
    SettingsCategory.Privacy -> TonePrivacy
    SettingsCategory.Ai -> ToneAi
}

/** Rows and storage parts with no settings page of their own take these from the same pastels. */
internal val ToneAccounts = Color(0xFF9FD3C7)
internal val ToneApp = Color(0xFFCFC5B4)

private val ToneSecurity = Color(0xFFE6C77A)
private val ToneNotifications = Color(0xFFF2A679)
private val ToneAppearance = Color(0xFFB39DDB)
private val ToneConversations = Color(0xFF8EC5E8)
private val ToneStorage = Color(0xFFA9BEF0)
private val TonePrivacy = Color(0xFFC5D98F)
private val ToneAi = Color(0xFFE8A0B4)
