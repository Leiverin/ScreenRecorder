package com.volio.vn.boom_project.ui.home

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.engine.services.ServiceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val recordController: RecordController,
    val serviceManager: ServiceManager
): BaseViewModel() {

    val stateCurrent = MutableLiveData(recordController.stateRecord())

}