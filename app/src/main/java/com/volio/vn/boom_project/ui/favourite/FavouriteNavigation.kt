package com.volio.vn.boom_project.ui.favourite

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.utils.tracking.ScreenTracking

class FavouriteNavigation(val fragment: FavouriteFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }

    fun navToHome(){
        showInter(nextScreen = ScreenTracking.screenHome){
            val directions = FavouriteFragmentDirections.actionFavouriteFragmentToHomeFragment()
            navigateTo(R.id.favouriteFragment, directions)
        }
    }

}