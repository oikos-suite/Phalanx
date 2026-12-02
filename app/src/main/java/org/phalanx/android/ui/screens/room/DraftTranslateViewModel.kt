package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.core.ai.MAX_TRANSLATED_CHARS
import org.phalanx.android.core.ai.translation.LanguagePair
import org.phalanx.android.core.ai.translation.Translator
import org.phalanx.android.core.prefs.RoomPrefsStore
import org.phalanx.android.ui.navigation.RoomRoute

/** Where translating the draft stands. */
sealed interface DraftTranslation {
    data object Idle : DraftTranslation

    /** [source] is being translated; typing over it drops the translation. */
    data class Working(val source: String) : DraftTranslation

    /** The draft now reads [translated]; [original] is what the user wrote, to go back to. */
    data class Done(val original: String, val translated: String) : DraftTranslation

    data class Failed(@StringRes val message: Int) : DraftTranslation
}

/**
 * Translates the draft, before it is sent, into the language the room's messages arrive in: the
 * source of the pair picked for the room's auto-translation. Bergamot does it on the phone when the
 * opposite pair is installed; otherwise the language model does, as for any other translation.
 */
@HiltViewModel
class DraftTranslateViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val translator: Translator,
    roomPrefs: RoomPrefsStore
) : ViewModel() {
    private val roomId = savedStateHandle.toRoute<RoomRoute>().roomId

    /** The language code the draft is translated into; null when the room has no translation pair. */
    val target: StateFlow<String?> = roomPrefs.prefs
        .map { prefs -> prefs?.get(roomId)?.translatePair?.let(LanguagePair::ofKey)?.from }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val mutableState = MutableStateFlow<DraftTranslation>(DraftTranslation.Idle)
    val state: StateFlow<DraftTranslation> = mutableState.asStateFlow()

    private var job: Job? = null

    /** Translates [draft]; [onTranslated] puts the result in the field. */
    fun translate(draft: String, onTranslated: (String) -> Unit) {
        val language = target.value ?: return
        when {
            draft.isBlank() || mutableState.value is DraftTranslation.Working -> Unit
            // Only the start of a longer text would be translated, and the rest silently lost.
            draft.length > MAX_TRANSLATED_CHARS ->
                mutableState.value = DraftTranslation.Failed(R.string.composer_translate_too_long)
            else -> start(draft, language, onTranslated)
        }
    }

    private fun start(draft: String, language: String, onTranslated: (String) -> Unit) {
        mutableState.value = DraftTranslation.Working(draft)
        job = viewModelScope.launch {
            translator.translate(draft, Locale.forLanguageTag(language)) {}
                .onSuccess { translated ->
                    mutableState.value = DraftTranslation.Done(draft, translated)
                    onTranslated(translated)
                }
                .onFailure { mutableState.value = DraftTranslation.Failed(aiFailureMessage(it)) }
        }
    }

    /** The draft changed by hand, or was sent: what was translated no longer applies. */
    fun draftChanged(draft: String) {
        val current = mutableState.value
        val stale = when (current) {
            is DraftTranslation.Done -> draft != current.translated
            is DraftTranslation.Working -> draft != current.source
            is DraftTranslation.Failed -> true
            DraftTranslation.Idle -> false
        }
        if (!stale) return
        job?.cancel()
        mutableState.value = DraftTranslation.Idle
    }

    /** Back to what the user wrote; [onRestored] puts it in the field. */
    fun undo(onRestored: (String) -> Unit) {
        val done = mutableState.value as? DraftTranslation.Done ?: return
        mutableState.value = DraftTranslation.Idle
        onRestored(done.original)
    }
}
