package com.example.innovex.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class LocalPersistence(private val context: Context) {
    private val gson = Gson()

    suspend fun <T> saveList(key: String, list: List<T>) {
        val json = gson.toJson(list)
        context.dataStore.edit { preferences ->
            preferences[stringPreferencesKey(key)] = json
        }
    }

    suspend fun <T> loadList(key: String, typeToken: TypeToken<List<T>>): List<T>? {
        val json = context.dataStore.data.map { it[stringPreferencesKey(key)] }.first()
        return if (json != null) {
            gson.fromJson(json, typeToken.type)
        } else {
            null
        }
    }
}
