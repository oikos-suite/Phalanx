package org.phalanx.android.ui.screens.room

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import org.phalanx.android.core.emoji.EmojiCatalog
import org.phalanx.android.core.emoji.EmojiGroup
import org.phalanx.android.core.emoji.NamedEmoji

/** The emoji a reaction can be, read when the picker first opens. */
@HiltViewModel
class EmojiPickerViewModel @Inject constructor(catalog: EmojiCatalog) : ViewModel() {
    val groups: StateFlow<Map<EmojiGroup, List<NamedEmoji>>?> =
        flow { emit(catalog.groups()) }.stateIn(viewModelScope, SharingStarted.Lazily, null)
}
