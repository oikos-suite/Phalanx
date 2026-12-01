package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.InitialAvatar
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.theme.Symbols

/**
 * The room list's side panel, swiped in from the left: the places that gather messages from every
 * chat (the reminders still to come, the saved messages and the people linked across networks),
 * then the settings. Networks themselves are the tabs above the list.
 */
@Composable
internal fun RoomListDrawer(
    drawerState: DrawerState,
    enabled: Boolean,
    reminders: Int,
    account: AccountProfile?,
    avatar: ImageBitmap?,
    onOpenAccount: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenPeople: () -> Unit,
    onOpenSettings: () -> Unit,
    content: @Composable () -> Unit
) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = enabled,
        drawerContent = {
            ModalDrawerSheet(drawerState = drawerState) {
                // Each opening replays the cascade: the account first, then the places in order.
                key(drawerState.targetValue == DrawerValue.Open) {
                    var order = 0
                    DrawerHeader(account, avatar, onOpenAccount, Modifier.riseIn(stagger(order++)))
                    DrawerItem(Symbols.AlarmOn, R.string.reminders_title, onOpenReminders, order++, reminders)
                    DrawerItem(Symbols.Bookmark, R.string.bookmarks_title, onOpenBookmarks, order++)
                    DrawerItem(Symbols.Link, R.string.people_title, onOpenPeople, order++)
                    HorizontalDivider(Modifier.padding(horizontal = 28.dp, vertical = 8.dp))
                    DrawerItem(Symbols.Settings, R.string.settings_title, onOpenSettings, order)
                }
            }
        },
        content = content
    )
}

/** Who is signed in, as a large cookie and their name; opens the account page. */
@Composable
private fun DrawerHeader(account: AccountProfile?, avatar: ImageBitmap?, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        modifier = modifier.padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InitialAvatar(
                name = account?.label.orEmpty(),
                shape = MaterialShapes.Cookie9Sided.toShape(),
                size = 56.dp,
                container = colors.primaryContainer,
                content = colors.onPrimaryContainer,
                image = avatar,
                textStyle = MaterialTheme.typography.titleLarge
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = account?.label ?: stringResource(R.string.loading),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                account?.takeIf { it.hasDisplayName }?.let {
                    Text(
                        text = it.userId,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerItem(icon: ImageVector, @StringRes label: Int, onClick: () -> Unit, order: Int, count: Int = 0) {
    NavigationDrawerItem(
        label = { Text(stringResource(label)) },
        selected = false,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null, Modifier.size(24.dp)) },
        badge = { if (count > 0) Text(count.toString()) },
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding).riseIn(stagger(order))
    )
}
