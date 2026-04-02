package com.volio.vn.boom_project.ui.language

import android.os.Parcelable
import com.volio.vn.boom_project.R
import kotlinx.parcelize.Parcelize


object Language {

    const val LANGUAGE_KEY = "LANGUAGE_KEY"

    val languages: ArrayList<LanguageEntity>
        get() {
            return arrayListOf(
                LanguageEntity(
                    R.drawable.flag_united_kingdom,
                    com.example.common.R.string.english,
                    "en"
                ),
                LanguageEntity(
                    R.drawable.flag_spain,
                    com.example.common.R.string.spanish,
                    "es"
                ),
                LanguageEntity(
                    R.drawable.flag_france,
                    com.example.common.R.string.france,
                    "fr"
                ),
                LanguageEntity(
                    R.drawable.flag_south_korea,
                    com.example.common.R.string.korea,
                    "ko"
                ),
                LanguageEntity(
                    R.drawable.flag_india,
                    com.example.common.R.string.hindi,
                    "hi"
                ),
                LanguageEntity(
                    R.drawable.flag_portugal,
                    com.example.common.R.string.portuguese,
                    "pt"
                ),
                LanguageEntity(
                    R.drawable.flag_bangladesh,
                    com.example.common.R.string.bengal,
                    "bn"
                ),
                LanguageEntity(
                    R.drawable.flag_china,
                    com.example.common.R.string.chinese,
                    "zh"
                ),
                LanguageEntity(
                    R.drawable.flag_germany,
                    com.example.common.R.string.german,
                    "de"
                ),
                LanguageEntity(
                    R.drawable.flag_russia,
                    com.example.common.R.string.russia,
                    "ru"
                ),
                LanguageEntity(
                    R.drawable.flag_japan,
                    com.example.common.R.string.japan,
                    "ja"
                ),
                LanguageEntity(
                    R.drawable.flag_saudi_arabia,
                    com.example.common.R.string.arabic,
                    "ar"
                ),
                LanguageEntity(
                    R.drawable.flag_thailand,
                    com.example.common.R.string.thailand,
                    "th"
                ),
                LanguageEntity(
                    R.drawable.flag_vietnam,
                    com.example.common.R.string.vietnamese,
                    "vi"
                ),
                LanguageEntity(
                    R.drawable.flag_iran,
                    com.example.common.R.string.persian,
                    "fa"
                )
            )
        }


    @Suppress("DEPRECATED_ANNOTATION")
    @Parcelize
    data class LanguageEntity(
        val iconRes: Int,
        val language: Int,
        val locale: String,
    ) : Parcelable {
        override fun toString(): String {
            return "LanguageEntity(iconRes=$iconRes, language=$language, locale='$locale')"
        }

        companion object {
            fun default(): LanguageEntity {
                return LanguageEntity(0, 0, "")
            }
        }
    }

}