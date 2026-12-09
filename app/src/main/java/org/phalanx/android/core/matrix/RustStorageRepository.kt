package org.phalanx.android.core.matrix

import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.matrix.rustcomponents.sdk.ClientException
import org.phalanx.android.core.storage.AppDisk
import org.phalanx.android.data.model.StoragePart
import org.phalanx.android.data.model.StorageUsage
import org.phalanx.android.data.repository.StorageRepository

@Singleton
internal class RustStorageRepository @Inject constructor(
    private val active: ActiveClient,
    private val disk: AppDisk
) : StorageRepository {
    override suspend fun usage(): Result<StorageUsage> = withContext(Dispatchers.IO) {
        val client = active.client() ?: return@withContext Result.failure(IOException("Signed out"))
        try {
            // Null for a store the SDK cannot size; it is then counted under Other, not lost.
            val sizes = client.getStoreSizes()
            val measured = mapOf(
                StoragePart.Messages to (sizes.stateStore.bytes() + sizes.eventCacheStore.bytes()),
                StoragePart.Media to sizes.mediaStore.bytes(),
                StoragePart.Keys to sizes.cryptoStore.bytes(),
                StoragePart.Search to sizes.searchIndex.bytes(),
                StoragePart.Ai to disk.aiBytes(),
                StoragePart.Temporary to disk.temporaryBytes()
            )
            Result.success(StorageUsage.of(measured, disk.dataBytes(), disk.appBytes()))
        } catch (e: ClientException) {
            Result.failure(e)
        } catch (e: IOException) {
            Result.failure(e)
        }
    }

    override suspend fun clearCache(): Result<Unit> = withContext(Dispatchers.IO) {
        if (active.client() == null) return@withContext Result.failure(IOException("Signed out"))
        disk.clearTemporary()
        try {
            active.clearCaches()
            Result.success(Unit)
        } catch (e: ClientException) {
            Result.failure(e)
        }
    }

    private fun ULong?.bytes(): Long = this?.toLong() ?: 0L
}
