package necke.justin.android.pokedex

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

enum class PokemonState{
    UNSEEN,
    SEEN,
    CAUGHT
}

object PokedexDataStore {
    private lateinit var instance: DataStoreHelper

    fun init(context: Context) {
        if (!::instance.isInitialized) {
            instance = DataStoreHelper(context.applicationContext)
        }
    }

    fun get(): DataStoreHelper {
        if (!::instance.isInitialized) throw IllegalStateException("DataStore not initialized")
        return instance
    }
}

class DataStoreHelper(context: Context) {

    // Internal DataStore instance
    internal val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create {
        context.preferencesDataStoreFile("pokedexStore")
    }

    private fun buildKey(game: String, slot: Int, field: String): String =
        "${game}_${slot}_$field"

    suspend fun setGame(game: String){
        val key = stringPreferencesKey("game")
        dataStore.edit { preferences ->
            preferences[key] = game
        }
    }

    fun getGame(): Flow<String> {
        val key = stringPreferencesKey("game")
        return dataStore.data.map { prefs -> prefs[key] ?: "" }
    }


    suspend fun saveBoolean(game: String, slot: Int, field: String, value: Boolean) {
        val key = stringPreferencesKey(buildKey(game, slot, field))
        dataStore.edit { prefs ->
            prefs[key] = value.toString()
        }
    }

    suspend fun savePokeState(game: String, slot: Int, field: String, value: PokemonState) {
        val key = stringPreferencesKey(buildKey(game, slot, field))
        dataStore.edit{prefs ->
            prefs[key] = value.toString()
        }
    }

    suspend fun loadBoolean(game: String, slot: Int, field: String): Boolean {
        val key = stringPreferencesKey(buildKey(game, slot, field))
        val prefs = dataStore.data.first()
        return prefs[key]?.toBoolean() ?: false
    }

    // Save a JSONObject
    suspend fun saveJson(game: String, slot: Int, field: String, json: JSONObject) {
        val key = stringPreferencesKey(buildKey(game, slot, field))
        dataStore.edit { prefs ->
            prefs[key] = json.toString()
        }
    }

    // Load a JSONObject
    suspend fun loadJson(game: String, slot: Int, field: String): JSONObject {
        val key = stringPreferencesKey(buildKey(game, slot, field))
        val prefs = dataStore.data.first()
        val jsonStr = prefs[key] ?: "{}"
        return JSONObject(jsonStr)
    }

    // Save a JSONArray
    suspend fun saveJsonArray(game: String, slot: Int, field: String, array: JSONArray) {
        val key = stringPreferencesKey(buildKey(game, slot, field))
        dataStore.edit { prefs ->
            prefs[key] = array.toString()
        }
    }

    // Load a JSONArray
    suspend fun loadJsonArray(game: String, slot: Int, field: String): JSONArray {
        val key = stringPreferencesKey(buildKey(game, slot, field))
        val prefs = dataStore.data.first()
        val jsonStr = prefs[key] ?: "[]"
        return JSONArray(jsonStr)
    }

    // Save a simple string
    suspend fun saveString(game: String, slot: Int, field: String, value: String) {
        val key = stringPreferencesKey(buildKey(game, slot, field))
        dataStore.edit { prefs ->
            prefs[key] = value
        }
    }

    // Load a simple string
    suspend fun loadString(game: String, slot: Int, field: String): String? {
        val key = stringPreferencesKey(buildKey(game, slot, field))
        val prefs = dataStore.data.first()
        return prefs[key]
    }
}
