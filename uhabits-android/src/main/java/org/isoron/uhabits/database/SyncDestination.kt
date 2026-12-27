package org.isoron.uhabits.database

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log

/**
 * The document the database is synced to, and how the last attempts went. Kept apart from the
 * app preferences: access granted to a document does not survive a restore on another device.
 */
class SyncDestination(private val context: Context) {
    private val preferences = context.getSharedPreferences("sync_destination", Context.MODE_PRIVATE)

    val uri: Uri?
        get() = preferences.getString("uri", null)?.let(Uri::parse)
    val name: String?
        get() = preferences.getString("name", null)
    val lastSuccess: Long
        get() = preferences.getLong("last_success", 0)
    val lastFailure: Long
        get() = preferences.getLong("last_failure", 0)
    internal val lastHash: String?
        get() = preferences.getString("last_hash", null)

    /**
     * Remembers a document returned by the system picker.
     *
     * @throws SecurityException if its provider only grants temporary access.
     */
    fun choose(document: Uri) {
        context.contentResolver.takePersistableUriPermission(document, Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        val previous = uri
        set(document, describe(document))
        if (previous != null && previous != document) release(previous)
    }

    fun set(uri: Uri, name: String) {
        preferences.edit().clear().putString("uri", uri.toString()).putString("name", name).apply()
    }

    fun clear() {
        val previous = uri
        preferences.edit().clear().apply()
        if (previous != null) release(previous)
    }

    internal fun succeeded(target: Uri, hash: String, time: Long) {
        if (target != uri) return
        preferences.edit()
            .putLong("last_success", time)
            .putString("last_hash", hash)
            .remove("last_failure")
            .apply()
    }

    internal fun failed(target: Uri, time: Long) {
        if (target != uri) return
        // The document may be truncated now, so the next attempt has to write it again.
        preferences.edit().putLong("last_failure", time).remove("last_hash").apply()
    }

    fun observe(listener: SharedPreferences.OnSharedPreferenceChangeListener) =
        preferences.registerOnSharedPreferenceChangeListener(listener)

    fun stopObserving(listener: SharedPreferences.OnSharedPreferenceChangeListener) =
        preferences.unregisterOnSharedPreferenceChangeListener(listener)

    private fun release(document: Uri) {
        try {
            context.contentResolver.releasePersistableUriPermission(document, Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        } catch (e: SecurityException) {
            Log.w("SyncDestination", "Access to the previous document was already gone", e)
        }
    }

    /** "file name (app name)", or as much of that as the provider tells us. */
    private fun describe(document: Uri): String {
        val file = try {
            context.contentResolver.query(document, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) it.getString(0) else null }
        } catch (e: Exception) {
            Log.w("SyncDestination", "Could not read the document name", e)
            null
        } ?: document.lastPathSegment.orEmpty()
        val manager = context.packageManager
        val provider = document.authority?.let { manager.resolveContentProvider(it, 0) }
        val app = provider?.applicationInfo?.loadLabel(manager)
        return if (app == null) file else "$file ($app)"
    }
}
