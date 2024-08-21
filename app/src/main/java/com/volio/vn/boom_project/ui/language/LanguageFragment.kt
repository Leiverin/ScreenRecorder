package com.volio.vn.boom_project.ui.language

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentLanguageBinding
import com.volio.vn.common.utils.setPreventDoubleClick

class LanguageFragment : BaseFragment<FragmentLanguageBinding, LanguageNavigation>() {

    val viewModel: LanguageViewModel by viewModels()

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

    }

    override fun screenName(): String = ""

}
