package com.example.kotlin_h1

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.giphyDataStore: DataStore<Preferences> by preferencesDataStore(name = "giphy_cache")

private object PreferencesKeys {
    val CACHED_IMAGES = stringPreferencesKey("cached_images")
}

class GiphyRepository(
    private val context: Context,
    private val api: GiphyApi
) {
    suspend fun saveImages(images: List<GiphyImage>) {
        context.giphyDataStore.edit { preferences ->
            val json = Gson().toJson(images)
            preferences[PreferencesKeys.CACHED_IMAGES] = json
        }
    }

    fun getCachedImages(): Flow<List<GiphyImage>?> {
        return context.giphyDataStore.data.map { preferences ->
            val json = preferences[PreferencesKeys.CACHED_IMAGES]
            if (json != null) {
                try {
                    Gson().fromJson(json, object : TypeToken<List<GiphyImage>>() {}.type)
                } catch (e: Exception) {
                    null
                }
            } else null
        }
    }
}
