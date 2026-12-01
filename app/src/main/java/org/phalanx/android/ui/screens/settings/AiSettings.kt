package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.AppSettings
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols

/**
 * The on-device AI, as one card per feature: what it does, whether it is ready, its switch, and,
 * opened, the models it runs on. Keeping results on the phone, writing with Claude instead, and
 * where downloads come from close it.
 */
@Composable
internal fun AiSettings(
    current: AppSettings,
    viewModel: SettingsViewModel,
    ai: AiSettingsViewModel = hiltViewModel(),
    speech: SpeechSettingsViewModel = hiltViewModel(),
    translation: TranslationSettingsViewModel = hiltViewModel()
) {
    if (!ai.supported) {
        SegmentedRow(
            headline = stringResource(R.string.settings_ai_unsupported),
            shape = segmentedShape(0, 1),
            leading = { Icon(Symbols.Info, contentDescription = null) }
        )
        return
    }
    val model by ai.model.collectAsStateWithLifecycle()
    val voice by speech.model.collectAsStateWithLifecycle()
    val pairs by translation.pairs.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AiHero(if (current.aiCloud) R.string.settings_ai_intro_cloud else R.string.settings_ai_intro)
        FeatureCard(
            icon = Symbols.Summarize,
            shape = FeatureShapes.Summaries,
            title = stringResource(R.string.feature_summaries),
            description = stringResource(R.string.feature_summaries_description),
            status = statusOf(model?.let { ai.models.shortNameOf(it) }),
            checked = current.aiSummaries,
            onCheckedChange = viewModel::setAiSummaries
        ) { LanguageModels(ai) }
        if (current.aiSummaries) MorningCatchUpSetting(current, viewModel)
        FeatureCard(
            icon = Symbols.SpeechToText,
            shape = FeatureShapes.Voice,
            title = stringResource(R.string.feature_voice),
            description = stringResource(R.string.feature_voice_description),
            status = statusOf(voice?.let { speech.models.shortNameOf(it) }),
            checked = current.autoTranscribe,
            onCheckedChange = viewModel::setAutoTranscribe
        ) { SpeechModels(speech) }
        FeatureCard(
            icon = Symbols.Translate,
            shape = FeatureShapes.Translation,
            title = stringResource(R.string.feature_translation),
            description = stringResource(R.string.feature_translation_description),
            status = if (pairs.isEmpty()) {
                FeatureStatus(stringResource(R.string.feature_needs_pair), ready = false)
            } else {
                FeatureStatus(stringResource(R.string.feature_ready, pairs.joinToString { labelOf(it) }), ready = true)
            }
        ) { TranslationModels(translation) }
        SwitchGroup(
            listOf(
                SwitchSetting(
                    R.string.settings_ai_on_disk, R.string.settings_ai_on_disk_summary,
                    current.aiOnDisk, viewModel::setAiOnDisk
                )
            )
        )
        CloudSettings(current.aiCloud, viewModel::setAiCloud, ai)
        SectionLead(R.string.settings_ai_downloads_note)
    }
}

/** Ready with [installed]'s short name, or needing a model. */
@Composable
private fun statusOf(installed: Int?): FeatureStatus = if (installed == null) {
    FeatureStatus(stringResource(R.string.feature_needs_model), ready = false)
} else {
    FeatureStatus(stringResource(R.string.feature_ready, stringResource(installed)), ready = true)
}

/** The Ministral models every text feature runs on. */
@Composable
private fun LanguageModels(ai: AiSettingsViewModel) {
    val model by ai.model.collectAsStateWithLifecycle()
    val transfer by ai.transfer.collectAsStateWithLifecycle()
    ModelCards(
        models = ai.models,
        installed = model,
        transfer = transfer,
        icon = Symbols.Summarize,
        rejected = R.string.settings_ai_model_rejected,
        actions = ModelActions(ai::download, ai::import, ai::cancel, ai::remove)
    )
}

/** Where the AI runs, on a card washed in the AI's own colour, its sparkle turning now and then. */
@Composable
private fun AiHero(@StringRes text: Int) {
    val colors = MaterialTheme.colorScheme
    val tone = toneOf(SettingsCategory.Ai)
    val wash = Brush.linearGradient(listOf(lerp(colors.surfaceContainer, tone, WASH), colors.surfaceContainer))
    Row(
        modifier = Modifier.fillMaxWidth().clip(CardShape).background(wash).padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val turn = if (LocalReducedMotion.current) {
            0f
        } else {
            val value by rememberInfiniteTransition(label = "sparkle").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(SPARKLE_MILLIS), RepeatMode.Reverse),
                label = "turn"
            )
            value
        }
        Icon(
            ImageVector.vectorResource(SettingsCategory.Ai.icon),
            contentDescription = null,
            tint = tone,
            modifier = Modifier.size(32.dp).graphicsLayer {
                rotationZ = SPARKLE_TURN * turn
                scaleX = 1f + SPARKLE_GROW * turn
                scaleY = 1f + SPARKLE_GROW * turn
            }
        )
        Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
    }
}

private const val WASH = 0.22f
private const val SPARKLE_MILLIS = 2000
private const val SPARKLE_TURN = 18f
private const val SPARKLE_GROW = 0.12f
