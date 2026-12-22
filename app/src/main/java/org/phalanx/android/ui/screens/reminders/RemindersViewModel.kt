package org.phalanx.android.ui.screens.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.phalanx.android.data.model.Reminder
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.data.repository.ReminderRepository
import org.phalanx.android.data.repository.RoomListRepository

/** The reminders still to come, and cancelling one. */
@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val repository: ReminderRepository,
    roomList: RoomListRepository
) : ViewModel() {
    /** Soonest first. */
    val reminders: StateFlow<List<Reminder>> = repository.reminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    /** The chats by ID, for the face each reminder shows. */
    val chats: StateFlow<Map<String, RoomSummary>> = roomList.rooms
        .map { rooms -> rooms.orEmpty().associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyMap())

    fun cancel(id: String) {
        viewModelScope.launch { repository.cancel(id) }
    }

    /** Sets a just-cancelled reminder again, as it was. */
    fun restore(reminder: Reminder) {
        viewModelScope.launch { repository.remind(reminder) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
