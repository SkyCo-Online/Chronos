package chronos.skyco.online.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import chronos.skyco.online.ui.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.chronosPreferences by preferencesDataStore(name = "chronos_preferences")
private val languageKey = stringPreferencesKey("language")

object LanguagePreferences {
    fun observe(context: Context): Flow<AppLanguage> =
        context.chronosPreferences.data.map { preferences ->
            AppLanguage.fromStorage(preferences[languageKey])
        }

    suspend fun save(context: Context, language: AppLanguage) {
        context.chronosPreferences.edit { preferences ->
            preferences[languageKey] = language.storageValue
        }
    }
}
