package org.phalanx.android.data.repository

import org.phalanx.android.data.model.StorageUsage

/** How much of the phone Phalanx uses, and freeing what it can download again. */
interface StorageRepository {
    /** Measures every part now; fails when the account's stores cannot be read. */
    suspend fun usage(): Result<StorageUsage>

    /**
     * Empties the caches: rooms' cached messages, media and scratch files. Keys, settings and the
     * session stay, so the account stays signed in and verified; rooms sync again on their own.
     */
    suspend fun clearCache(): Result<Unit>
}
