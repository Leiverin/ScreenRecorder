package com.volio.vn.boom_project.ui.splash

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.engine.overlay.OverlayController
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.services.ServiceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val recordController: RecordController,
    private val overlayManager: OverlayController,
    val serviceManager: ServiceManager
) : BaseViewModel() {

    val loading = MutableLiveData(false)

}