package com.volio.vn.boom_project.ui.home

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.services.ServiceManager
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.data.models.MediaModel
import com.volio.vn.data.permission.PermissionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val recordController: RecordController,
    val serviceManager: ServiceManager
) : BaseViewModel() {
    val stateCurrent = MutableLiveData(recordController.stateRecord())
}