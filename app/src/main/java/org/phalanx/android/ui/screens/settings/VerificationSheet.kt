package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.repository.VerificationStep
import org.phalanx.android.ui.components.AskSheet
import org.phalanx.android.ui.components.SheetAnswer
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.control

/** Compare the emoji on both devices; matching ones verify this session. Each step ends on a button, never a swipe. */
@Composable
internal fun VerificationSheet(
    step: VerificationStep,
    onMatch: () -> Unit,
    onNoMatch: () -> Unit,
    onClose: () -> Unit
) {
    val close = SheetAnswer(stringResource(R.string.close), onClick = onClose)
    val cancel = SheetAnswer(stringResource(R.string.cancel), onClick = onNoMatch)
    when (step) {
        VerificationStep.Idle -> Unit
        VerificationStep.Requested, VerificationStep.Starting -> Step(
            Symbols.PhonelinkLock, R.string.security_verify_device, R.string.security_verify_waiting, other = cancel
        ) {
            LoadingIndicator(Modifier.align(Alignment.CenterHorizontally).size(48.dp))
        }
        is VerificationStep.CompareEmoji -> Step(
            Symbols.PhonelinkLock,
            R.string.security_verify_device,
            R.string.security_emoji_compare,
            confirm = SheetAnswer(stringResource(R.string.security_emoji_match), onClick = onMatch),
            other = SheetAnswer(stringResource(R.string.security_emoji_no_match), onClick = onNoMatch)
        ) { EmojiGrid(step.emoji) }
        VerificationStep.Done -> Step(
            Symbols.VerifiedUser, R.string.security_verified, R.string.security_verified_summary, confirm = close
        )
        VerificationStep.Failed -> Step(
            Symbols.ErrorOutline,
            R.string.security_verify_failed_title,
            R.string.security_verify_failed,
            confirm = close
        )
    }
}

@Composable
private fun Step(
    icon: ImageVector,
    @StringRes title: Int,
    @StringRes body: Int,
    confirm: SheetAnswer? = null,
    other: SheetAnswer? = null,
    content: @Composable ColumnScope.() -> Unit = {}
) = AskSheet(
    icon = icon,
    title = stringResource(title),
    onDismiss = {},
    confirm = confirm,
    other = other,
    body = stringResource(body),
    closable = false,
    fields = content
)

/** The seven emoji in the order they must be compared, four then three, large enough to read across two screens. */
@Composable
private fun EmojiGrid(emoji: List<Pair<String, String>>) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.control,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            emoji.chunked(PER_ROW).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    row.forEach { (symbol, name) ->
                        Column(Modifier.width(80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(symbol, style = MaterialTheme.typography.displaySmall)
                            Text(
                                name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val PER_ROW = 4
