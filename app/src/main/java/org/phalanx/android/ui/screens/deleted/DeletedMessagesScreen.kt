package org.phalanx.android.ui.screens.deleted

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.ArchivedKind
import org.phalanx.android.data.model.DeletedMessage
import org.phalanx.android.ui.components.DangerSheet
import org.phalanx.android.ui.components.EmptyState
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.PressOutlinedButton
import org.phalanx.android.ui.components.SavedMessageCard
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.ShortDates
import org.phalanx.android.ui.components.dateLocale
import org.phalanx.android.ui.components.listEntrance
import org.phalanx.android.ui.components.rememberIntro
import org.phalanx.android.ui.components.screenGround
import org.phalanx.android.ui.theme.Symbols

@Composable
fun DeletedMessagesScreen(onBack: () -> Unit, viewModel: DeletedMessagesViewModel = hiltViewModel()) {
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    DeletedMessagesLayout(deleted, onBack, onClear = viewModel::clear)
}

/** The messages others deleted, as this device kept them, from what [DeletedMessagesScreen] collects. */
@Composable
internal fun DeletedMessagesLayout(deleted: List<DeletedMessage>, onBack: () -> Unit, onClear: () -> Unit) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val motion = MaterialTheme.motionScheme
    val intro = rememberIntro()
    GlassScaffold(
        modifier = Modifier.screenGround(scrollBehavior),
        containerColor = ScreenContainer,
        topBar = {
            ScreenTopBar(
                title = stringResource(R.string.settings_deleted_messages),
                onBack = onBack,
                actions = {
                    if (deleted.isNotEmpty()) {
                        PressOutlinedButton(
                            onClick = { confirming = true },
                            modifier = Modifier.padding(end = 12.dp).height(40.dp)
                        ) { Text(stringResource(R.string.deleted_clear)) }
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "scope") {
                if (deleted.isEmpty()) {
                    EmptyState(
                        Symbols.Delete,
                        stringResource(R.string.deleted_empty),
                        hint = stringResource(R.string.deleted_scope)
                    )
                } else {
                    Text(
                        text = stringResource(R.string.deleted_scope),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                    )
                }
            }
            itemsIndexed(deleted, key = { _, message -> message.eventId }) { index, message ->
                SavedMessageCard(
                    face = message.senderName,
                    place = "${message.senderName} ${stringResource(R.string.dot_separator)} ${message.roomName}",
                    text = headlineOf(message),
                    meta = timesOf(message),
                    action = {
                        Icon(
                            Symbols.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(end = 8.dp).size(18.dp)
                        )
                    },
                    struck = true,
                    modifier = Modifier
                        .animateItem(
                            fadeInSpec = motion.defaultEffectsSpec(),
                            placementSpec = motion.defaultSpatialSpec(),
                            fadeOutSpec = motion.fastEffectsSpec()
                        )
                        .listEntrance(index, intro)
                )
            }
        }
    }
    if (confirming) {
        ClearDialog(
            onConfirm = {
                onClear()
                confirming = false
            },
            onDismiss = { confirming = false }
        )
    }
}

/** Clearing the archive can't be undone: confirmed in a sheet, not a centred dialog. */
@Composable
private fun ClearDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    DangerSheet(
        icon = Symbols.Delete,
        title = stringResource(R.string.deleted_clear_title),
        body = stringResource(R.string.deleted_clear_body),
        confirm = stringResource(R.string.deleted_clear),
        busyLabel = stringResource(R.string.deleted_clear),
        busy = false,
        canConfirm = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

/** The text itself, or for media what kind it was, followed by its caption or file name. */
@Composable
private fun headlineOf(message: DeletedMessage): String {
    if (message.kind == ArchivedKind.Text) return message.text
    val label = stringResource(kindLabel(message.kind))
    return if (message.text.isEmpty()) label else "$label · ${message.text}"
}

@Composable
private fun timesOf(message: DeletedMessage): String {
    val locale = dateLocale()
    return stringResource(
        if (message.wasEdited) R.string.deleted_times_edited else R.string.deleted_times,
        ShortDates.dateTime(message.sentAtMillis, locale),
        ShortDates.following(message.sentAtMillis, message.deletedAtMillis, locale)
    )
}

@StringRes
private fun kindLabel(kind: ArchivedKind): Int = when (kind) {
    ArchivedKind.Text, ArchivedKind.Other -> R.string.timeline_kind_other
    ArchivedKind.Image -> R.string.timeline_kind_image
    ArchivedKind.Video -> R.string.timeline_kind_video
    ArchivedKind.Audio -> R.string.timeline_kind_audio
    ArchivedKind.File -> R.string.timeline_kind_file
    ArchivedKind.Location -> R.string.timeline_kind_location
    ArchivedKind.Sticker -> R.string.timeline_kind_sticker
}
