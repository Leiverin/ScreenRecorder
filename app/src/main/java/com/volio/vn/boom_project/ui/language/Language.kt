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
                    R.string.english,
                    "en"
                ),
                LanguageEntity(
                    R.drawable.flag_spain,
                    R.string.spanish,
                    "es"
                ),
                LanguageEntity(
                    R.drawable.flag_france,
                    R.string.france,
                    "fr"
                ),
                LanguageEntity(
                    R.drawable.flag_south_korea,
                    R.string.korea,
                    "ko"
                ),
                LanguageEntity(
                    R.drawable.flag_india,
                    R.string.hindi,
                    "hi"
                ),
                LanguageEntity(
                    R.drawable.flag_portugal,
                    R.string.portuguese,
                    "pt"
                ),
                LanguageEntity(
                    R.drawable.flag_bangladesh,
                    R.string.bengal,
                    "bn"
                ),
                LanguageEntity(
                    R.drawable.flag_china,
                    R.string.chinese,
                    "zh"
                ),
                LanguageEntity(
                    R.drawable.flag_germany,
                    R.string.german,
                    "de"
                ),
                LanguageEntity(
                    R.drawable.flag_russia,
                    R.string.russia,
                    "ru"
                ),
                LanguageEntity(
                    R.drawable.flag_japan,
                    R.string.japan,
                    "ja"
                ),
                LanguageEntity(
                    R.drawable.flag_saudi_arabia,
                    R.string.arabic,
                    "ar"
                ),
                LanguageEntity(
                    R.drawable.flag_thailand,
                    R.string.thailand,
                    "th"
                ),
                LanguageEntity(
                    R.drawable.flag_vietnam,
                    R.string.vietnamese,
                    "vi"
                ),
                LanguageEntity(
                    R.drawable.flag_iran,
                    R.string.persian,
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