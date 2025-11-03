package id.antasari.p5datasave_230104040214.data.prefs

import android.content.Context
import android.content.SharedPreferences

class PreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("keva_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_NAME = "name"
        private const val KEY_NIM = "nim"
        private const val KEY_REMEMBER = "remember"
        private const val KEY_DARK_MODE = "dark_mode"
    }

    fun saveName(name: String) {
        prefs.edit().putString(KEY_NAME, name).apply()
    }

    fun getName(): String {
        return prefs.getString(KEY_NAME, "") ?: ""
    }

    fun saveNim(nim: String) {
        prefs.edit().putString(KEY_NIM, nim).apply()
    }

    fun getNim(): String {
        return prefs.getString(KEY_NIM, "") ?: ""
    }

    fun saveRemember(remember: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBER, remember).apply()
    }

    fun getRemember(): Boolean {
        return prefs.getBoolean(KEY_REMEMBER, false)
    }

    fun saveDarkMode(darkMode: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, darkMode).apply()
    }

    fun getDarkMode(): Boolean {
        return prefs.getBoolean(KEY_DARK_MODE, false)
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}