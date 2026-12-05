package com.example.i18n

enum class AppLanguage(val code: String, val nativeLabel: String, val aiPromptName: String) {
    OM("om", "Afaan Oromoo", "Afaan Oromoo"),
    EN("en", "English", "English"),
    AM("am", "አማርኛ", "Amharic");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class AppThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: DARK
    }
}
