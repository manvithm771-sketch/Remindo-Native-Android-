package com.pixel.callreminderprototype.data.local

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.nio.charset.StandardCharsets

/**
 * Crash-safe storage for app-owned JSON documents.
 *
 * AtomicFile keeps the previous committed version available if a write is
 * interrupted. All access is serialized because the JavaScript bridge and
 * Android receivers can touch app data from different threads.
 */
object DurableJsonStore {
    private val lock = Any()

    private fun atomicFile(context: Context, name: String): AtomicFile {
        val directory = File(context.filesDir, "remindo-data")
        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Unable to create local data directory")
        }
        return AtomicFile(File(directory, "$name.json"))
    }

    fun exists(context: Context, name: String): Boolean = synchronized(lock) {
        atomicFile(context, name).baseFile.exists()
    }

    /**
     * Reads a durable JSON document, importing its previous SharedPreferences
     * value exactly once when the durable file does not yet exist.
     *
     * The check, legacy read and first write share the same process lock so
     * concurrent bridge/store reads cannot race the one-time migration.
     * An empty legacy value keeps the caller's fallback and does not create a
     * durable document, matching the previous store migration behavior.
     */
    fun readWithLegacyPreferences(
        context: Context,
        name: String,
        legacyPreferencesName: String,
        legacyKey: String,
        fallback: String = "[]"
    ): String = synchronized(lock) {
        val file = atomicFile(context, name)
        if (file.baseFile.exists()) {
            return@synchronized try {
                file.openRead().bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
            } catch (_: Exception) {
                fallback
            }
        }

        val legacyValue = context.getSharedPreferences(
            legacyPreferencesName,
            Context.MODE_PRIVATE
        ).getString(legacyKey, fallback) ?: fallback

        if (legacyValue != fallback) {
            write(context, name, legacyValue)
        }
        legacyValue
    }

    fun read(context: Context, name: String, fallback: String = "[]"): String = synchronized(lock) {
        val file = atomicFile(context, name)
        if (!file.baseFile.exists()) return@synchronized fallback
        try {
            file.openRead().bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
        } catch (_: Exception) {
            fallback
        }
    }

    fun write(context: Context, name: String, value: String) = synchronized(lock) {
        val file = atomicFile(context, name)
        var output: java.io.FileOutputStream? = null
        try {
            output = file.startWrite()
            output.write(value.toByteArray(StandardCharsets.UTF_8))
            output.fd.sync()
            file.finishWrite(output)
            output = null
        } catch (error: Exception) {
            if (output != null) file.failWrite(output)
            throw IllegalStateException("Unable to save local $name data", error)
        }
    }
}
