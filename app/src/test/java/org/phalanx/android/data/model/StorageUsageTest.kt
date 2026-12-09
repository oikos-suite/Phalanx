package org.phalanx.android.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class StorageUsageTest {
    @Test
    fun `whatever the measured parts leave of the data is other`() {
        val usage = StorageUsage.of(
            measured = mapOf(StoragePart.Messages to 300L, StoragePart.Media to 500L),
            dataBytes = 1_000L,
            appBytes = 50L
        )
        assertEquals(200L, usage.parts.toMap()[StoragePart.Other])
        assertEquals(1_050L, usage.total)
    }

    @Test
    fun `parts come largest first and empty ones are left out`() {
        val usage = StorageUsage.of(
            measured = mapOf(StoragePart.Keys to 10L, StoragePart.Media to 900L, StoragePart.Search to 0L),
            dataBytes = 910L,
            appBytes = 100L
        )
        assertEquals(listOf(StoragePart.Media, StoragePart.App, StoragePart.Keys), usage.parts.map { it.first })
    }

    @Test
    fun `stores measured larger than the walk never make other negative`() {
        val usage = StorageUsage.of(mapOf(StoragePart.Messages to 2_000L), dataBytes = 1_500L, appBytes = 0L)
        assertEquals(null, usage.parts.toMap()[StoragePart.Other])
    }

    @Test
    fun `only messages, media and temporary files count as clearable`() {
        val usage = StorageUsage.of(
            measured = mapOf(
                StoragePart.Messages to 100L,
                StoragePart.Media to 200L,
                StoragePart.Temporary to 30L,
                StoragePart.Keys to 400L,
                StoragePart.Ai to 500L
            ),
            dataBytes = 1_230L,
            appBytes = 10L
        )
        assertEquals(330L, usage.clearable)
    }
}
