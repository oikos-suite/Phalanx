package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.phalanx.android.R
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.CheckSwitch
import org.phalanx.android.ui.components.InitialAvatar
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.tabular

/**
 * The room list's side panel, swiped in from the left: who is signed in, then the messages kept
 * aside (saved, to be reminded of, archived), then the people and networks they come from. What
 * changes the app itself, ghost mode and the settings, sits at the foot, under the thumb. Networks
 * themselves are the tabs above the list.
 */
@Composable
internal fun RoomListDrawer(
    drawerState: DrawerState,
    enabled: Boolean,
    reminders: Int,
    archived: Int,
    account: AccountProfile?,
    avatar: ImageBitmap?,
    onOpenAccount: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenArchived: () -> Unit,
    onOpenPeople: () -> Unit,
    onOpenBridges: () -> Unit,
    onOpenSettings: () -> Unit,
    ghost: GhostModeViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val ghostOn by ghost.on.collectAsStateWithLifecycle()
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = enabled,
        drawerContent = {
            ModalDrawerSheet(
                drawerState = drawerState,
                drawerShape = RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.width(DrawerWidth)
            ) {
                // Each opening replays the cascade: the account first, then the places in order.
                key(drawerState.targetValue == DrawerValue.Open) {
                    Column(Modifier.fillMaxHeight().padding(horizontal = 12.dp, vertical = 8.dp)) {
                        var order = 0
                        DrawerHeader(account, avatar, onOpenAccount, Modifier.riseIn(stagger(order++)))
                        DrawerItem(Symbols.Bookmark, R.string.bookmarks_title, onOpenBookmarks, order++)
                        DrawerItem(Symbols.AlarmOn, R.string.reminders_title, onOpenReminders, order++, reminders)
                        DrawerItem(
                            Symbols.Archive,
                            R.string.roomlist_filter_archived,
                            onOpenArchived,
                            order++,
                            archived
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        DrawerItem(Symbols.Link, R.string.people_title, onOpenPeople, order++)
                        DrawerItem(Symbols.Hub, R.string.bridges_title, onOpenBridges, order++)
                        Spacer(Modifier.weight(1f))
                        DrawerItem(
                            Symbols.Incognito,
                            R.string.ghost_mode,
                            withHaptic(if (ghostOn) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn) {
                                ghost.set(!ghostOn)
                            },
                            order++
                        ) {
                            CheckSwitch(ghostOn)
                        }
                        DrawerItem(Symbols.Settings, R.string.settings_title, onOpenSettings, order)
                    }
                }
            }
        },
        content = content
    )
}

/** Who is signed in, their face and name over their address; opens the account page. */
@Composable
private fun DrawerHeader(account: AccountProfile?, avatar: ImageBitmap?, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        shape = CardShape,
        color = Color.Transparent,
        modifier = modifier.padding(top = 16.dp, bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InitialAvatar(
                name = account?.label.orEmpty(),
                size = 56.dp,
                image = avatar,
                textStyle = MaterialTheme.typography.titleLarge
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = account?.label ?: stringResource(R.string.loading),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                account?.let {
                    Text(
                        text = it.userId,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** A place, sliding in from the drawer's edge in its turn; [count] says how many wait there. */
@Composable
private fun DrawerItem(
    icon: ImageVector,
    @StringRes label: Int,
    onClick: () -> Unit,
    order: Int,
    count: Int = 0,
    trailing: (@Composable () -> Unit)? = null
) {
    val reduced = LocalReducedMotion.current
    val arrival = remember { Animatable(if (reduced) 1f else 0f) }
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(Unit) {
        delay(stagger(order))
        arrival.animateTo(1f, spring)
    }
    val reach = with(LocalDensity.current) { SlideFrom.toPx() }
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .graphicsLayer {
                alpha = arrival.value.coerceIn(0f, 1f)
                translationX = (arrival.value - 1f) * reach
            }
            .fillMaxWidth()
            .height(56.dp)
            .clip(CircleShape)
            .clickable(role = if (trailing != null) Role.Switch else Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Text(
            stringResource(label),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (count > 0) {
            Text(
                count.toString(),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = colors.onSurfaceVariant
            )
        }
        trailing?.invoke()
    }
}

private val DrawerWidth = 316.dp
private val SlideFrom = 24.dp
