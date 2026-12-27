package org.phalanx.android.ui.screens.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.PushFailure
import org.phalanx.android.data.model.PushStatus
import org.phalanx.android.ui.components.IconTile
import org.phalanx.android.ui.components.PressButton
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.SegmentedSection
import org.phalanx.android.ui.components.hapticSelectable
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.card

/** Whether pushes work, which distributor delivers them, and the gateway that relays them. */
@Composable
internal fun NotificationSettings(viewModel: NotificationsViewModel = hiltViewModel()) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val distributors by viewModel.distributors.collectAsStateWithLifecycle()
    val gateway by viewModel.customGateway.collectAsStateWithLifecycle()
    val editing by viewModel.editing.collectAsStateWithLifecycle()
    val reactions by viewModel.reactions.collectAsStateWithLifecycle()
    val content by viewModel.content.collectAsStateWithLifecycle()
    val reactionsFailed by viewModel.reactionsFailed.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var permitted by remember { mutableStateOf(notificationsPermitted(context)) }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permitted = it
    }
    // Back from the system settings or a distributor's install page: both may have changed.
    LifecycleResumeEffect(Unit) {
        permitted = notificationsPermitted(context)
        viewModel.refreshDistributors()
        onPauseOrDispose {}
    }

    StatusCard(
        status = status,
        permitted = permitted,
        onAllow = { askPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }
    )
    val selected = (status as? PushStatus.Active)?.distributor?.packageName
    // The only one there is, once it delivers, is named by the status above: nothing is left to choose.
    if (distributors.any { it.packageName != selected }) {
        SegmentedSection(stringResource(R.string.push_distributor_section)) {
            distributors.forEachIndexed { index, distributor ->
                val isSelected = distributor.packageName == selected
                SegmentedRow(
                    headline = distributor.label,
                    shape = segmentedShape(index, distributors.size),
                    leading = { RadioButton(selected = isSelected, onClick = null) },
                    interaction = Modifier.hapticSelectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { viewModel.useDistributor(distributor.packageName) }
                    )
                )
            }
        }
    }
    content?.let { NotificationContentSection(it, viewModel::setContent) }
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap), modifier = Modifier.padding(top = 16.dp)) {
        val rows = if (reactions == null) 1 else 2
        reactions?.let { on ->
            val summary = if (reactionsFailed) R.string.push_reactions_failed else R.string.push_reactions_summary
            SwitchRow(
                SwitchSetting(R.string.push_reactions, summary, on, viewModel::setReactions),
                segmentedShape(0, rows)
            )
        }
        SegmentedRow(
            headline = stringResource(R.string.push_gateway),
            supporting = gateway ?: stringResource(R.string.push_gateway_automatic),
            shape = segmentedShape(rows - 1, rows),
            trailing = { Icon(Symbols.KeyboardArrowRight, contentDescription = null) },
            interaction = Modifier.clickable(onClick = viewModel::editGateway)
        )
    }
    if (editing != GatewayEditing.Closed) {
        GatewaySheet(
            current = gateway.orEmpty(),
            invalid = editing == GatewayEditing.Invalid,
            onSave = viewModel::saveGateway,
            onDismiss = viewModel::dismissGateway
        )
    }
}

@Composable
private fun StatusCard(status: PushStatus, permitted: Boolean, onAllow: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val working = status is PushStatus.Active && permitted
    val broken = !permitted || status is PushStatus.Failed || status == PushStatus.NoDistributor
    val (title, body) = statusText(status)
    Surface(
        shape = CardShape,
        color = if (broken) colors.errorContainer else colors.card,
        contentColor = if (broken) colors.onErrorContainer else colors.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                when {
                    working -> IconTile(
                        Symbols.NotificationsActive, colors.primaryContainer, colors.onPrimaryContainer
                    )
                    broken -> IconTile(Symbols.NotificationsOff, colors.error, colors.onError)
                    else -> IconTile(Symbols.NotificationsPaused)
                }
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    body?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (broken) colors.onErrorContainer else colors.onSurfaceVariant
                        )
                    }
                }
            }
            if (!permitted) {
                PressButton(onClick = onAllow, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(stringResource(R.string.push_permission))
                }
            }
        }
    }
}

@Composable
private fun statusText(status: PushStatus): Pair<String, String?> = when (status) {
    is PushStatus.Active ->
        stringResource(R.string.push_on) to stringResource(R.string.push_on_summary, status.distributor.label)
    PushStatus.NoDistributor ->
        stringResource(R.string.push_no_distributor) to stringResource(R.string.push_no_distributor_summary)
    PushStatus.ChooseDistributor ->
        stringResource(R.string.push_choose) to stringResource(R.string.push_choose_summary)
    PushStatus.Off, PushStatus.Registering -> stringResource(R.string.push_setting_up) to null
    is PushStatus.Failed -> stringResource(R.string.push_failed) to stringResource(
        when (status.reason) {
            PushFailure.Network -> R.string.push_failed_network
            PushFailure.DistributorActionRequired -> R.string.push_failed_action
            PushFailure.Homeserver -> R.string.push_failed_homeserver
            PushFailure.Distributor -> R.string.push_failed_distributor
        }
    )
}

private fun notificationsPermitted(context: android.content.Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
