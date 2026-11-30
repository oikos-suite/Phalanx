package org.phalanx.android.core.matrix

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.phalanx.android.data.model.NotifyMode

/**
 * The notification modes chosen on this device, by room. The SDK's cached mode on a room only
 * refreshes on its next room info update, so without this a choice shows the old state and a
 * notification can still slip through in between.
 */
@Singleton
internal class MuteStates @Inject constructor() {
    private val mutable = MutableStateFlow<Map<String, NotifyMode>>(emptyMap())

    val byRoom: StateFlow<Map<String, NotifyMode>> = mutable

    fun set(roomId: String, mode: NotifyMode) = mutable.update { it + (roomId to mode) }

    fun forget(roomId: String) = mutable.update { it - roomId }
}
