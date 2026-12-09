package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import org.phalanx.android.R
import org.phalanx.android.data.model.StoragePart
import org.phalanx.android.ui.theme.Symbols

@StringRes
internal fun StoragePart.label(): Int = when (this) {
    StoragePart.Messages -> R.string.storage_part_messages
    StoragePart.Media -> R.string.storage_part_media
    StoragePart.Keys -> R.string.storage_part_keys
    StoragePart.Search -> R.string.storage_part_search
    StoragePart.Ai -> R.string.storage_part_ai
    StoragePart.Temporary -> R.string.storage_part_temporary
    StoragePart.App -> R.string.storage_part_app
    StoragePart.Other -> R.string.storage_part_other
}

@StringRes
internal fun StoragePart.summary(): Int = when (this) {
    StoragePart.Messages -> R.string.storage_part_messages_summary
    StoragePart.Media -> R.string.storage_part_media_summary
    StoragePart.Keys -> R.string.storage_part_keys_summary
    StoragePart.Search -> R.string.storage_part_search_summary
    StoragePart.Ai -> R.string.storage_part_ai_summary
    StoragePart.Temporary -> R.string.storage_part_temporary_summary
    StoragePart.App -> R.string.storage_part_app_summary
    StoragePart.Other -> R.string.storage_part_other_summary
}

internal val StoragePart.icon: ImageVector
    @Composable get() = when (this) {
        StoragePart.Messages -> Symbols.Chat
        StoragePart.Media -> Symbols.PermMedia
        StoragePart.Keys -> Symbols.Key
        StoragePart.Search -> Symbols.Search
        StoragePart.Ai -> Symbols.Summarize
        StoragePart.Temporary -> Symbols.CleaningServices
        StoragePart.App -> Symbols.Info
        StoragePart.Other -> Symbols.Database
    }

/**
 * Each part takes the pastel of the settings page it belongs to, so the bar reads like the
 * settings grid; the parts with no page of their own take quiet colours from the theme.
 */
@Composable
@ReadOnlyComposable
internal fun StoragePart.tone(): Color = when (this) {
    StoragePart.Messages -> toneOf(SettingsCategory.Conversations)
    StoragePart.Media -> toneOf(SettingsCategory.Media)
    StoragePart.Keys -> toneOf(SettingsCategory.Security)
    StoragePart.Search -> toneOf(SettingsCategory.Appearance)
    StoragePart.Ai -> toneOf(SettingsCategory.Ai)
    StoragePart.Temporary -> toneOf(SettingsCategory.Notifications)
    StoragePart.App -> toneOf(SettingsCategory.About)
    StoragePart.Other -> MaterialTheme.colorScheme.outline
}
