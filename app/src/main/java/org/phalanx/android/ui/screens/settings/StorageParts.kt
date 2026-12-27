package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import org.phalanx.android.R
import org.phalanx.android.data.model.StoragePart
import org.phalanx.android.ui.theme.Hue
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

/** The part's own hue, the same in the bar and on its row under it; its page's where it has one. */
internal val StoragePart.hue: Hue
    get() = when (this) {
        StoragePart.Messages -> hueOf(SettingsCategory.Conversations)
        StoragePart.Media -> Hue.Rose
        StoragePart.Keys -> hueOf(SettingsCategory.Security)
        StoragePart.Search -> hueOf(SettingsCategory.Appearance)
        StoragePart.Ai -> hueOf(SettingsCategory.Ai)
        StoragePart.Temporary -> hueOf(SettingsCategory.Notifications)
        StoragePart.App -> Hue.Amber
        StoragePart.Other -> Hue.Teal
    }
