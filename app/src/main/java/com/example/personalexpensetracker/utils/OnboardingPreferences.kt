package com.example.personalexpensetracker.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Utility for managing onboarding state using Android DataStore.
 * 
 * This class handles:
 * - Checking if user has completed onboarding
 * - Marking onboarding as complete
 * - Checking first app launch
 */
class OnboardingPreferences(private val context: Context) {
    
    companion object {
        private const val PREFERENCE_NAME = "app_preferences"
        private const val KEY_ONBOARDED = "onboarded"
        private const val KEY_FIRST_LAUNCH = "first_launch"
    }

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE)

    /**
     * Check if user has completed onboarding
     */
    fun isOnboarded(): Boolean {
        return sharedPreferences.getBoolean(KEY_ONBOARDED, false)
    }

    /**
     * Mark onboarding as complete
     */
    fun setOnboarded(completed: Boolean) {
        sharedPreferences.edit().apply {
            putBoolean(KEY_ONBOARDED, completed)
            apply()
        }
    }

    /**
     * Check if this is the first app launch
     */
    fun isFirstLaunch(): Boolean {
        return sharedPreferences.getBoolean(KEY_FIRST_LAUNCH, true)
    }

    /**
     * Mark first launch as complete
     */
    fun setFirstLaunchDone() {
        sharedPreferences.edit().apply {
            putBoolean(KEY_FIRST_LAUNCH, false)
            apply()
        }
    }

    /**
     * Complete entire onboarding process
     */
    fun completeOnboarding() {
        setOnboarded(true)
        setFirstLaunchDone()
    }

    /**
     * Clear all preferences (for testing)
     */
    fun clear() {
        sharedPreferences.edit().clear().apply()
    }
}

/**
 * Alternative: Using DataStore for Preferences (Modern Approach)
 * 
 * Add to build.gradle.kts:
 * implementation("androidx.datastore:datastore-preferences:1.0.0")
 */

// Extension function to create DataStore
val Context.preferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "app_preferences"
)

class OnboardingPreferencesDataStore(private val context: Context) {
    
    companion object {
        private val IS_ONBOARDED = booleanPreferencesKey("onboarded")
        private val IS_FIRST_LAUNCH = booleanPreferencesKey("first_launch")
    }

    /**
     * Flow that observes onboarding status
     */
    fun isOnboardedFlow(): Flow<Boolean> {
        return context.preferencesDataStore.data.map { preferences ->
            preferences[IS_ONBOARDED] ?: false
        }
    }

    /**
     * Flow that observes first launch status
     */
    fun isFirstLaunchFlow(): Flow<Boolean> {
        return context.preferencesDataStore.data.map { preferences ->
            preferences[IS_FIRST_LAUNCH] ?: true
        }
    }

    /**
     * Set onboarding as complete
     */
    suspend fun setOnboarded() {
        context.preferencesDataStore.edit { preferences ->
            preferences[IS_ONBOARDED] = true
        }
    }

    /**
     * Mark first launch as done
     */
    suspend fun setFirstLaunchDone() {
        context.preferencesDataStore.edit { preferences ->
            preferences[IS_FIRST_LAUNCH] = false
        }
    }

    /**
     * Complete entire onboarding
     */
    suspend fun completeOnboarding() {
        context.preferencesDataStore.edit { preferences ->
            preferences[IS_ONBOARDED] = true
            preferences[IS_FIRST_LAUNCH] = false
        }
    }

    /**
     * Clear all preferences (testing)
     */
    suspend fun clear() {
        context.preferencesDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
