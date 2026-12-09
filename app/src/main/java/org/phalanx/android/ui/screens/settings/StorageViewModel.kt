package org.phalanx.android.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.phalanx.android.data.model.StorageUsage
import org.phalanx.android.data.repository.StorageRepository

/** The storage page: what it last measured, and whether it is measuring or clearing now. */
internal data class StorageUiState(
    val usage: StorageUsage? = null,
    val measuring: Boolean = true,
    val clearing: Boolean = false,
    val failed: Boolean = false
)

/** What the last clear did, shown once. */
internal sealed interface StorageNotice {
    data class Freed(val bytes: Long) : StorageNotice

    data object ClearFailed : StorageNotice
}

@HiltViewModel
internal class StorageViewModel @Inject constructor(private val storage: StorageRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(StorageUiState())
    val state: StateFlow<StorageUiState> = mutableState.asStateFlow()

    private val mutableNotice = MutableStateFlow<StorageNotice?>(null)
    val notice: StateFlow<StorageNotice?> = mutableNotice.asStateFlow()

    init {
        measure()
    }

    fun measure() {
        mutableState.update { it.copy(measuring = true, failed = false) }
        viewModelScope.launch {
            val result = storage.usage()
            mutableState.update {
                it.copy(usage = result.getOrNull() ?: it.usage, measuring = false, failed = result.isFailure)
            }
        }
    }

    fun clearCache() {
        if (mutableState.value.clearing) return
        val before = mutableState.value.usage?.total
        mutableState.update { it.copy(clearing = true) }
        viewModelScope.launch {
            val cleared = storage.clearCache()
            val after = storage.usage()
            mutableState.update {
                it.copy(usage = after.getOrNull() ?: it.usage, clearing = false, failed = after.isFailure)
            }
            mutableNotice.value = when {
                cleared.isFailure -> StorageNotice.ClearFailed
                before != null && after.isSuccess -> StorageNotice.Freed(freed(before, after.getOrThrow().total))
                else -> null
            }
        }
    }

    fun noticeShown() {
        mutableNotice.value = null
    }

    private fun freed(before: Long, after: Long): Long = (before - after).coerceAtLeast(0)
}
