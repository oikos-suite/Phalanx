package org.phalanx.android.ui.screens.room

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.phalanx.android.core.prefs.RoomPrefsStore

/**
 * The theme picked for the current route's room, kept on this phone only and sealed like its other
 * per-room choices. Any screen whose route has a `roomId` can use it.
 */
@HiltViewModel
class ChatThemeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val roomPrefs: RoomPrefsStore
) : ViewModel() {
    private val roomId: String = checkNotNull(savedStateHandle[ROOM_ID]) { "The route has no room" }

    val theme: StateFlow<ChatTheme?> = roomPrefs.prefs
        .map { ChatTheme.of(it?.get(roomId)?.theme) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ChatTheme.of(roomPrefs.prefs.value?.get(roomId)?.theme))

    private val mutableFailed = MutableStateFlow(false)

    /** True after a choice could not be saved; the previous theme stays. */
    val failed: StateFlow<Boolean> = mutableFailed.asStateFlow()

    /** [theme] for the room, or its avatar's colour with null. */
    fun pick(theme: ChatTheme?) {
        viewModelScope.launch {
            try {
                roomPrefs.update(roomId) { it.copy(theme = theme?.key) }
                mutableFailed.value = false
            } catch (_: IOException) {
                mutableFailed.value = true
            }
        }
    }
}

private const val ROOM_ID = "roomId"
