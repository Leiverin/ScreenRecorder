package com.volio.vn.boom_project.ui.policy

import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.policy.PolicyFragment

class PolicyNavigation(val fragment: PolicyFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}