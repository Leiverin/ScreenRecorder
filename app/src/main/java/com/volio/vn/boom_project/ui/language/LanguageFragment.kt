package com.volio.vn.boom_project.ui.language

import android.view.View
import androidx.fragment.app.viewModels
import com.hjq.language.MultiLanguages
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentLanguageBinding
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.itemLanguage
import com.volio.vn.boom_project.ui.language_second.LanguageViewModel
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setPreventDoubleClick
import java.util.Locale

class LanguageFragment : BaseFragment<FragmentLanguageBinding, LanguageNavigation>() {

    val viewModel: LanguageViewModel by viewModels()

    var currentLang: Language.LanguageEntity? = null
    var isReloadNative = false

    override val navigation = LanguageNavigation(this)

    override fun getLayoutId() = R.layout.fragment_language

    override fun initListener() {
        MMKVUtils.currentScreen = Constants.LANGUAGE_SCREEN
        binding.ivSelect.setPreventDoubleClick {
            currentLang?.let {
                if (it.locale.isNotEmpty()) {
                    setLanguage()
                }
            }
        }
        binding.btnBack.setPreventDoubleClick {
            navigation.popBackStack()
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        if (MMKVUtils.firstOpen) {
            isUseBackPress = false
        } else {
            binding.btnBack.beVisible()
            currentLang = MMKV.defaultMMKV().decodeParcelable(
                Language.LANGUAGE_KEY,
                Language.LanguageEntity::class.java,
                Language.languages[0]
            )!!
            binding.ivSelect.loadImage(drawableRes = R.drawable.ic_done)
        }
        initEpoxy()
        loadNative(
            binding.layoutAds,
            "ADMOB_Native_Language",
            R.layout.layout_native_large,
            screenName()
        )
    }

    private fun initEpoxy() {
        binding.ervLanguage.withModels {
            Language.languages.forEach { languauge ->
                itemLanguage {
                    id(languauge.locale)
                    isChecked(currentLang?.locale == languauge.locale)
                    isDefault(false)
                    language(languauge.language)
                    iconRes(languauge.iconRes)
                    onClick(View.OnClickListener {
                        currentLang = languauge
                        binding.ervLanguage.requestModelBuild()
                        binding.ivSelect.loadImage(drawableRes = R.drawable.ic_done)
                        if (!isReloadNative) {
                            isReloadNative = true
                            loadNative(
                                binding.layoutAds,
                                "ADMOB_Native_Language-request",
                                R.layout.layout_native_large,
                                screenName()
                            )
                        }
                    })
                }
            }
        }
    }

    private fun setLanguage() {
        MMKV.defaultMMKV().encode(Language.LANGUAGE_KEY, currentLang)
        try {
            MultiLanguages.setAppLanguage(context, currentLang?.locale?.let { Locale(it) })
        } catch (_: java.lang.Exception) {
        }
        if (MMKVUtils.firstOpen) {
            navigation.navToOnboardingChristmas()
        } else {
            navigation.popBackStack()
        }
    }

    override fun screenName(): String = ScreenTracking.screenLanguage

}
