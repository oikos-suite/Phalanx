package org.phalanx.android.ui.screens.devices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.phalanx.android.R
import org.phalanx.android.data.model.Device
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.listEntrance
import org.phalanx.android.ui.components.rememberIntro
import org.phalanx.android.ui.components.screenGround
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols

@Composable
fun DevicesScreen(onBack: () -> Unit, viewModel: DevicesViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DevicesLayout(state, onBack, onRemove = viewModel::askRemove, onRetry = viewModel::load)
    state.removing?.let { device ->
        RemoveDialog(device, state, viewModel::onPassword, viewModel::remove, viewModel::dismissRemove)
    }
}

/** This device and the account's other sessions, from what [DevicesScreen] collects. */
@Composable
internal fun DevicesLayout(state: DevicesUiState, onBack: () -> Unit, onRemove: (Device) -> Unit, onRetry: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.screenGround(scrollBehavior),
        containerColor = ScreenContainer,
        topBar = {
            ScreenTopBar(
                title = stringResource(R.string.account_devices),
                onBack = onBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        val devices = state.devices
        when {
            devices != null -> DeviceList(devices, padding, onRemove)
            state.loadFailed -> Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.devices_load_failed), color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onRetry) { Text(stringResource(R.string.devices_retry)) }
            }
            else -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { LoadingIndicator() }
        }
    }
}

@Composable
private fun DeviceList(devices: List<Device>, padding: PaddingValues, onRemove: (Device) -> Unit) {
    val motion = MaterialTheme.motionScheme
    val intro = rememberIntro()
    // This device leads as a card of its own; the other sessions follow as one segmented list.
    val current = devices.filter { it.isCurrent }
    val others = devices.filterNot { it.isCurrent }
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
        items(current, key = { it.id }) { device ->
            CurrentDevice(device, Modifier.padding(top = 8.dp).listEntrance(0, intro))
        }
        if (others.isNotEmpty()) {
            item(key = "others") {
                Text(
                    stringResource(R.string.devices_others),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp)
                )
            }
        }
        itemsIndexed(others, key = { _, device -> device.id }) { index, device ->
            SegmentedRow(
                headline = device.name?.takeIf { it.isNotBlank() } ?: device.id,
                supporting = deviceSummary(device),
                shape = segmentedShape(index, others.size),
                leading = { IconTile(Symbols.Devices) },
                // This device is signed out from the Account screen, which also cleans up locally.
                trailing = {
                    IconButton(onClick = { onRemove(device) }) {
                        Icon(
                            Symbols.Logout,
                            contentDescription = stringResource(R.string.devices_remove),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                modifier = Modifier
                    .animateItem(
                        fadeInSpec = motion.defaultEffectsSpec(),
                        placementSpec = motion.defaultSpatialSpec(),
                        fadeOutSpec = motion.fastEffectsSpec()
                    )
                    .listEntrance(index + 1, intro)
            )
        }
    }
}

@Composable
internal fun deviceSummary(device: Device): String {
    if (device.isCurrent) return stringResource(R.string.devices_this_device, device.id)
    val seen = device.lastSeenMillis?.let {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .format(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()))
    }
    return listOfNotNull(device.id, seen, device.lastSeenIp).joinToString(" · ")
}

@Composable
internal fun RemoveDialog(
    device: Device,
    state: DevicesUiState,
    onPassword: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.devices_remove_title, device.name ?: device.id)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.devices_remove_body))
                OutlinedTextField(
                    value = state.password,
                    onValueChange = onPassword,
                    label = { Text(stringResource(R.string.login_password)) },
                    singleLine = true,
                    enabled = !state.busy,
                    isError = state.wrongPassword || state.removeFailed,
                    supportingText = when {
                        state.wrongPassword -> {
                            { Text(stringResource(R.string.account_wrong_password)) }
                        }
                        state.removeFailed -> {
                            { Text(stringResource(R.string.devices_remove_failed)) }
                        }
                        else -> null
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = state.password.isNotEmpty() && !state.busy,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                if (state.busy) {
                    LoadingIndicator(Modifier.size(20.dp))
                } else {
                    Text(stringResource(R.string.devices_remove))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.busy) { Text(stringResource(R.string.account_cancel)) }
        }
    )
}
