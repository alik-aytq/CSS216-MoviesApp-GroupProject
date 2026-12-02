package com.example.moviesapp.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.syncDataStore by preferencesDataStore(
    name = "sync_preferences"
)

class SyncPreferences(
    private val context: Context
) {
    private val LAST_SYNC =
        longPreferencesKey("last_sync_at")

    val lastSyncedAt = context.syncDataStore.data.map {
        it[LAST_SYNC] ?: 0L
    }

    suspend fun setLastSyncedAt(time: Long) {
        context.syncDataStore.edit {
            it[LAST_SYNC] = time
        }
    }
}