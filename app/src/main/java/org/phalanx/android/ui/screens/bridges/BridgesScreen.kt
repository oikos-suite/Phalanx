package org.phalanx.android.ui.screens.bridges

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.BridgeHealth
import org.phalanx.android.data.model.BridgeNetwork
import org.phalanx.android.data.model.BridgeStatus
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.listEntrance
import org.phalanx.android.ui.components.pressShrink
import org.phalanx.android.ui.components.rememberIntro
import org.phalanx.android.ui.components.screenGround
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.AvatarShape

/**
 * Connect other chat networks, one row each: the bridges the homeserver runs can be connected,
 * which opens the chat with the bridge's bot where it walks through signing in.
 */
@Composable
fun BridgesScreen(onBack: () -> Unit, onOpenRoom: (String) -> Unit, viewModel: BridgesViewModel = hiltViewModel()) {
    val statuses by viewModel.statuses.collectAsStateWithLifecycle()
    val connecting by viewModel.connecting.collectAsStateWithLifecycle()
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    val health by viewModel.health.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.open.collect(onOpenRoom) }
    BridgesLayout(statuses, connecting, failed, health, onBack, onOpenRoom, onConnect = viewModel::connect)
}

/** One row per network, from what [BridgesScreen] collects; [statuses] null while they load. */
@Composable
internal fun BridgesLayout(
    statuses: List<BridgeStatus>?,
    connecting: BridgeNetwork?,
    failed: Boolean,
    health: Map<BridgeNetwork, BridgeHealth>,
    onBack: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onConnect: (BridgeStatus.Available) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    GlassScaffold(
        modifier = Modifier.screenGround(scrollBehavior),
        containerColor = ScreenContainer,
        topBar = {
            ScreenTopBar(
                title = stringResource(R.string.bridges_title),
                onBack = onBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        val list = statuses
        val intro = rememberIntro()
        if (list == null) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { LoadingIndicator() }
            return@GlassScaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(SegmentGap)
        ) {
            item {
                Text(
                    stringResource(if (failed) R.string.bridges_connect_failed else R.string.bridges_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 16.dp)
                )
            }
            itemsIndexed(list, key = { _, status -> status.network.name }) { index, status ->
                BridgeRow(
                    status,
                    health[status.network] ?: BridgeHealth.Unknown,
                    segmentedShape(index, list.size),
                    connecting,
                    onConnect,
                    onOpenRoom,
                    Modifier.listEntrance(index, intro)
                )
            }
        }
    }
}

@Composable
private fun BridgeRow(
    status: BridgeStatus,
    health: BridgeHealth,
    shape: Shape,
    connecting: BridgeNetwork?,
    onConnect: (BridgeStatus.Available) -> Unit,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val roomId = (status as? BridgeStatus.Available)?.roomId
    val colors = MaterialTheme.colorScheme
    val loggedOut = roomId != null && health == BridgeHealth.LoggedOut
    val connected = roomId != null && health == BridgeHealth.Connected
    val title = stringResource(titleOf(status.network))
    SegmentedRow(
        headline = title,
        supporting = stringResource(
            when {
                status is BridgeStatus.Unavailable -> R.string.bridges_unavailable
                loggedOut -> R.string.bridges_logged_out
                connected -> R.string.bridges_connected
                roomId != null -> R.string.bridges_chatting
                else -> R.string.bridges_available
            }
        ),
        // Connected reads in the tertiary colour, signed out in the error one, the rest quietly.
        supportingColor = when {
            loggedOut -> colors.error
            connected -> colors.tertiary
            else -> colors.onSurfaceVariant
        },
        shape = shape,
        modifier = modifier,
        leading = { LogoTile(logoOf(status.network), toneOf(status.network)) },
        trailing = when {
            status !is BridgeStatus.Available -> null
            connecting == status.network -> { { LoadingIndicator(Modifier.size(32.dp)) } }
            else -> {
                {
                    val interaction = remember { MutableInteractionSource() }
                    val small = Modifier.height(36.dp).pressShrink(interaction)
                    if (loggedOut) {
                        // Asks the bot to start signing in again, then opens the chat with it.
                        FilledTonalButton(
                            onClick = { onConnect(status) },
                            enabled = connecting == null,
                            modifier = small,
                            interactionSource = interaction
                        ) { Text(stringResource(R.string.bridges_reconnect)) }
                    } else if (roomId != null) {
                        OutlinedButton(
                            onClick = { onOpen(roomId) },
                            modifier = small,
                            interactionSource = interaction
                        ) { Text(stringResource(R.string.bridges_open)) }
                    } else {
                        Button(
                            onClick = { onConnect(status) },
                            enabled = connecting == null,
                            modifier = small,
                            interactionSource = interaction
                        ) { Text(stringResource(R.string.bridges_connect)) }
                    }
                }
            }
        }
    )
}

/** The network's own logo in white on its own colour, so each reads at a glance. */
@Composable
private fun LogoTile(@DrawableRes logo: Int, tone: Color) {
    Surface(shape = AvatarShape, color = tone, contentColor = Color.White) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            Icon(ImageVector.vectorResource(logo), contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}

/** Simple Icons' monochrome logos (CC0), the same the chat list shows for a network. */
@DrawableRes
private fun logoOf(network: BridgeNetwork): Int = when (network) {
    BridgeNetwork.WhatsApp -> R.drawable.brand_whatsapp
    BridgeNetwork.Discord -> R.drawable.brand_discord
    BridgeNetwork.Instagram -> R.drawable.brand_instagram
    BridgeNetwork.Messenger -> R.drawable.brand_messenger
    BridgeNetwork.Telegram -> R.drawable.brand_telegram
    BridgeNetwork.Signal -> R.drawable.brand_signal
}

private fun toneOf(network: BridgeNetwork): Color = when (network) {
    BridgeNetwork.WhatsApp -> BrandWhatsApp
    BridgeNetwork.Discord -> BrandDiscord
    BridgeNetwork.Instagram -> BrandInstagram
    BridgeNetwork.Messenger -> BrandMessenger
    BridgeNetwork.Telegram -> BrandTelegram
    BridgeNetwork.Signal -> BrandSignal
}

private val BrandWhatsApp = Color(0xFF25D366)
private val BrandDiscord = Color(0xFF5865F2)
private val BrandInstagram = Color(0xFFE1306C)
private val BrandMessenger = Color(0xFF0A7CFF)
private val BrandTelegram = Color(0xFF29A9EB)
private val BrandSignal = Color(0xFF3A76F0)

@StringRes
private fun titleOf(network: BridgeNetwork): Int = when (network) {
    BridgeNetwork.WhatsApp -> R.string.bridge_whatsapp
    BridgeNetwork.Discord -> R.string.bridge_discord
    BridgeNetwork.Instagram -> R.string.bridge_instagram
    BridgeNetwork.Messenger -> R.string.bridge_messenger
    BridgeNetwork.Telegram -> R.string.bridge_telegram
    BridgeNetwork.Signal -> R.string.bridge_signal
}
