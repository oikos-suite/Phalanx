package org.phalanx.android.ui.screens.account

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.InitialAvatar
import org.phalanx.android.ui.components.PressOutlinedButton
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols

/**
 * An outlined button that unfolds the name and photo as a chat shows them to others; while the name
 * is being edited it stays open and follows the name as it is typed.
 */
@Composable
internal fun HowOthersSeeYou(profile: AccountProfile, avatar: ImageBitmap?, nameDraft: String?) {
    var open by rememberSaveable { mutableStateOf(false) }
    val shown = open || nameDraft != null
    val motion = MaterialTheme.motionScheme
    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PressOutlinedButton(onClick = { open = !open }, modifier = Modifier.height(40.dp)) {
            Icon(
                if (shown) Symbols.VisibilityOff else Symbols.Visibility,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(stringResource(R.string.account_how_others_see), modifier = Modifier.padding(start = 8.dp))
        }
        AnimatedVisibility(
            visible = shown,
            enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
        ) { Preview(nameDraft?.takeIf { it.isNotBlank() } ?: profile.label, avatar) }
    }
}

@Composable
private fun Preview(name: String, avatar: ImageBitmap?) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = CardShape, color = colors.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            InitialAvatar(name = name, size = 32.dp, image = avatar, textStyle = MaterialTheme.typography.labelLarge)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary
                )
                Surface(
                    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp),
                    color = colors.surfaceContainerHigh
                ) {
                    Text(
                        stringResource(R.string.account_preview_bubble),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}
