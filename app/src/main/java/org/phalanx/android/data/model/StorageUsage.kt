package org.phalanx.android.data.model

/** What Phalanx keeps on the phone, by what the user would recognise it as. */
enum class StoragePart {
    /** Rooms' state and their cached messages: downloaded again when needed. */
    Messages,

    /** Photos, videos and files already opened: downloaded again when needed. */
    Media,

    /** End-to-end encryption keys. Never cleared: losing them loses old messages. */
    Keys,

    /** The on-device index that lets encrypted rooms be searched. */
    Search,

    /** Local AI models and the AI results kept on the phone. */
    Ai,

    /** Scratch files the app made and no longer needs. */
    Temporary,

    /** The installed app itself. */
    App,

    /** Settings, drafts, bookmarks and everything else that is too small to list on its own. */
    Other;

    /** Whether clearing the cache empties this part. */
    val clearable: Boolean get() = this == Messages || this == Media || this == Temporary
}

/** Bytes used by each [StoragePart], largest first; parts that use nothing are left out. */
data class StorageUsage(val parts: List<Pair<StoragePart, Long>>) {
    val total: Long = parts.sumOf { it.second }

    /** What clearing the cache would free, at most. */
    val clearable: Long = parts.filter { it.first.clearable }.sumOf { it.second }

    companion object {
        /**
         * Splits the app's data into parts. [measured] are the parts sized on their own; whatever
         * of [dataBytes] they do not explain is [StoragePart.Other]. [appBytes] is the app itself.
         */
        fun of(measured: Map<StoragePart, Long>, dataBytes: Long, appBytes: Long): StorageUsage {
            val known = measured.filterKeys { it != StoragePart.Other && it != StoragePart.App }
            val other = (dataBytes - known.values.sum()).coerceAtLeast(0)
            val all = known + mapOf(StoragePart.App to appBytes, StoragePart.Other to other)
            return StorageUsage(all.filterValues { it > 0 }.toList().sortedByDescending { it.second })
        }
    }
}
