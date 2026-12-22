package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.repository.RecoveryStatus
import org.phalanx.android.data.repository.VerificationStep
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.SegmentedSection
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols

/**
 * This session's verification, then what guards this phone ([lock]), then what guards the account:
 * its recovery key and its signed-in devices.
 */
@Composable
internal fun SecuritySettings(
    notices: NoticeHostState,
    onOpenDevices: () -> Unit,
    viewModel: SecurityViewModel = hiltViewModel(),
    lock: @Composable () -> Unit
) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val step by viewModel.verification.collectAsStateWithLifecycle()
    val ui by viewModel.ui.collectAsStateWithLifecycle()

    val failure = stringResource(R.string.timeline_action_failed)
    LaunchedEffect(ui.failed) {
        if (ui.failed) {
            notices.showReport(failure, failure = true)
            viewModel.dismissFailure()
        }
    }
    SessionCard(status?.verified, onVerify = viewModel::startVerification, onEnterKey = viewModel::startEntering)
    lock()
    SegmentedSection(stringResource(R.string.security_account)) {
        when (status?.recovery) {
            RecoveryStatus.Off -> RecoveryRow(
                Symbols.Key, R.string.security_set_up, R.string.security_set_up_summary, ui.busy,
                viewModel::setUpRecovery
            )
            RecoveryStatus.On -> RecoveryRow(
                Symbols.Password, R.string.security_change_key, R.string.security_change_key_summary, ui.busy,
                viewModel::changeRecoveryKey
            )
            RecoveryStatus.Incomplete -> RecoveryRow(
                Symbols.Key, R.string.security_enter_key, R.string.security_enter_key_summary, ui.busy,
                viewModel::startEntering
            )
            RecoveryStatus.Unknown, null -> SegmentedRow(
                headline = stringResource(R.string.loading),
                shape = segmentedShape(0, 2),
                leading = { LoadingIndicator(Modifier.size(24.dp)) }
            )
        }
        SegmentedRow(
            headline = stringResource(R.string.account_devices),
            supporting = stringResource(R.string.account_devices_summary),
            shape = segmentedShape(1, 2),
            leading = { Icon(Symbols.Devices, contentDescription = null) },
            interaction = Modifier.clickable(onClick = onOpenDevices),
            trailing = { Icon(Symbols.KeyboardArrowRight, contentDescription = null) }
        )
    }

    ui.newKey?.let { RecoveryKeySheet(it, viewModel::dismissKey) }
    if (ui.entering) EnterKeySheet(ui.busy, ui.keyRejected, viewModel::enterKey, viewModel::dismissEntering)
    if (step != VerificationStep.Idle) {
        VerificationSheet(
            step = step,
            onMatch = viewModel::confirmVerification,
            onNoMatch = viewModel::cancelVerification,
            onClose = viewModel::closeVerification
        )
    }
}

@Composable
private fun RecoveryRow(
    icon: ImageVector,
    @StringRes title: Int,
    @StringRes summary: Int,
    busy: Boolean,
    onClick: () -> Unit
) {
    SegmentedRow(
        headline = stringResource(title),
        supporting = stringResource(summary),
        shape = segmentedShape(0, 2),
        leading = { Icon(icon, contentDescription = null) },
        trailing = if (busy) {
            { LoadingIndicator(Modifier.size(24.dp)) }
        } else {
            null
        },
        interaction = Modifier.clickable(enabled = !busy, onClick = onClick)
    )
}
