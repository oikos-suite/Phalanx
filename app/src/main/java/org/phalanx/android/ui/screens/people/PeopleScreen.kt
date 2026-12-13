package org.phalanx.android.ui.screens.people

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.LinkReason
import org.phalanx.android.data.model.LinkSuggestion
import org.phalanx.android.data.model.Person
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.screenGround

/**
 * People whose chats on several networks the user linked, each chat opening its room, and the
 * links suggested for the user to confirm. Nothing is linked without that.
 */
@Composable
fun PeopleScreen(onBack: () -> Unit, onOpenRoom: (String) -> Unit, viewModel: PeopleViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val failure = stringResource(R.string.people_failed)
    LaunchedEffect(failed) {
        if (failed) {
            snackbar.showSnackbar(failure)
            viewModel.dismissFailure()
        }
    }
    PeopleLayout(state, snackbar, onBack, onOpenRoom, viewModel::link, viewModel::dismiss, viewModel::unlink)
}

/** Suggested links, then the people already linked, from what [PeopleScreen] collects. */
@Composable
internal fun PeopleLayout(
    state: PeopleState?,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onLink: (LinkSuggestion) -> Unit,
    onDismiss: (LinkSuggestion) -> Unit,
    onUnlink: (Person) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.screenGround(scrollBehavior),
        containerColor = ScreenContainer,
        topBar = {
            ScreenTopBar(
                title = stringResource(R.string.people_title),
                onBack = onBack,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val current = state ?: return@LazyColumn
            if (current.suggestions.isEmpty() && current.people.isEmpty()) {
                item(key = "empty") { Muted(stringResource(R.string.people_empty)) }
            }
            suggestions(current.suggestions, onLink, onDismiss)
            people(current.people, onOpenRoom, onUnlink)
        }
    }
}

private fun LazyListScope.suggestions(
    suggestions: List<LinkSuggestion>,
    onLink: (LinkSuggestion) -> Unit,
    onDismiss: (LinkSuggestion) -> Unit
) {
    if (suggestions.isEmpty()) return
    item(key = "suggested") { Heading(stringResource(R.string.people_suggested)) }
    items(suggestions, key = { pair -> "${pair.first.id} ${pair.second.id}" }) { suggestion ->
        SuggestionCard(
            suggestion,
            stringResource(reasonText(suggestion.reason)),
            onLink = { onLink(suggestion) },
            onDismiss = { onDismiss(suggestion) },
            // Linked or dismissed, the card folds away and the people below slide up into its place.
            modifier = Modifier.animateItem(
                fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec()
            )
        )
    }
}

private fun LazyListScope.people(people: List<Person>, onOpenRoom: (String) -> Unit, onUnlink: (Person) -> Unit) {
    if (people.isEmpty()) return
    item(key = "people") { Heading(stringResource(R.string.people_section)) }
    items(people, key = { person -> "person ${person.chats.first().id}" }) { person ->
        PersonCard(
            person,
            onOpenRoom,
            onUnlink,
            Modifier.animateItem(
                fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec()
            )
        )
    }
}

@StringRes
private fun reasonText(reason: LinkReason) =
    if (reason == LinkReason.SamePhone) R.string.people_same_phone else R.string.people_same_name

@Composable
private fun Heading(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 4.dp, top = 8.dp).semantics { heading() }
    )
}

@Composable
private fun Muted(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}
