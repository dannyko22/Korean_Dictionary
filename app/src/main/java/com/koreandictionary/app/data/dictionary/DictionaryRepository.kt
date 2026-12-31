package com.koreandictionary.app.data.dictionary

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.koreandictionary.app.data.model.DictionaryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class DictionaryRepository(private val context: Context) {

    private val initMutex = Mutex()
    @Volatile
    private var database: SQLiteDatabase? = null

    private suspend fun getDatabase(): SQLiteDatabase = withContext(Dispatchers.IO) {
        database?.takeIf { it.isOpen }?.let { return@withContext it }
        initMutex.withLock {
            database?.takeIf { it.isOpen }?.let { return@withLock it }
            val dbFile = context.getDatabasePath(DB_NAME)
            if (!dbFile.exists() || dbFile.length() == 0L) {
                copyAssetDatabase(dbFile)
            }
            val opened = SQLiteDatabase.openDatabase(
                dbFile.path,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            database = opened
            opened
        }
    }

    private fun copyAssetDatabase(destination: File) {
        destination.parentFile?.mkdirs()
        val tempFile = File(destination.parentFile, "$DB_NAME.tmp")
        context.assets.open(DB_NAME).use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
                output.flush()
            }
        }
        if (destination.exists()) {
            destination.delete()
        }
        if (!tempFile.renameTo(destination)) {
            tempFile.copyTo(destination, overwrite = true)
            tempFile.delete()
        }
    }

    suspend fun search(query: String, limit: Int = 250): List<DictionaryEntry> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val db = getDatabase()
        val results = mutableListOf<DictionaryEntry>()
        db.query(
            TABLE_NAME,
            arrayOf(COL_ID, COL_DATA),
            "$COL_DATA LIKE ?",
            arrayOf("%$trimmed%"),
            null,
            null,
            null,
            limit.toString()
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(COL_ID)
            val dataIdx = cursor.getColumnIndexOrThrow(COL_DATA)
            while (cursor.moveToNext()) {
                val entry = DictionaryEntry.fromRawRow(
                    id = cursor.getInt(idIdx),
                    rawData = cursor.getString(dataIdx)
                )
                if (entry != null) {
                    results.add(entry)
                }
            }
        }
        DictionaryEntry.sortResults(results, trimmed)
    }

    suspend fun getById(id: Int): DictionaryEntry? = withContext(Dispatchers.IO) {
        val db = getDatabase()
        db.query(
            TABLE_NAME,
            arrayOf(COL_ID, COL_DATA),
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null,
            "1"
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                val idIdx = cursor.getColumnIndexOrThrow(COL_ID)
                val dataIdx = cursor.getColumnIndexOrThrow(COL_DATA)
                DictionaryEntry.fromRawRow(cursor.getInt(idIdx), cursor.getString(dataIdx))
            } else {
                null
            }
        }
    }

    suspend fun getTotalCount(): Int = withContext(Dispatchers.IO) {
        val db = getDatabase()
        db.rawQuery("SELECT COUNT(*) FROM $TABLE_NAME", null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    companion object {
        private const val DB_NAME = "koreandict.db"
        private const val TABLE_NAME = "koreandict"
        private const val COL_ID = "_id"
        private const val COL_DATA = "data"
    }
}
