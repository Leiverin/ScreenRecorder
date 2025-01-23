package com.volio.vn.boom_project.ui.language_second

import android.graphics.Color
import android.view.View
import androidx.fragment.app.viewModels
import com.hjq.language.MultiLanguages
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentLanguageSecondBinding
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.itemLanguage
import com.volio.vn.boom_project.ui.gone
import com.volio.vn.boom_project.ui.language.Language
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.isNetworkAvailable
import com.volio.vn.common.utils.setPreventDoubleClick
import java.util.Locale

class LanguageSecondFragment : BaseFragment<FragmentLanguageSecondBinding, LanguageSecondNavigation>() {

    val viewModel: LanguageViewModel by viewModels()

    var currentLang: Language.LanguageEntity? = null

    override val navigation = LanguageSecondNavigation(this)

    override fun getLayoutId() = R.layout.fragment_language_second

    override fun initListener() {
        MMKVUtils.currentScreen = Constants.LANGUAGE_SCREEN
        binding.btnNext.setPreventDoubleClick {
            if (currentLang == null){
                context?.toast(getString(R.string.please_select_your_language))
            }else{
                if (currentLang?.locale?.isNotEmpty() == true) {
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
        binding.tvTitle.isSelected = true
        if (MMKVUtils.firstOpen) {
            isUseBackPress = false
        } else {
            binding.btnBack.beVisible()
            currentLang = MMKV.defaultMMKV().decodeParcelable(
                Language.LANGUAGE_KEY,
                Language.LanguageEntity::class.java,
                null
            )
            if (currentLang != null){
                binding.btnNext.setBackgroundResource(R.drawable.bg_btn_done_language_selected)
                binding.btnNext.setTextColor(Color.WHITE)
            }
        }
        initEpoxy()
        loadAds()
    }

    private fun loadAds() {
        if (context?.isNetworkAvailable() == true){
            binding.viewAdsBottom.visible(true)
            loadNative(binding.layoutAds, "ADMOB_Native_Language", R.layout.layout_native_large, screenName())
            loadNative(binding.layoutAdsSecond, "ADMOB_Native_Language-request", R.layout.layout_native_large, screenName())
        }else{
            binding.viewAdsBottom.visible(false)
        }
    }

    private fun initEpoxy() {
        val defaultText = context?.getString(R.string.default_lang) ?: "Default"
        binding.ervLanguage.withModels {
            Language.languages.forEach { language ->
                itemLanguage {
                    id(language.locale)
                    isChecked(currentLang?.locale == language.locale)
                    isDefault(language.locale == "en")
                    language(language.language)
                    iconRes(language.iconRes)
                    defaultText(defaultText)
                    onClick(View.OnClickListener {
                        currentLang = language
                        binding.btnNext.setBackgroundResource(R.drawable.bg_btn_done_language_selected)
                        binding.btnNext.setTextColor(Color.WHITE)
                        binding.ervLanguage.requestModelBuild()
                        if (context?.isNetworkAvailable() == true){
                            binding.layoutAdsSecond.visible(true)
                            binding.layoutAds.gone(true)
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
