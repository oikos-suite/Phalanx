package org.phalanx.android.core.storage

import android.app.usage.StorageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import android.os.storage.StorageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.nio.file.Files
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sizes of the app's own folders, measured by walking them. Links are never followed, so the
 * native libraries linked from the data folder are counted once, with the app.
 */
@Singleton
internal class AppDisk @Inject constructor(@ApplicationContext private val context: Context) {
    /** Everything in the app's private data folder, caches included. */
    fun dataBytes(): Long = sizeOf(context.dataDir)

    /** Local AI models and the AI results kept on the phone. */
    fun aiBytes(): Long = AI_FOLDERS.sumOf { sizeOf(File(context.filesDir, it)) }

    /** Scratch files in the cache that nothing is using: see [scratch]. */
    fun temporaryBytes(): Long = scratch().sumOf(::sizeOf)

    /** Deletes the scratch files; those being sent or open in another app are left alone. */
    fun clearTemporary() {
        scratch().forEach { it.deleteRecursively() }
    }

    /**
     * The installed app: its packages and native libraries. Asked of Android, which needs no
     * permission for the app's own package.
     */
    fun appBytes(): Long {
        val stats = context.getSystemService(StorageStatsManager::class.java)
        return try {
            stats.queryStatsForPackage(StorageManager.UUID_DEFAULT, context.packageName, Process.myUserHandle())
                .appBytes
        } catch (e: PackageManager.NameNotFoundException) {
            throw IOException("Own package not found", e)
        }
    }

    // The SDK's stores live under "sessions"; upload, capture and open hold files being sent or
    // shown in another app right now, and are emptied at the next launch anyway.
    private fun scratch(): List<File> =
        context.cacheDir.listFiles().orEmpty().filter { it.name !in IN_USE }

    private fun sizeOf(root: File): Long {
        if (Files.isSymbolicLink(root.toPath())) return 0
        if (!root.isDirectory) return root.length()
        return root.listFiles().orEmpty().sumOf(::sizeOf)
    }

    private companion object {
        // AiDisk, VerifiedModelFile and TranslationModelStore keep their files in these folders.
        val AI_FOLDERS = listOf("ai", "ai_results", "mt")

        // ClientFactory, AttachmentPreparer and RustMediaRepository own these cache folders.
        val IN_USE = setOf("sessions", "upload", "capture", "open")
    }
}
