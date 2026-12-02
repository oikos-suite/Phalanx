package org.phalanx.android.ui.screens.roomlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.phalanx.android.core.prefs.SettingsStore

/** Ghost mode from the chat list: nobody sees this account read or type while it is on. */
@HiltViewModel
class GhostModeViewModel @Inject constructor(private val settings: SettingsStore) : ViewModel() {
    val on: StateFlow<Boolean> = settings.settings
        .map { it.ghostMode }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun set(enabled: Boolean) {
        viewModelScope.launch { settings.setGhostMode(enabled) }
    }
}
