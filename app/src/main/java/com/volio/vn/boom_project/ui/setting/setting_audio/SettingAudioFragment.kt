package com.volio.vn.boom_project.ui.setting.setting_audio

import android.graphics.Color
import android.util.Log
import androidx.core.view.ViewCompat
import androidx.fragment.app.viewModels
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import com.airbnb.epoxy.EpoxyController
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSettingAudioBinding
import com.volio.vn.boom_project.itemViewpager
import com.volio.vn.common.utils.setBackPressListener
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.abs

@AndroidEntryPoint
class SettingAudioFragment : BaseFragment<FragmentSettingAudioBinding, SettingAudioNavigation>() {

    val viewModel: SettingAudioViewModel by viewModels()

    override val navigation = SettingAudioNavigation(this)

    override fun getLayoutId() = R.layout.fragment_setting_audio


    override fun observersData() {

    }

    override fun onViewReady() {
        initEvents()
    }

    private fun initEvents() {
        setBackPressListener(binding.btnBack) {
            navigation.popBackStack()
        }
    }

    private val controller = object : EpoxyController(){
        override fun buildModels() {
            colors.forEachIndexed { index, i ->
                itemViewpager {
                    id(index)
                    color(i)
                }
            }
        }
    }

    private val colors = arrayListOf(
        Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.GRAY, Color.BLUE
    )

    override fun screenName(): String = ""

    companion object{
        private const val DEFAULT_TRANSLATION_X = .0f
        private const val DEFAULT_TRANSLATION_FACTOR = 1.2f

        private const val SCALE_FACTOR = .14f
        private const val DEFAULT_SCALE = 1f

        private const val ALPHA_FACTOR = .3f
        private const val DEFAULT_ALPHA = 1f

    }

}


