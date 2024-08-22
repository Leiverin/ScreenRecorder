package com.volio.vn.boom_project.ui.language

import android.view.View
import androidx.fragment.app.viewModels
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentLanguageBinding
import com.volio.vn.boom_project.itemLanguage
import com.volio.vn.common.utils.setPreventDoubleClick

class LanguageFragment : BaseFragment<FragmentLanguageBinding, LanguageNavigation>() {

    val viewModel: LanguageViewModel by viewModels()

    var currentLang: Language.LanguageEntity = Language.languages[0]
    override val navigation = LanguageNavigation(this)

    override fun getLayoutId() = R.layout.fragment_language
    override fun initListener() {
        binding.ivSelect.setPreventDoubleClick {
            navigation.navToOnboard()
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        currentLang = MMKV.defaultMMKV().decodeParcelable(
            Language.LANGUAGE_KEY,
            Language.LanguageEntity::class.java,
            Language.languages[0]
        )!!
        initEpoxy()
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

    override fun screenName(): String = ""

}
