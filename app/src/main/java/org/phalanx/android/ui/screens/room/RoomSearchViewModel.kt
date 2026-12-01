package org.phalanx.android.ui.screens.room

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.phalanx.android.data.repository.MessageHit
import org.phalanx.android.data.repository.MessageSearch
import org.phalanx.android.data.repository.SearchRepository

/** The messages of one conversation that match, newest first, and whether more may still come. */
@Immutable
data class RoomSearchResults(
    val hits: List<MessageHit> = emptyList(),
    val loading: Boolean = false,
    val endReached: Boolean = true,
    val failed: Boolean = false
)

/**
 * Search inside one conversation. The index on this phone covers every room and has no filter
 * by room, so its pages are read in order and only this conversation's messages kept; pages are
 * pulled until a screenful is found or the index runs out. Nothing leaves the phone.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class RoomSearchViewModel @Inject constructor(private val searches: SearchRepository) : ViewModel() {
    private val mutableQuery = MutableStateFlow("")
    val query: StateFlow<String> = mutableQuery.asStateFlow()

    private val rooms = MutableStateFlow<Set<String>>(emptySet())
    private val search = MutableStateFlow<MessageSearch?>(null)
    private val failed = MutableStateFlow(false)
    private var watching: Job? = null

    val results: StateFlow<RoomSearchResults> = search.flatMapLatest { current ->
        if (current == null) {
            flowOf(RoomSearchResults())
        } else {
            combine(current.hits, current.loading, current.endReached, rooms, failed) { hits, loading, end, ids, bad ->
                RoomSearchResults(
                    hits = if (mutableQuery.value.isBlank()) emptyList() else hits.filter { it.roomId in ids },
                    loading = loading,
                    endReached = end,
                    failed = bad
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, RoomSearchResults())

    /** Opens the index for [roomIds]; a person's thread searches each of its chats. */
    fun start(roomIds: Set<String>) {
        rooms.value = roomIds
        if (watching != null) return
        watching = viewModelScope.launch {
            // Too few of this room's messages in what is loaded: read on, while the index has more.
            launch {
                results.collect { found ->
                    val wanted = mutableQuery.value.isNotBlank() && found.hits.size < SCREENFUL
                    if (wanted && found.canReadOn) loadMore()
                }
            }
            search.value = searches.open()
            // Waits for a pause in typing, so the index is not queried on every key.
            mutableQuery.debounce(DEBOUNCE_MILLIS).distinctUntilChanged().collect { text ->
                failed.value = search.value?.setQuery(text)?.isFailure == true
            }
        }
    }

    fun onQueryChange(text: String) {
        mutableQuery.value = text
    }

    fun loadMore() {
        val current = search.value ?: return
        viewModelScope.launch { failed.value = current.loadMore().isFailure }
    }

    /** Closes the index until the next search, and forgets the query. */
    fun stop() {
        watching?.cancel()
        watching = null
        search.value?.close()
        search.value = null
        mutableQuery.value = ""
    }

    override fun onCleared() {
        search.value?.close()
    }

    private companion object {
        const val DEBOUNCE_MILLIS = 300L
        const val SCREENFUL = 12
    }
}

/** Nothing in flight, nothing failed, and the index has more: another page can be asked for. */
private val RoomSearchResults.canReadOn: Boolean
    get() = !loading && !endReached && !failed
