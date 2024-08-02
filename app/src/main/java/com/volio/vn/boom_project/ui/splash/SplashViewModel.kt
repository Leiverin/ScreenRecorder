package com.volio.vn.boom_project.ui.splash

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.services.ServiceManager
import com.volio.vn.data.repositories.dummy.DummyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val recordController: RecordController,
    val serviceManager: ServiceManager
) : BaseViewModel() {

    val loading = MutableLiveData(false)
    val stateCurrent = MutableLiveData(recordController.stateRecord())

}