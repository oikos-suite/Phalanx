package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.CheckSwitch
import org.phalanx.android.ui.components.InitialAvatar
import org.phalanx.android.ui.components.ModalSheet
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.hapticToggleable
import org.phalanx.android.ui.components.rememberFullSheetState
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.TileShape
import org.phalanx.android.ui.theme.raised
import org.phalanx.android.ui.theme.tabular

/**
 * Everything around the chats, opened from the user's own face: who is signed in, the messages
 * kept aside (saved, to be reminded of, archived), the people and networks they come from, then
 * what changes the app itself. A sheet rather than a side panel, so all of it opens under the thumb.
 */
@Composable
internal fun AccountSheet(
    account: AccountProfile?,
    avatar: ImageBitmap?,
    reminders: Int,
    archived: Int,
    onDismiss: () -> Unit,
    places: AccountPlaces,
    ghost: GhostModeViewModel = hiltViewModel()
) {
    val ghostOn by ghost.on.collectAsStateWithLifecycle()
    ModalSheet(onDismissRequest = onDismiss, sheetState = rememberFullSheetState()) {
        AccountMenu(account, avatar, reminders, archived, places, ghostOn, ghost::set)
    }
}

/** The sheet's own content, apart from its window, so it can be rendered on its own. */
@Composable
internal fun AccountMenu(
    account: AccountProfile?,
    avatar: ImageBitmap?,
    reminders: Int,
    archived: Int,
    places: AccountPlaces,
    ghostOn: Boolean,
    onGhost: (Boolean) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        AccountHeader(account, avatar, places.account)
        PlaceGroup(
            listOf(
                Place(Symbols.Bookmark, R.string.bookmarks_title, places.bookmarks),
                Place(Symbols.AlarmOn, R.string.reminders_title, places.reminders, reminders),
                Place(Symbols.Archive, R.string.roomlist_filter_archived, places.archived, archived)
            )
        )
        PlaceGroup(
            listOf(
                Place(Symbols.Link, R.string.people_title, places.people),
                Place(Symbols.Hub, R.string.bridges_title, places.bridges)
            )
        )
        Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
            SegmentedRow(
                headline = stringResource(R.string.ghost_mode),
                supporting = stringResource(R.string.ghost_mode_summary),
                shape = segmentedShape(0, 2),
                container = MaterialTheme.colorScheme.raised,
                interaction = Modifier.hapticToggleable(ghostOn, Role.Switch, onValueChange = onGhost),
                leading = { Icon(Symbols.Incognito, contentDescription = null) },
                trailing = { CheckSwitch(ghostOn) }
            )
            PlaceRow(Place(Symbols.Settings, R.string.settings_title, places.settings), segmentedShape(1, 2))
        }
    }
}

/** Where each row of the [AccountSheet] goes. */
@Immutable
internal class AccountPlaces(
    val account: () -> Unit,
    val bookmarks: () -> Unit,
    val reminders: () -> Unit,
    val archived: () -> Unit,
    val people: () -> Unit,
    val bridges: () -> Unit,
    val settings: () -> Unit
)

/** Who is signed in, their face and name over their address; opens the account page. */
@Composable
private fun AccountHeader(account: AccountProfile?, avatar: ImageBitmap?, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().clip(TileShape).clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        InitialAvatar(
            name = account?.label.orEmpty(),
            size = 80.dp,
            image = avatar,
            textStyle = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = account?.label ?: stringResource(R.string.loading),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 12.dp)
        )
        account?.takeIf { it.hasDisplayName }?.let {
            Text(
                text = it.userId,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** A place to go; [count] says how many wait there. */
private class Place(val icon: ImageVector, @StringRes val label: Int, val open: () -> Unit, val count: Int = 0)

@Composable
private fun PlaceGroup(places: List<Place>) {
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        places.forEachIndexed { index, place -> PlaceRow(place, segmentedShape(index, places.size)) }
    }
}

@Composable
private fun PlaceRow(place: Place, shape: Shape) {
    SegmentedRow(
        headline = stringResource(place.label),
        shape = shape,
        container = MaterialTheme.colorScheme.raised,
        interaction = Modifier.clickable(role = Role.Button, onClick = place.open),
        leading = { Icon(place.icon, contentDescription = null) },
        trailing = if (place.count > 0) {
            { Text(place.count.toString(), style = MaterialTheme.typography.labelLarge.tabular()) }
        } else {
            null
        }
    )
}
