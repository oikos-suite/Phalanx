package org.phalanx.android.ui.screens.lock

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.components.screenGlow
import org.phalanx.android.ui.theme.LocalReducedMotion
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
    LockLayout(offersCode, check, onUnlock = ask, onSubmit = viewModel::submit, onEdited = viewModel::edited)
}

/** The lock, the unlock button and, when one is set, the code keypad, from what [LockScreen] collects. */
@Composable
internal fun LockLayout(
    offersCode: Boolean,
    check: CodeCheck,
    onUnlock: () -> Unit,
    onSubmit: (String) -> Unit,
    onEdited: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize().screenGlow(MaterialTheme.colorScheme.primary),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LockMark()
            Text(
                stringResource(R.string.lock_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                stringResource(R.string.lock_body),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onUnlock) {
                Icon(Symbols.Fingerprint, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text(stringResource(R.string.lock_unlock))
            }
            if (offersCode) CodeEntry(check, onSubmit, onEdited)
        }
    }
}

/** The lock on a cookie that breathes: it swells and turns a little, then settles. */
@Composable
private fun LockMark() {
    val breath = if (LocalReducedMotion.current) {
        0f
    } else {
        val value by rememberInfiniteTransition(label = "lock").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(BREATH_MILLIS), RepeatMode.Reverse),
            label = "breath"
        )
        value
    }
    Surface(
        shape = MaterialShapes.Cookie9Sided.toShape(),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.graphicsLayer {
            scaleX = 1f + GROW * breath
            scaleY = 1f + GROW * breath
            rotationZ = TURN * breath
        }
    ) {
        Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
            Icon(Symbols.Lock, contentDescription = null, modifier = Modifier.size(38.dp))
        }
    }
}

private const val BREATH_MILLIS = 2000
private const val GROW = 0.06f
private const val TURN = 10f
