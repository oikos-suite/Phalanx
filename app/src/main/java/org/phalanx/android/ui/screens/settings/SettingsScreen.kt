package org.phalanx.android.ui.screens.settings

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.InitialAvatar
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.pressShrink
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.screenGround
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.theme.AvatarInk
import org.phalanx.android.ui.theme.Symbols

/** The settings home: who is signed in, then one row per page of settings. */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenBridges: () -> Unit,
    onOpenCategory: (SettingsCategory) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val avatar by viewModel.avatar.collectAsStateWithLifecycle()
    SettingsLayout(profile, avatar, onBack, onOpenAccount, onOpenBridges, onOpenCategory)
}

/** The settings home itself, apart from its view model, so it can be rendered on its own. */
@Composable
internal fun SettingsLayout(
    profile: AccountProfile?,
    avatar: ImageBitmap?,
    onBack: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenBridges: () -> Unit,
    onOpenCategory: (SettingsCategory) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.screenGround(scrollBehavior),
        containerColor = ScreenContainer,
        topBar = {
            ScreenTopBar(
                title = stringResource(R.string.settings_title),
                onBack = onBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(SegmentGap)
        ) {
            ProfileCard(profile, avatar, onOpenAccount)
            Spacer(Modifier.height(16.dp))
            SegmentedRow(
                headline = stringResource(R.string.bridges_title),
                supporting = stringResource(R.string.bridges_summary),
                shape = segmentedShape(0, 1),
                leading = { Icon(Symbols.Hub, contentDescription = null) },
                trailing = { Icon(Symbols.KeyboardArrowRight, contentDescription = null) },
                interaction = Modifier.clickable { onOpenBridges() }
            )
            Spacer(Modifier.height(16.dp))
            // Two tiles a row, rising in one after another: the pages scan as a grid of shapes.
            SettingsCategory.entries.withIndex().chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(bottom = TileGap),
                    horizontalArrangement = Arrangement.spacedBy(TileGap)
                ) {
                    pair.forEach { (index, category) ->
                        CategoryTile(
                            category,
                            onClick = { onOpenCategory(category) },
                            modifier = Modifier.weight(1f).fillMaxHeight().riseIn(stagger(index, step = TILE_STAGGER))
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/** The signed-in account with its photo and display name; opens the account page. */
@Composable
private fun ProfileCard(profile: AccountProfile?, avatar: ImageBitmap?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InitialAvatar(
                name = profile?.label.orEmpty(),
                size = 72.dp,
                image = avatar,
                textStyle = MaterialTheme.typography.headlineMedium
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = profile?.label ?: stringResource(R.string.loading),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                profile?.takeIf { it.hasDisplayName }?.let {
                    Text(
                        text = it.userId,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = stringResource(R.string.settings_profile_summary),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

private const val TILE_STAGGER = 40L
private val TileGap = 10.dp

/** One page of settings as a tile: its shape and accent, its name, and what it holds. */
@Composable
private fun CategoryTile(category: SettingsCategory, onClick: () -> Unit, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        interactionSource = interaction,
        modifier = modifier.pressShrink(interaction, TILE_PRESSED_SCALE)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CategoryIcon(category, pressed)
            Text(
                text = stringResource(category.title),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(category.summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private const val TILE_PRESSED_SCALE = 0.95f

/**
 * Each page gets its own pastel, the icon on a rounded square in it; pressed, the square rounds
 * further towards a circle, so the tile answers the finger.
 */
@Composable
private fun CategoryIcon(category: SettingsCategory, pressed: Boolean) {
    val round by animateIntAsState(
        if (pressed) PRESSED_ROUND else REST_ROUND,
        MaterialTheme.motionScheme.fastSpatialSpec()
    )
    Surface(shape = RoundedCornerShape(percent = round), color = toneOf(category), contentColor = AvatarInk) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Icon(painterResource(category.icon), contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}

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

private const val REST_ROUND = 40
private const val PRESSED_ROUND = 50
