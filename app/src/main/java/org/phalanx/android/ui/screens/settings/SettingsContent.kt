package org.phalanx.android.ui.screens.settings

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.BuildConfig
import org.phalanx.android.R
import org.phalanx.android.data.model.AppSettings
import org.phalanx.android.data.model.LinkPreviewSource
import org.phalanx.android.data.model.TextSize
import org.phalanx.android.data.model.ThemeMode
import org.phalanx.android.ui.components.ConnectedToggleGroup
import org.phalanx.android.ui.components.LocalSystemBlurBlock
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.SystemBlurBlock
import org.phalanx.android.ui.components.isGlassSupported
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols

@Composable
internal fun MediaSettings(current: AppSettings, viewModel: SettingsViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        SwitchGroup(
            listOf(
                SwitchSetting(
                    R.string.settings_auto_load_media,
                    R.string.settings_auto_load_media_summary, current.autoLoadMedia, viewModel::setAutoLoadMedia
                ),
                SwitchSetting(
                    R.string.settings_full_quality,
                    R.string.settings_full_quality_summary, current.fullQualityImages, viewModel::setFullQualityImages
                )
            )
        )
    }
}

@Composable
internal fun PrivacySettings(current: AppSettings, viewModel: SettingsViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        SwitchGroup(
            listOf(
                SwitchSetting(
                    R.string.ghost_mode,
                    R.string.ghost_mode_summary, current.ghostMode,
                    viewModel::setGhostMode
                ),
                SwitchSetting(
                    R.string.settings_read_receipts,
                    R.string.settings_read_receipts_summary, current.publicReadReceipts,
                    viewModel::setPublicReadReceipts
                ),
                SwitchSetting(
                    R.string.settings_send_typing,
                    R.string.settings_send_typing_summary, current.sendTypingNotices,
                    viewModel::setSendTypingNotices
                ),
                SwitchSetting(
                    R.string.settings_strip_link_trackers,
                    R.string.settings_strip_link_trackers_summary, current.stripLinkTrackers,
                    viewModel::setStripLinkTrackers
                ),
                SwitchSetting(
                    R.string.settings_emoji_kitchen,
                    R.string.settings_emoji_kitchen_summary, current.emojiKitchen,
                    viewModel::setEmojiKitchen
                )
            )
        )
        Text(
            text = stringResource(R.string.settings_link_previews),
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )
        ConnectedToggleGroup(
            options = LinkPreviewSource.entries,
            selected = current.linkPreviews,
            label = { stringResource(it.labelRes()) },
            onSelect = viewModel::setLinkPreviews
        )
        Text(
            text = stringResource(current.linkPreviews.summaryRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
        )
    }
}

@StringRes
private fun LinkPreviewSource.labelRes(): Int = when (this) {
    LinkPreviewSource.Off -> R.string.settings_link_previews_off
    LinkPreviewSource.Phone -> R.string.settings_link_previews_phone
    LinkPreviewSource.Homeserver -> R.string.settings_link_previews_homeserver
}

/** What each choice gives away, so the user picks knowing who sees their links. */
@StringRes
private fun LinkPreviewSource.summaryRes(): Int = when (this) {
    LinkPreviewSource.Off -> R.string.settings_link_previews_off_summary
    LinkPreviewSource.Phone -> R.string.settings_link_previews_phone_summary
    LinkPreviewSource.Homeserver -> R.string.settings_link_previews_homeserver_summary
}

@Composable
internal fun AboutSettings() {
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        SegmentedRow(
            headline = stringResource(R.string.app_name),
            supporting = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
            shape = segmentedShape(0, 1),
            leading = { Icon(Symbols.Info, contentDescription = null) }
        )
    }
}

@Composable
internal fun AppearanceSettings(current: AppSettings, editor: AppearanceEditor) {
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        ThemePreview(current.messageTextSize)
        SettingsLabel(R.string.settings_theme_label)
        ConnectedToggleGroup(
            options = ThemeMode.entries,
            selected = current.themeMode,
            label = { stringResource(it.labelRes()) },
            onSelect = editor::setThemeMode
        )
        SettingsLabel(R.string.settings_text_size)
        TextSizeSlider(current.messageTextSize, editor::setMessageTextSize) { stringResource(it.labelRes()) }
        SettingsLabel(R.string.settings_colours_motion)
        SwitchGroup(
            buildList {
                // Wallpaper colours exist from Android 12; below that the switch would do nothing.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    add(
                        SwitchSetting(
                            R.string.settings_dynamic_color,
                            R.string.settings_dynamic_color_summary, current.dynamicColor, editor::setDynamicColor
                        )
                    )
                }
                // Hidden where the phone can never blur (below Android 12).
                if (isGlassSupported()) {
                    // Battery saver or the system holds the glass off: still there, greyed, with why.
                    val block = LocalSystemBlurBlock.current
                    add(
                        SwitchSetting(
                            R.string.settings_frosted_glass,
                            when (block) {
                                SystemBlurBlock.None -> R.string.settings_frosted_glass_summary
                                SystemBlurBlock.PowerSave -> R.string.settings_frosted_glass_power_save
                                SystemBlurBlock.SystemOff -> R.string.settings_frosted_glass_system_off
                            },
                            current.frostedGlass,
                            editor::setFrostedGlass,
                            enabled = block == SystemBlurBlock.None
                        )
                    )
                }
                add(
                    SwitchSetting(
                        R.string.settings_amoled,
                        R.string.settings_amoled_summary, current.amoledBlack, editor::setAmoledBlack
                    )
                )
                add(
                    SwitchSetting(
                        R.string.settings_reduce_motion,
                        R.string.settings_reduce_motion_summary, current.reduceMotion, editor::setReduceMotion
                    )
                )
                add(
                    SwitchSetting(
                        R.string.settings_haptics,
                        R.string.settings_haptics_summary, current.haptics, editor::setHaptics
                    )
                )
                add(
                    SwitchSetting(
                        R.string.settings_sounds,
                        R.string.settings_sounds_summary, current.sounds, editor::setSounds
                    )
                )
            }
        )
    }
}

@Composable
internal fun ConversationSettings(current: AppSettings, viewModel: SettingsViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        SwitchGroup(
            listOf(
                SwitchSetting(
                    R.string.settings_enter_to_send,
                    R.string.settings_enter_to_send_summary, current.enterToSend, viewModel::setEnterToSend
                ),
                SwitchSetting(
                    R.string.settings_markdown,
                    R.string.settings_markdown_summary, current.markdown, viewModel::setMarkdown
                ),
                SwitchSetting(
                    R.string.settings_split_long_messages,
                    R.string.settings_split_long_messages_summary, current.splitLongMessages,
                    viewModel::setSplitLongMessages
                )
            )
        )
    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.System -> R.string.settings_theme_system
    ThemeMode.Light -> R.string.settings_theme_light
    ThemeMode.Dark -> R.string.settings_theme_dark
}

@StringRes
private fun TextSize.labelRes(): Int = when (this) {
    TextSize.Small -> R.string.settings_text_small
    TextSize.Default -> R.string.settings_text_default
    TextSize.Large -> R.string.settings_text_large
}
