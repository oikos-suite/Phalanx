package org.phalanx.android.ui.screens.lock

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.theme.Symbols

/**
 * Covers the app until the user unlocks it. The system prompt opens by itself once; backing out of
 * it leaves this screen, whose button asks again. With a duress code set, a code field shows too.
 */
@Composable
internal fun LockScreen(onAuthenticating: () -> Unit, onResult: (Boolean) -> Unit) {
    val viewModel: LockViewModel = hiltViewModel()
    val offersCode by viewModel.offersCode.collectAsStateWithLifecycle()
    val check by viewModel.check.collectAsStateWithLifecycle()
    val prompt = rememberUnlockPrompt(onResult)
    val ask = {
        onAuthenticating()
        prompt()
    }
    LaunchedEffect(Unit) { ask() }
    // Back leaves the app, as from its first screen, instead of reaching the screens underneath.
    val activity = LocalActivity.current
    BackHandler { activity?.moveTaskToBack(true) }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = MaterialShapes.Cookie9Sided.toShape(),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                    Icon(Symbols.Lock, contentDescription = null, modifier = Modifier.size(40.dp))
                }
            }
            Text(
                stringResource(R.string.lock_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                stringResource(R.string.lock_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = ask) {
                Icon(Symbols.Fingerprint, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text(stringResource(R.string.lock_unlock))
            }
            if (offersCode) CodeEntry(check, viewModel::submit, viewModel::edited)
        }
    }
}
