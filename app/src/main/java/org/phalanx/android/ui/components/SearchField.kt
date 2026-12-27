package org.phalanx.android.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import org.phalanx.android.R
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.raised

/**
 * The one field that finds something, on every screen and sheet: a filled pill whose cross empties
 * it. [onBack] turns it into a search screen's bar: the arrow sits inside it, in the magnifier's
 * place, and the keyboard comes up with the screen.
 */
@Composable
internal fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    @StringRes hint: Int,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    if (onBack != null) LaunchedEffect(Unit) { focus.requestFocus() }
    val container = MaterialTheme.colorScheme.raised
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        shape = CircleShape,
        leadingIcon = {
            if (onBack != null) BackButton(onBack) else Icon(Symbols.Search, contentDescription = null)
        },
        trailingIcon = { ClearButton(visible = query.isNotEmpty()) { onQueryChange("") } },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedContainerColor = container,
            unfocusedContainerColor = container
        ),
        modifier = modifier.fillMaxWidth().focusRequester(focus)
    )
}

@Composable
private fun ClearButton(visible: Boolean, onClick: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(motion.fastEffectsSpec()) + scaleIn(motion.fastSpatialSpec()),
        exit = fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.fastSpatialSpec())
    ) {
        IconButton(onClick = onClick) {
            Icon(Symbols.Close, contentDescription = stringResource(R.string.search_clear))
        }
    }
}
