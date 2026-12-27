package org.isoron.uhabits.database

import android.content.Context
import android.net.Uri
import android.util.Log
import org.isoron.uhabits.core.utils.DateUtils
import org.isoron.uhabits.utils.DatabaseUtils
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.Executors

/**
 * Overwrites the chosen [SyncDestination] with a verified copy of the database. The app has no
 * network access: a cloud provider's own app uploads the document after it is written.
 */
class DatabaseSync(
    private val context: Context,
    private val write: (Uri, File) -> Unit = { uri, file -> writeDocument(context, uri, file) },
    private val clock: () -> Long = System::currentTimeMillis
) {
    enum class Result { NO_DESTINATION, UP_TO_DATE, WRITTEN, FAILED }

    /** Writes if the data changed or the last write is a day old; [force] always writes. */
    fun run(force: Boolean = false): Result = synchronized(lock) {
        val destination = SyncDestination(context)
        val target = destination.uri ?: return Result.NO_DESTINATION
        var copy: File? = null
        try {
            val file = File.createTempFile("loop-sync-", ".db", context.cacheDir)
            copy = file
            DatabaseSnapshot.write(DatabaseUtils.openDatabase(), file)
            BackupValidator.inspect(file)
            val hash = hash(file)
            val age = clock() - destination.lastSuccess
            if (!force && hash == destination.lastHash && age in 0 until DateUtils.DAY_LENGTH) {
                return Result.UP_TO_DATE
            }
            write(target, file)
            destination.succeeded(target, hash, clock())
            Result.WRITTEN
        } catch (e: Exception) {
            Log.e("DatabaseSync", "Sync failed", e)
            destination.failed(target, clock())
            Result.FAILED
        } finally {
            copy?.let {
                if (it.exists() && !it.delete()) Log.w("DatabaseSync", "Could not remove ${it.name}")
            }
        }
    }

    private fun hash(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    companion object {
        private val lock = Any()

        // Not the app's task runner: a slow cloud provider must not delay check-ins.
        private val executor = Executors.newSingleThreadExecutor { Thread(it, "database-sync") }

        /** Runs a sync in the background. */
        fun request(context: Context, force: Boolean = false) {
            val app = context.applicationContext
            executor.execute { DatabaseSync(app).run(force) }
        }

        private fun writeDocument(context: Context, uri: Uri, file: File) {
            // "t" truncates, so a shorter database leaves no bytes of the previous one behind.
            context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                file.inputStream().use { input -> input.copyTo(output) }
                output.flush()
            } ?: throw IOException("Document provider returned no output stream")
        }
    }
}
