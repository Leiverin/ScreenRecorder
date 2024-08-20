package com.volio.vn.boom_project.ui.tutorial

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentTutorialBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TutorialFragment : BaseFragment<FragmentTutorialBinding, TutorialNavigation>() {

    val viewModel: TutorialViewModel by viewModels()

    override val navigation = TutorialNavigation(this)

    override fun getLayoutId() = R.layout.fragment_tutorial


    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
