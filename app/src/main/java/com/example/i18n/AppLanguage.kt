package com.example.i18n

import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val layoutDirection: LayoutDirection,
    val ttsLocaleTag: String
) {
    AR("ar", "العربية", LayoutDirection.Rtl, "ar"),
    EN("en", "English", LayoutDirection.Ltr, "en-US"),
    FA("fa", "فارسی", LayoutDirection.Rtl, "fa-IR");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}
