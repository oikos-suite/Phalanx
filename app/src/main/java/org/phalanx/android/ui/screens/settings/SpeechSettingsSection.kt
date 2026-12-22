package org.phalanx.android.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.AppSettings
import org.phalanx.android.ui.theme.Symbols

/** Writing voice messages out: by itself as they show, and the Whisper model it runs on. */
@Composable
internal fun SpeechFeature(
    current: AppSettings,
    settings: SettingsViewModel,
    viewModel: SpeechSettingsViewModel = hiltViewModel()
) {
    val model by viewModel.model.collectAsStateWithLifecycle()
    val transfer by viewModel.transfer.collectAsStateWithLifecycle()
    FeatureGroup(
        icon = Symbols.SpeechToText,
        title = stringResource(R.string.feature_voice),
        summary = stringResource(R.string.feature_voice_description),
        models = modelOf(model),
        strips = modelStrips(
            models = viewModel.models,
            installed = model,
            transfer = transfer,
            rejected = R.string.settings_speech_model_rejected,
            actions = ModelActions(viewModel::download, viewModel::import, viewModel::cancel, viewModel::remove)
        ),
        checked = current.autoTranscribe,
        onCheckedChange = settings::setAutoTranscribe
    )
}
