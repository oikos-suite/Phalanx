package org.phalanx.android.ui.screens.room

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
import org.phalanx.android.data.model.VoiceSpeed

/** The speed every voice message plays at, remembered across conversations and restarts. */
@HiltViewModel
class VoiceSpeedViewModel @Inject constructor(private val settings: SettingsStore) : ViewModel() {
    val speed: StateFlow<VoiceSpeed> = settings.settings
        .map { it.voiceSpeed }
        .stateIn(viewModelScope, SharingStarted.Eagerly, VoiceSpeed.Normal)

    fun next() {
        val target = speed.value.next()
        viewModelScope.launch { settings.setVoiceSpeed(target) }
    }
}
