package xyz.mr_mati.samp.launcher.util

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import java.util.Locale

data class LanguageOption(
    val code: String,
    val displayName: String,
    val englishName: String,
    val flagEmoji: String
)

object LanguageManager {

    @JvmField
    val SUPPORTED_LANGUAGES = listOf(
        LanguageOption("fa", "فارسی (ایران)", "Persian (Iran)", "🇮🇷"),
        LanguageOption("prs", "فارسی / دری (افغانستان)", "Dari (Afghanistan)", "🇦🇫"),
        LanguageOption("en", "English", "English", "🇺🇸"),
        LanguageOption("tr", "Türkçe", "Turkish", "🇹🇷"),
        LanguageOption("es", "Español", "Spanish", "🇪🇸"),
        LanguageOption("de", "Deutsch", "German", "🇩🇪"),
        LanguageOption("pt", "Português (Brasil)", "Portuguese", "🇧🇷"),
        LanguageOption("ar", "العربية", "Arabic", "🇸🇦"),
        LanguageOption("ru", "Русский", "Russian", "🇷🇺"),
        LanguageOption("uk", "Українська", "Ukrainian", "🇺🇦"),
        LanguageOption("ro", "Română", "Romanian", "🇷🇴"),
        LanguageOption("pl", "Polski", "Polish", "🇵🇱"),
        LanguageOption("id", "Bahasa Indonesia", "Indonesian", "🇮🇩"),
        LanguageOption("zh", "中文 (简体)", "Chinese", "🇨🇳"),
        LanguageOption("ko", "한국어", "Korean", "🇰🇷")
    )

    private const val KEY_LANGUAGE = "SELECTED_LANGUAGE"

    @JvmStatic
    fun getSavedLanguage(context: Context): String? {
        val pref = SharedPreferenceCore()
        val lang = pref.getString(context, KEY_LANGUAGE)
        return if (lang.isNullOrEmpty()) null else lang
    }

    @JvmStatic
    fun setLanguage(context: Context, languageCode: String): Context {
        val pref = SharedPreferenceCore()
        pref.setString(context, KEY_LANGUAGE, languageCode)
        return applyLanguage(context, languageCode)
    }

    @JvmStatic
    fun applyLanguage(context: Context, languageCode: String? = null): Context {
        val lang = languageCode ?: getSavedLanguage(context) ?: "fa"

        val locale = when (lang) {
            "prs" -> Locale("fa", "AF")
            "pt" -> Locale("pt", "BR")
            "zh" -> Locale("zh", "CN")
            else -> Locale(lang)
        }

        Locale.setDefault(locale)

        val resources: Resources = context.resources
        val config = Configuration(resources.configuration)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale)
            val localeList = LocaleList(locale)
            LocaleList.setDefault(localeList)
            config.setLocales(localeList)
            return context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
            @Suppress("DEPRECATION")
            resources.updateConfiguration(config, resources.displayMetrics)
            return context
        }
    }
}
