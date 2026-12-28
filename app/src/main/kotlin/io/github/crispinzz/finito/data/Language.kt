package io.github.crispinzz.finito.data

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** Each name is written in its own language, so it can be found by whoever needs it. */
enum class Language(val tag: String, val label: String) {
    Portuguese("pt-BR", "Português"),
    English("en-US", "English"),
    Spanish("es-ES", "Español");

    companion object {
        /** The saved language, or the phone's when it is one of ours. Anything else falls back to English. */
        fun current(context: Context): Language {
            val saved = prefs(context).getString(KEY, null)
            return entries.firstOrNull { it.tag == saved }
                ?: entries.firstOrNull { it.tag.take(2) == Locale.getDefault().language }
                ?: English
        }

        fun save(context: Context, language: Language) = prefs(context).edit().putString(KEY, language.tag).apply()

        /** The same context, speaking the chosen language. */
        fun wrap(context: Context): Context {
            val config = Configuration(context.resources.configuration)
            config.setLocale(Locale.forLanguageTag(current(context).tag))
            return context.createConfigurationContext(config)
        }

        private fun prefs(context: Context) = context.getSharedPreferences("language", Context.MODE_PRIVATE)
        private const val KEY = "tag"
    }
}
