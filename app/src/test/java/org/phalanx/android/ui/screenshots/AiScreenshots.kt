package org.phalanx.android.ui.screenshots

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.R
import org.phalanx.android.core.ai.CloudKey
import org.phalanx.android.core.ai.ModelStore
import org.phalanx.android.core.ai.ModelTransfer
import org.phalanx.android.core.security.SecretBox
import org.phalanx.android.data.model.StoragePart
import org.phalanx.android.data.model.StorageUsage
import org.phalanx.android.data.repository.StorageRepository
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.screens.settings.AiSettingsViewModel
import org.phalanx.android.ui.screens.settings.CloudKeySheet
import org.phalanx.android.ui.screens.settings.CloudSettings
import org.phalanx.android.ui.screens.settings.FeatureGroup
import org.phalanx.android.ui.screens.settings.GatewaySheet
import org.phalanx.android.ui.screens.settings.ModelActions
import org.phalanx.android.ui.screens.settings.SettingsCategory
import org.phalanx.android.ui.screens.settings.SettingsCategoryFrame
import org.phalanx.android.ui.screens.settings.StorageSettings
import org.phalanx.android.ui.screens.settings.StorageViewModel
import org.phalanx.android.ui.screens.settings.modelOf
import org.phalanx.android.ui.screens.settings.modelStrips
import org.phalanx.android.ui.screens.settings.transferStrip
import org.phalanx.android.ui.theme.Symbols
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The settings pages a default phone never fills: the AI's models, storage once measured, the push gateway. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class AiScreenshots {
    @get:Rule
    val compose = createComposeRule()

    /** The native library isn't on a computer, so the page's parts are laid out here. */
    @Test
    @Config(qualifiers = TALL)
    fun ai() {
        val viewModel = aiViewModel(RuntimeEnvironment.getApplication())
        compose.shoot("55_ia") {
            SettingsCategoryFrame(SettingsCategory.Ai, remember { NoticeHostState() }, onBack = {}) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeatureGroup(
                        icon = Symbols.Summarize,
                        title = stringResource(R.string.feature_summaries),
                        summary = stringResource(R.string.feature_summaries_description),
                        models = modelOf(viewModel.models.first().name),
                        strips = modelStrips(
                            models = viewModel.models,
                            installed = viewModel.models.first().name,
                            transfer = ModelTransfer.Idle,
                            rejected = R.string.settings_ai_model_rejected,
                            actions = ModelActions({}, {}, {}, {})
                        ),
                        checked = true,
                        openAtFirst = true
                    )
                    FeatureGroup(
                        icon = Symbols.SpeechToText,
                        title = stringResource(R.string.feature_voice),
                        summary = stringResource(R.string.feature_voice_description),
                        models = modelOf(null),
                        strips = listOf(
                            transferStrip(ModelTransfer.Copying(HALF), R.string.settings_speech_model_rejected, {}, {})
                        ),
                        openAtFirst = true
                    )
                    CloudSettings(enabled = true, onEnabled = {}, ai = viewModel)
                }
            }
        }
    }

    @Test
    @Config(qualifiers = TALL)
    fun storage() {
        val measured = StorageUsage(
            listOf(
                StoragePart.Media to 412_000_000L,
                StoragePart.Ai to 238_000_000L,
                StoragePart.Messages to 96_000_000L,
                StoragePart.App to 61_000_000L,
                StoragePart.Search to 14_000_000L,
                StoragePart.Keys to 2_100_000L
            )
        )
        val viewModel = StorageViewModel(
            object : StorageRepository {
                override suspend fun usage() = Result.success(measured)

                override suspend fun clearCache() = Result.success(Unit)
            }
        )
        compose.shoot("56_stockage") {
            val notices = remember { NoticeHostState() }
            SettingsCategoryFrame(SettingsCategory.Storage, notices, onBack = {}) {
                StorageSettings(notices, viewModel)
            }
        }
    }

    @Test
    fun gateway() = compose.shootFocused("56_passerelle") {
        GatewaySheet(current = "", invalid = false, onSave = {}, onDismiss = {})
    }

    @Test
    fun cloudKey() = compose.shootFocused("56_cle_cloud") {
        CloudKeySheet(hasKey = true, onSave = {}, onRemove = {}, onDismiss = {})
    }

    private fun aiViewModel(context: Context) = AiSettingsViewModel(
        ModelStore(context, CoroutineScope(Dispatchers.Unconfined)),
        CloudKey(context, SecretBox())
    )
}

private const val HALF = 0.5f
