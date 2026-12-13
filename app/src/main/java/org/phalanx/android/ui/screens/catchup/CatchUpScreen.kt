package org.phalanx.android.ui.screens.catchup

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.ui.components.PhalanxSnackbarHost
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.screenGround
import org.phalanx.android.ui.components.showReport
import org.phalanx.android.ui.components.showUndo
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols

/**
 * Every room with something unread, caught up on in turn: first what is waiting on the user across
 * all of them, then what happened in each. Nothing is marked read unless asked.
 */
@Composable
fun CatchUpScreen(
    onBack: () -> Unit,
    onOpenRoom: (String) -> Unit,
    viewModel: CatchUpViewModel = hiltViewModel()
) {
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val inCloud by viewModel.inCloud.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val doneLabel = stringResource(R.string.catch_up_marked_done)
    val undoLabel = stringResource(R.string.undo)
    CatchUpLayout(
        cards = cards,
        inCloud = inCloud,
        snackbar = snackbar,
        onBack = onBack,
        onOpenRoom = onOpenRoom,
        onRemind = viewModel::remind,
        onCancelReminder = viewModel::cancelReminder,
        onDone = { need ->
            viewModel.markDone(need.card.room.id, need.kind)
            scope.launch {
                snackbar.showUndo(doneLabel, undoLabel) { viewModel.undoDone(need.card.room.id, need.kind, need.text) }
            }
        },
        onMarkRead = viewModel::markRead,
        onMore = viewModel::more
    )
}

/** What needs an answer, then what happened, from what [CatchUpScreen] collects. */
@Composable
internal fun CatchUpLayout(
    cards: List<CatchUpCard>,
    inCloud: Boolean,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onRemind: (card: CatchUpCard, kind: NeedKind, atMillis: Long, onDone: (String?) -> Unit) -> Unit,
    onCancelReminder: (String) -> Unit,
    onDone: (Need) -> Unit,
    onMarkRead: (roomId: String, read: Boolean) -> Unit,
    onMore: () -> Unit
) {
    // By "room kind": where each need's reminder stands.
    var reminding by remember { mutableStateOf(mapOf<String, Reminding>()) }
    val scope = rememberCoroutineScope()
    val failedLabel = stringResource(R.string.remind_failed)
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        // The summaries are the assistant's work: the glow takes the tertiary accent it wears elsewhere.
        modifier = Modifier.screenGround(scrollBehavior, MaterialTheme.colorScheme.tertiary),
        containerColor = ScreenContainer,
        topBar = {
            ScreenTopBar(
                title = stringResource(R.string.catch_up_title),
                onBack = onBack,
                scrollBehavior = scrollBehavior,
                actions = { WhereItRuns(inCloud) }
            )
        },
        snackbarHost = { PhalanxSnackbarHost(snackbar) }
    ) { padding ->
        if (cards.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.catch_up_empty), style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }
        val needs = needsOf(cards)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "progress") { CatchUpProgress(cards, Modifier.riseIn(0L)) }
            item(key = "needs") {
                SectionTitle(stringResource(R.string.catch_up_needs, needs.size))
            }
            if (needs.isEmpty()) {
                item(key = "nothing") { NothingWaiting() }
            }
            itemsIndexed(needs, key = { _, need -> needKey(need) }) { index, need ->
                val key = needKey(need)
                NeedCard(
                    need = need,
                    reminding = reminding[key] ?: Reminding.Idle,
                    onReply = { onOpenRoom(need.card.room.id) },
                    onRemind = { reminding = reminding + (key to it) },
                    onPick = { at ->
                        reminding = reminding + (key to Reminding.Set(null))
                        onRemind(need.card, need.kind, at) { id ->
                            reminding = reminding + (key to if (id != null) Reminding.Set(id) else Reminding.Idle)
                            if (id == null) scope.launch { snackbar.showReport(failedLabel) }
                        }
                    },
                    onUndoReminder = {
                        (reminding[key] as? Reminding.Set)?.reminderId?.let(onCancelReminder)
                        reminding = reminding + (key to Reminding.Idle)
                    },
                    onDone = { onDone(need) },
                    modifier = Modifier
                        .animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec()
                        )
                        .riseIn(stagger(index, CARD_FIRST, CARD_STEP), CardRise, CARD_FROM)
                )
            }
            item(key = "happened") {
                SectionTitle(stringResource(R.string.catch_up_what_happened))
            }
            itemsIndexed(cards, key = { _, card -> card.room.id }) { index, card ->
                HappenedCard(
                    card = card,
                    onOpen = { onOpenRoom(card.room.id) },
                    onMarkRead = { onMarkRead(card.room.id, it) },
                    modifier = Modifier.riseIn(
                        stagger(needs.size + index, CARD_FIRST, CARD_STEP),
                        CardRise,
                        CARD_FROM
                    )
                )
            }
            item(key = "more") {
                val motion = MaterialTheme.motionScheme
                AnimatedVisibility(
                    visible = cards.any { it.state == CardState.Waiting },
                    exit = shrinkVertically(motion.defaultEffectsSpec()) + fadeOut(motion.fastEffectsSpec())
                ) {
                    FilledTonalButton(
                        onClick = onMore,
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(48.dp)
                    ) { Text(stringResource(R.string.catch_up_more)) }
                }
            }
            item(key = "disclaimer") {
                Text(
                    text = stringResource(R.string.summary_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

private const val CARD_FIRST = 100L
private const val CARD_STEP = 80L
private const val CARD_FROM = 0.95f
private val CardRise = 26.dp

private fun needKey(need: Need) = "${need.card.room.id} ${need.kind}"

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp)
    )
}

@Composable
private fun NothingWaiting() {
    Surface(shape = CardShape, color = MaterialTheme.colorScheme.surfaceContainer) {
        Text(
            stringResource(R.string.catch_up_nothing_waiting),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
    }
}

// Where the catch-ups are written: on this phone, or by Claude, which the messages are sent to.
@Composable
private fun WhereItRuns(inCloud: Boolean) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.padding(end = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                if (inCloud) Symbols.Info else Symbols.PhonelinkLock,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Text(
                stringResource(if (inCloud) R.string.catch_up_in_cloud else R.string.catch_up_on_phone),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
