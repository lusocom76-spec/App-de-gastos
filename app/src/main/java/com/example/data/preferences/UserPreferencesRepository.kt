package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CurrencyOption
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "mis_gastos_prefs")

data class UserPreferences(
    val currency: CurrencyOption = CurrencyOption.USD,
    val hideBalances: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val autoCaptureEnabled: Boolean = true,
    val autoCaptureReviewBeforeSave: Boolean = false,
    val autoCaptureBanksOnly: Boolean = true,
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_CAPTURE_ENABLED = booleanPreferencesKey("auto_capture_enabled")
        val AUTO_CAPTURE_REVIEW = booleanPreferencesKey("auto_capture_review")
        val AUTO_CAPTURE_BANKS_ONLY = booleanPreferencesKey("auto_capture_banks_only")
    }

    val preferences: Flow<UserPreferences> = context.userPrefsDataStore.data.map { prefs ->
        val currency = CurrencyOption.fromCode(prefs[Keys.CURRENCY_CODE] ?: CurrencyOption.USD.code)
        val hideBalances = prefs[Keys.HIDE_BALANCES] ?: false
        val themeMode = when (prefs[Keys.THEME_MODE]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.DARK.name -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
        UserPreferences(
            currency = currency,
            hideBalances = hideBalances,
            themeMode = themeMode,
            autoCaptureEnabled = prefs[Keys.AUTO_CAPTURE_ENABLED] ?: true,
            autoCaptureReviewBeforeSave = prefs[Keys.AUTO_CAPTURE_REVIEW] ?: false,
            autoCaptureBanksOnly = prefs[Keys.AUTO_CAPTURE_BANKS_ONLY] ?: true,
        )
    }

    suspend fun setCurrency(currency: CurrencyOption) {
        context.userPrefsDataStore.edit { it[Keys.CURRENCY_CODE] = currency.code }
    }

    suspend fun toggleHideBalances(current: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.HIDE_BALANCES] = !current }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.userPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAutoCaptureEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.AUTO_CAPTURE_ENABLED] = enabled }
    }

    suspend fun setAutoCaptureReviewBeforeSave(reviewFirst: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.AUTO_CAPTURE_REVIEW] = reviewFirst }
    }

    suspend fun setAutoCaptureBanksOnly(banksOnly: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.AUTO_CAPTURE_BANKS_ONLY] = banksOnly }
    }
}
