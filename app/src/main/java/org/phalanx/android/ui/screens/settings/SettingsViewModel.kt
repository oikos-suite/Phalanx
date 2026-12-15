package org.phalanx.android.ui.screens.settings

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.phalanx.android.core.prefs.SettingsStore
import org.phalanx.android.core.schedule.MorningCatchUpScheduler
import org.phalanx.android.data.model.AppSettings
import org.phalanx.android.data.model.LinkPreviewSource
import org.phalanx.android.data.model.LockTimeout
import org.phalanx.android.data.model.TextSize
import org.phalanx.android.data.model.ThemeMode
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.data.repository.AccountRepository
import org.phalanx.android.data.repository.BlockedUsersRepository
import org.phalanx.android.ui.components.decodeAvatar

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val store: SettingsStore,
    private val blockedUsers: BlockedUsersRepository,
    private val morning: MorningCatchUpScheduler,
    account: AccountRepository
) : ViewModel(), AppearanceEditor {
    /** The signed-in account, for the profile card at the top of settings. */
    val profile: StateFlow<AccountProfile?> = account.profile

    val avatar: StateFlow<ImageBitmap?> = account.avatar(AVATAR_PX)
        .map(::decodeAvatar)
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** Null until the file has been read once, so switches never flash their defaults. */
    val settings: StateFlow<AppSettings?> = store.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** Null until the account's list has loaded. */
    val blocked: StateFlow<List<String>?> = blockedUsers.blocked
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** Set when an unblock failed; cleared once shown. */
    private val mutableFailed = MutableStateFlow(false)
    val unblockFailed: StateFlow<Boolean> = mutableFailed.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) = edit { store.setThemeMode(mode) }

    override fun setDynamicColor(enabled: Boolean) = edit { store.setDynamicColor(enabled) }

    override fun setFrostedGlass(enabled: Boolean) = edit { store.setFrostedGlass(enabled) }

    override fun setAmoledBlack(enabled: Boolean) = edit { store.setAmoledBlack(enabled) }

    override fun setReduceMotion(enabled: Boolean) = edit { store.setReduceMotion(enabled) }

    override fun setHaptics(enabled: Boolean) = edit { store.setHaptics(enabled) }

    override fun setSounds(enabled: Boolean) = edit { store.setSounds(enabled) }

    override fun setMessageTextSize(size: TextSize) = edit { store.setMessageTextSize(size) }

    fun setEnterToSend(enabled: Boolean) = edit { store.setEnterToSend(enabled) }

    fun setMarkdown(enabled: Boolean) = edit { store.setMarkdown(enabled) }

    fun setSplitLongMessages(enabled: Boolean) = edit { store.setSplitLongMessages(enabled) }

    fun setStripLinkTrackers(enabled: Boolean) = edit { store.setStripLinkTrackers(enabled) }

    fun setLinkPreviews(source: LinkPreviewSource) = edit { store.setLinkPreviews(source) }

    fun setFullQualityImages(enabled: Boolean) = edit { store.setFullQualityImages(enabled) }

    fun setAutoLoadMedia(enabled: Boolean) = edit { store.setAutoLoadMedia(enabled) }

    fun setSendTypingNotices(enabled: Boolean) = edit { store.setSendTypingNotices(enabled) }

    fun setPublicReadReceipts(enabled: Boolean) = edit { store.setPublicReadReceipts(enabled) }

    fun setGhostMode(enabled: Boolean) = edit { store.setGhostMode(enabled) }

    fun setEmojiKitchen(enabled: Boolean) = edit { store.setEmojiKitchen(enabled) }

    fun setShowEditHistory(enabled: Boolean) = edit { store.setShowEditHistory(enabled) }

    fun setKeepDeletedMessages(enabled: Boolean) = edit { store.setKeepDeletedMessages(enabled) }

    fun setAiSummaries(enabled: Boolean) = edit {
        store.setAiSummaries(enabled)
        bookMorning(store.current())
    }

    fun setMorningCatchUp(enabled: Boolean) = edit {
        store.setMorningCatchUp(enabled)
        bookMorning(store.current())
    }

    fun setMorningCatchUpMinutes(minutes: Int) = edit {
        store.setMorningCatchUpMinutes(minutes)
        bookMorning(store.current())
    }

    // The morning job runs only while both switches are on; any change books or drops it at once.
    private fun bookMorning(current: AppSettings) {
        if (current.aiSummaries && current.morningCatchUp) {
            morning.schedule(current.morningCatchUpMinutes)
        } else {
            morning.cancel()
        }
    }

    fun setAiOnDisk(enabled: Boolean) = edit { store.setAiOnDisk(enabled) }

    fun setAiCloud(enabled: Boolean) = edit { store.setAiCloud(enabled) }

    fun setAutoTranscribe(enabled: Boolean) = edit { store.setAutoTranscribe(enabled) }

    fun setAppLock(enabled: Boolean) = edit { store.setAppLock(enabled) }

    fun setLockTimeout(timeout: LockTimeout) = edit { store.setLockTimeout(timeout) }

    fun setBlockScreenshots(enabled: Boolean) = edit { store.setBlockScreenshots(enabled) }

    fun setIncognitoKeyboard(enabled: Boolean) = edit { store.setIncognitoKeyboard(enabled) }

    fun unblock(userId: String) = edit {
        blockedUsers.unblock(userId).onFailure { mutableFailed.value = true }
    }

    fun dismissFailure() {
        mutableFailed.value = false
    }

    private fun edit(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val AVATAR_PX = 192
    }
}
