package org.phalanx.android.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale
import org.phalanx.android.R
import org.phalanx.android.core.ai.ModelTransfer
import org.phalanx.android.core.ai.translation.LanguagePair
import org.phalanx.android.ui.theme.Symbols

/**
 * Offline translation: a strip per language pair, each downloaded in one tap, its files together.
 * Each room picks the pair it auto-translates with, in its details, so there is no switch here.
 */
@Composable
internal fun TranslationFeature(viewModel: TranslationSettingsViewModel = hiltViewModel()) {
    val pairs by viewModel.pairs.collectAsStateWithLifecycle()
    val transfer by viewModel.transfer.collectAsStateWithLifecycle()
    // A pair is three files with no useful type, picked together.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        viewModel.import(uris)
    }
    val busy = transfer is ModelTransfer.Copying
    val rejected = R.string.settings_translation_rejected
    FeatureGroup(
        icon = Symbols.Translate,
        title = stringResource(R.string.feature_translation),
        summary = stringResource(R.string.feature_translation_description),
        models = FeatureModels(
            title = R.string.feature_languages,
            label = if (pairs.isEmpty()) {
                stringResource(R.string.feature_to_download)
            } else {
                pairs.joinToString { labelOf(it) }
            },
            ready = pairs.isNotEmpty()
        ),
        strips = viewModel.available.map { pairStrip(it, installed = it in pairs, busy, viewModel) } +
            transferStrip(transfer, rejected, viewModel::cancel) { picker.launch(arrayOf("*/*")) }
    )
}

private fun pairStrip(
    pair: LanguagePair,
    installed: Boolean,
    busy: Boolean,
    viewModel: TranslationSettingsViewModel
): Strip = { shape ->
    ModelStrip(
        title = labelOf(pair),
        bytes = viewModel.sizeOf(pair),
        installed = installed,
        busy = busy,
        shape = shape,
        onDownload = { viewModel.download(pair) },
        onRemove = { viewModel.remove(pair) }
    )
}

internal fun labelOf(pair: LanguagePair): String {
    fun name(code: String) = Locale.forLanguageTag(code).let { it.getDisplayLanguage(it) }
        .replaceFirstChar { it.titlecase(Locale.getDefault()) }
    return "${name(pair.from)} → ${name(pair.to)}"
}
