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
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setPreventDoubleClick
import java.util.Locale

class LanguageFragment : BaseFragment<FragmentLanguageBinding, LanguageNavigation>() {

    val viewModel: LanguageViewModel by viewModels()

    var currentLang: Language.LanguageEntity = Language.languages[0]

    override val navigation = LanguageNavigation(this)

    override fun getLayoutId() = R.layout.fragment_language

    override fun initListener() {
        binding.ivSelect.setPreventDoubleClick {
            if (currentLang.locale.isNotEmpty()){
                setLanguage()
            }
        }
        binding.btnBack.setPreventDoubleClick {
            navigation.popBackStack()
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        if (MMKVUtils.firstOpen){
            isUseBackPress = false
        }
        currentLang = MMKV.defaultMMKV().decodeParcelable(
            Language.LANGUAGE_KEY,
            Language.LanguageEntity::class.java,
            Language.languages[0]
        )!!
        if (!MMKVUtils.firstOpen){
            binding.btnBack.beVisible()
        }
        initEpoxy()
        loadNative(binding.layoutAds, "ADMOB_Native_Language", R.layout.layout_native_large, screenName())
    }

    private fun initEpoxy() {
        binding.ervLanguage.withModels {
            Language.languages.forEach { languauge ->
                itemLanguage {
                    id(languauge.locale)
                    isChecked(currentLang.locale == languauge.locale)
                    isDefault(languauge.locale == "en")
                    language(languauge.language)
                    iconRes(languauge.iconRes)
                    onClick(View.OnClickListener {
                        currentLang = languauge
                        binding.ervLanguage.requestModelBuild()
                    })
                }
            }
        }
    }

    private fun setLanguage() {
        MMKV.defaultMMKV().encode(Language.LANGUAGE_KEY, currentLang)
        try {
            MultiLanguages.setAppLanguage(context, Locale(currentLang.locale))
        } catch (_: java.lang.Exception) {
        }
        if (MMKVUtils.firstOpen) {
            navigation.navToOnboard()
        } else {
            navigation.popBackStack()
        }
    }
    override fun screenName(): String = ScreenTracking.screenLanguage

}
