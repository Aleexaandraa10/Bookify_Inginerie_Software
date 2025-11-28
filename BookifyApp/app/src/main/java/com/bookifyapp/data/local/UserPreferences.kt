package com.bookifyapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// EXTENSIE PENTRU DATASTORE
val Context.dataStore by preferencesDataStore("user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        val SQL_USER_ID = intPreferencesKey("sql_user_id")
    }

    // citire userId
    val sqlUserIdFlow: Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[SQL_USER_ID]
    }

    // salvare userId in momentul cand faci login/register
    suspend fun saveSqlUserId(id: Int) {
        context.dataStore.edit { prefs ->
            prefs[SQL_USER_ID] = id
        }
    }
}
