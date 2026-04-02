/**
 * @author Boom Team
 * Created 11/12/2024 at 10:18 AM
 */

package com.volio.vn.boom_project.ui.favourite

import android.widget.CompoundButton
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentFavouriteBinding
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.boom_project.utils.tracking.Tracking
import com.volio.vn.common.utils.setPreventDoubleClick

class FavouriteFragment : BaseFragment<FragmentFavouriteBinding, FavouriteNavigation>() {

    val viewModel: FavouriteViewModel by viewModels()

    private val listSelected = mutableListOf<Int>()

    override val navigation = FavouriteNavigation(this)

    override fun getLayoutId() = R.layout.fragment_favourite


    override fun observersData() {

    }

    override fun onViewReady() {
        MMKVUtils.currentScreen = Constants.FAVOURITE_SCREEN
        binding.cbxVideoHD.setOnCheckedChangeListener { button, b ->
            handleWhenCheckedChange(button, b)
        }
        binding.cbxGameHighlight.setOnCheckedChangeListener { button, b ->
            handleWhenCheckedChange(button, b)
        }
        binding.cbxScreenshot.setOnCheckedChangeListener { button, b ->
            handleWhenCheckedChange(button, b)
        }
    }

    override fun initListener() {
        binding.btnStartNow.setPreventDoubleClick {
            if (binding.btnStartNow.alpha == 1f){
                Tracking.logParams("hit_17_1"){
                    param("favourite_options", listSelected.joinToString(", "))
                }
                navigation.navToHome()
            }else{
                context?.toast(getString(com.example.common.R.string.please_select_your_favourite_recording))
            }
        }
    }

    private fun handleWhenCheckedChange(button: CompoundButton, b: Boolean){
        if (b) listSelected.add(button.id) else listSelected.remove(button.id)
        binding.btnStartNow.alpha = if (listSelected.isNotEmpty()) 1f else 0.5f
    }

    override fun screenName(): String = ScreenTracking.screenFavourite

}