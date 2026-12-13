package org.phalanx.android.ui.screens.settings

import androidx.compose.ui.graphics.Color

/** Each category's own colour: its tile in settings, and the glow at the top of its screen. */
internal fun toneOf(category: SettingsCategory): Color = when (category) {
    SettingsCategory.Security -> ToneSecurity
    SettingsCategory.Notifications -> ToneNotifications
    SettingsCategory.Appearance -> ToneAppearance
    SettingsCategory.Conversations -> ToneConversations
    SettingsCategory.Media -> ToneMedia
    SettingsCategory.Storage -> ToneStorage
    SettingsCategory.Privacy -> TonePrivacy
    SettingsCategory.Ai -> ToneAi
    SettingsCategory.About -> ToneAbout
}

private val ToneSecurity = Color(0xFFE6C77A)
private val ToneNotifications = Color(0xFFF2A679)
private val ToneAppearance = Color(0xFFB39DDB)
private val ToneConversations = Color(0xFF8EC5E8)
private val ToneMedia = Color(0xFF9FD3C7)
private val ToneStorage = Color(0xFFA9BEF0)
private val TonePrivacy = Color(0xFFC5D98F)
private val ToneAi = Color(0xFFE8A0B4)
private val ToneAbout = Color(0xFFCFC5B4)
