package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.phalanx.android.R

/** What a feature runs on: [title] names it, [label] says where it stands, [ready] whether it can work. */
internal class FeatureModels(@StringRes val title: Int, val label: String, val ready: Boolean)

/** Ready once a model is [installed], or when the [cloud] writes instead of one. */
@Composable
internal fun modelOf(installed: String?, cloud: Boolean = false): FeatureModels {
    val label = when {
        cloud -> R.string.feature_in_cloud
        installed != null -> R.string.feature_ready
        else -> R.string.feature_to_download
    }
    return FeatureModels(R.string.feature_model, stringResource(label), ready = cloud || installed != null)
}
