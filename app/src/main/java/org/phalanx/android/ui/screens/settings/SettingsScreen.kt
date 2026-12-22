package org.phalanx.android.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.BuildConfig
import org.phalanx.android.R
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.IconTile
import org.phalanx.android.ui.components.InitialAvatar
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.screenGround
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.theme.AvatarInk
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols

/** The settings home: who is signed in, then one row per page of settings, by subject. */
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
    GlassScaffold(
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
            BridgesRow(onOpenBridges)
            CategoryRow(SettingsCategory.Notifications, segmentedShape(1, 2), order = 1, onOpenCategory)
            CategoryGroups.forEachIndexed { group, categories ->
                Spacer(Modifier.height(16.dp))
                val before = 2 + CategoryGroups.take(group).sumOf { it.size }
                categories.forEachIndexed { index, category ->
                    CategoryRow(category, segmentedShape(index, categories.size), before + index, onOpenCategory)
                }
            }
            Text(
                text = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun BridgesRow(onClick: () -> Unit) {
    SegmentedRow(
        headline = stringResource(R.string.bridges_title),
        supporting = stringResource(R.string.bridges_summary),
        shape = segmentedShape(0, 2),
        modifier = Modifier.riseIn(0L),
        leading = { IconTile(Symbols.Hub, ToneAccounts, AvatarInk) },
        trailing = { Icon(Symbols.KeyboardArrowRight, contentDescription = null) },
        interaction = Modifier.clickable(onClick = onClick)
    )
}

/** One page: its icon on its own pastel, its name and what it holds, rising in at its [order]. */
@Composable
private fun CategoryRow(
    category: SettingsCategory,
    shape: Shape,
    order: Int,
    onOpen: (SettingsCategory) -> Unit
) {
    SegmentedRow(
        headline = stringResource(category.title),
        supporting = stringResource(category.summary),
        shape = shape,
        modifier = Modifier.riseIn(stagger(order, step = ROW_STAGGER)),
        leading = { IconTile(ImageVector.vectorResource(category.icon), toneOf(category), AvatarInk) },
        trailing = { Icon(Symbols.KeyboardArrowRight, contentDescription = null) },
        interaction = Modifier.clickable { onOpen(category) }
    )
}

/** The signed-in account with its photo and display name; opens the account page. */
@Composable
private fun ProfileCard(profile: AccountProfile?, avatar: ImageBitmap?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CardShape,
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

/** Under what comes in (the accounts and their notifications): how the app looks and works, then who sees what. */
private val CategoryGroups = listOf(
    listOf(
        SettingsCategory.Appearance,
        SettingsCategory.Conversations,
        SettingsCategory.Storage,
        SettingsCategory.Ai
    ),
    listOf(SettingsCategory.Privacy, SettingsCategory.Security)
)
private const val ROW_STAGGER = 40L
