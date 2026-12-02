package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.NativeLanguage
import com.example.domain.model.UserProfileData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hangulDataStore by preferencesDataStore(name = "hangulmate_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val NATIVE_LANG = stringPreferencesKey("native_language")
        val XP_POINTS = intPreferencesKey("xp_points")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val DAILY_GOAL_XP = intPreferencesKey("daily_goal_xp")
        val LAST_STUDY_DAY_KST = stringPreferencesKey("last_study_day_kst")
        val DNA_SCORE = intPreferencesKey("dna_score")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val SILENT_SUBTITLE_MODE = booleanPreferencesKey("silent_subtitle_mode")
        val GUEST_MODE_ACTIVE = booleanPreferencesKey("guest_mode_active")
    }

    val cachedProfileFlow: Flow<UserProfileData> = context.hangulDataStore.data.map { prefs ->
        UserProfileData(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Scholar",
            nativeLanguage = NativeLanguage.fromCode(prefs[Keys.NATIVE_LANG] ?: "BN"),
            xpPoints = prefs[Keys.XP_POINTS] ?: 0,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 1,
            dailyGoalXp = prefs[Keys.DAILY_GOAL_XP] ?: 100,
            lastStudyDayKst = prefs[Keys.LAST_STUDY_DAY_KST] ?: "",
            dnaScore = prefs[Keys.DNA_SCORE] ?: 100,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
        )
    }

    val silentSubtitleOverrideFlow: Flow<Boolean> = context.hangulDataStore.data.map { prefs ->
        prefs[Keys.SILENT_SUBTITLE_MODE] ?: false
    }

    val guestModeFlow: Flow<Boolean> = context.hangulDataStore.data.map { prefs ->
        prefs[Keys.GUEST_MODE_ACTIVE] ?: false
    }

    suspend fun saveCachedProfile(profile: UserProfileData) {
        context.hangulDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = profile.displayName
            prefs[Keys.NATIVE_LANG] = profile.nativeLanguage.code
            prefs[Keys.XP_POINTS] = profile.xpPoints
            prefs[Keys.DAILY_STREAK] = profile.dailyStreak
            prefs[Keys.DAILY_GOAL_XP] = profile.dailyGoalXp
            prefs[Keys.LAST_STUDY_DAY_KST] = profile.lastStudyDayKst
            prefs[Keys.DNA_SCORE] = profile.dnaScore
            prefs[Keys.BIOMETRIC_ENABLED] = profile.biometricEnabled
            prefs[Keys.REMINDER_ENABLED] = profile.reminderEnabled
        }
    }

    suspend fun setSilentSubtitleOverride(enabled: Boolean) {
        context.hangulDataStore.edit { prefs ->
            prefs[Keys.SILENT_SUBTITLE_MODE] = enabled
        }
    }

    suspend fun setGuestMode(active: Boolean) {
        context.hangulDataStore.edit { prefs ->
            prefs[Keys.GUEST_MODE_ACTIVE] = active
        }
    }
}
