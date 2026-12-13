package org.phalanx.android.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.screenGround

/** One page of settings, titled with its category. */
@Composable
fun SettingsCategoryScreen(
    category: SettingsCategory,
    onBack: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenDeletedMessages: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val blocked by viewModel.blocked.collectAsStateWithLifecycle()
    val unblockFailed by viewModel.unblockFailed.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val failure = stringResource(R.string.settings_unblock_failed)
    LaunchedEffect(unblockFailed) {
        if (unblockFailed) {
            snackbar.showSnackbar(failure)
            viewModel.dismissFailure()
        }
    }
    SettingsCategoryFrame(category, snackbar, onBack) {
        if (category == SettingsCategory.Security) {
            SecuritySettings(onOpenDevices) { settings?.let { ScreenPrivacySection(it, viewModel) } }
            return@SettingsCategoryFrame
        }
        if (category == SettingsCategory.Notifications) {
            NotificationSettings()
            return@SettingsCategoryFrame
        }
        if (category == SettingsCategory.Storage) {
            StorageSettings(snackbar)
            return@SettingsCategoryFrame
        }
        val current = settings ?: return@SettingsCategoryFrame
        when (category) {
            SettingsCategory.Appearance -> AppearanceSettings(current, viewModel)
            SettingsCategory.Conversations -> ConversationSettings(current, viewModel)
            SettingsCategory.Media -> MediaSettings(current, viewModel)
            SettingsCategory.Privacy -> {
                PrivacySettings(current, viewModel)
                MessageHistorySection(current, viewModel, onOpenDeletedMessages)
                BlockedUsersSection(blocked, viewModel::unblock)
            }
            SettingsCategory.Ai -> AiSettings(current, viewModel)
            SettingsCategory.About -> AboutSettings()
            SettingsCategory.Security, SettingsCategory.Notifications, SettingsCategory.Storage -> Unit
        }
    }
}

/** A category's bar, glow and scrolling column, around the [content] of its settings. */
@Composable
internal fun SettingsCategoryFrame(
    category: SettingsCategory,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.screenGround(scrollBehavior, toneOf(category)),
        containerColor = ScreenContainer,
        topBar = {
            ScreenTopBar(
                title = stringResource(category.title),
                onBack = onBack,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        ) {
            content()
        }
    }
}
