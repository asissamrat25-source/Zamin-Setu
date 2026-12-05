package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bihar_zameen_setu_prefs")

class AppPreferences(private val context: Context) {

    companion object {
        private val KEY_IS_HINDI = booleanPreferencesKey("is_hindi")
        private val KEY_DISTRICT_ID = stringPreferencesKey("selected_district_id")
        private val KEY_LAGGI_HAATH = doublePreferencesKey("laggi_haath")
    }

    val isHindiFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_HINDI] ?: true
    }

    val selectedDistrictIdFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_DISTRICT_ID] ?: "patna"
    }

    val laggiHaathFlow: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[KEY_LAGGI_HAATH] ?: 5.5
    }

    suspend fun setHindi(isHindi: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_HINDI] = isHindi
        }
    }

    suspend fun setSelectedDistrict(districtId: String, defaultLaggiHaath: Double) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DISTRICT_ID] = districtId
            prefs[KEY_LAGGI_HAATH] = defaultLaggiHaath
        }
    }

    suspend fun setLaggiHaath(laggiHaath: Double) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAGGI_HAATH] = laggiHaath
        }
    }
}
