package com.volio.vn.boom_project.ui.editVideo

import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class EditVideoNavigation(val fragment: EditVideoFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}