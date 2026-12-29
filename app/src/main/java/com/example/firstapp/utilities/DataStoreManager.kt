package com.example.firstapp.utilities

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException


private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = Constants.DataStore.FILE_NAME)

data class ScoreEntry(
    val score: Int,
    val lat: Double?,
    val lon: Double?
)

class DataStoreManager private constructor(context: Context) {
    private val dataStore = context.applicationContext.dataStore
    private val gson = Gson()
    private val listType = object : TypeToken<List<ScoreEntry>>() {}.type

    companion object {
        @Volatile
        private var instance: DataStoreManager? = null

        fun init(context: Context): DataStoreManager {
            return instance ?: synchronized(this) {
                instance ?: DataStoreManager(context).also { instance = it }
            }
        }

        fun getInstance(): DataStoreManager {
            return instance ?: throw IllegalStateException(
                "DataStoreManager must be initialized by calling init(context) before use."
            )
        }
    }

    private val safeData: Flow<Preferences> = dataStore.data.catch { exception ->
        if (exception is IOException) emit(emptyPreferences()) else throw exception
    }

    private suspend fun saveArray(key: String, entries: List<ScoreEntry>) {
        val json = gson.toJson(entries, listType)
        dataStore.edit { preferences ->
            preferences[stringPreferencesKey(key)] = json
        }
    }

    fun getArray(key: String): Flow<List<ScoreEntry>> =
        safeData.map { preferences ->
            val raw = preferences[stringPreferencesKey(key)]
            if (raw.isNullOrBlank()) {
                List(Constants.DataStore.TOP_SIZE) { ScoreEntry(0, 0.0, 0.0) }
            } else {
                decodeArray(raw)
            }
        }

    suspend fun checkScore(key: String, score: Int): Int {
        val current = getArray(key).first().toMutableList()
        if (current.isEmpty()) return -1

        // check placement
        var i = current.size
        while (i > 0 && score > current[i - 1].score)
            i--

        return if (i == current.size) -1 else i
    }

    suspend fun updateTop(key: String, place: Int, score: Int, lat: Double?, lon: Double?) {
        val current = getArray(key).first().toMutableList()
        if (current.isEmpty()) return

        // shift entries and add new entry
        for (i in current.lastIndex downTo place + 1) {
            current[i] = current[i - 1]
        }
        current[place] = ScoreEntry(score, lat, lon)

        saveArray(key, current)
    }

    private fun decodeArray(raw: String): List<ScoreEntry> {
        val parsed: List<ScoreEntry> = runCatching {
            gson.fromJson<List<ScoreEntry>>(raw, listType).orEmpty()
        }.getOrElse { emptyList() }

        return when {
            parsed.size == Constants.DataStore.TOP_SIZE -> parsed
            parsed.size > Constants.DataStore.TOP_SIZE -> parsed.take(Constants.DataStore.TOP_SIZE)
            else -> parsed + List(Constants.DataStore.TOP_SIZE - parsed.size) { ScoreEntry(0, 0.0, 0.0) }
        }
    }
}