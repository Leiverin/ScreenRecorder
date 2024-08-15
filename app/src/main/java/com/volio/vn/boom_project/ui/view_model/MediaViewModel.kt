package com.volio.vn.boom_project.ui.view_model

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.services.ServiceManager
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.data.models.MediaModel
import com.volio.vn.data.models.SectionMediaModel
import com.volio.vn.data.permission.PermissionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MediaViewModel @Inject constructor(
    val permissionManager: PermissionManager,
    private val recordController: RecordController,
    val serviceManager: ServiceManager
) : BaseViewModel() {
    val listMedia = MutableLiveData<List<MediaModel>>()
    val videoList = MutableLiveData<List<SectionMediaModel>>()
    val imageList = MutableLiveData<List<SectionMediaModel>>()
    val stateCurrent = MutableLiveData(recordController.stateRecord())
    fun getListMediaHome(context: Context) = CoroutineScope(Dispatchers.IO).launch {
        val list = arrayListOf<MediaModel>()
        FileUtils.getListMediaOfApp(context, MediaModel.IS_ALL) {
            it.forEachIndexed { index, mediaModel ->
                if (index < 9) {
                    list.add(mediaModel)
                }
            }
        }
        withContext(Dispatchers.Main) {
            listMedia.postValue(list)
        }
    }

    fun getListMedia(context: Context, type: Int) = CoroutineScope(Dispatchers.IO).launch {
        val section = arrayListOf<SectionMediaModel>()
        FileUtils.getListMediaOfApp(context, type) {
            it.forEach { mediaModel ->
                if (section.isEmpty() || !section.map { it.name }.contains(mediaModel.getDate())) {
                    section.add(
                        SectionMediaModel(
                            mediaModel.getDate(),
                            mediaModel.getDate(),
                            arrayListOf()
                        )
                    )
                }
            }
            section.forEachIndexed { index, sectionMediaModel ->
                it.forEachIndexed { _, mediaModel ->
                    if (sectionMediaModel.name == mediaModel.getDate()){
                        section[index].mediaList.add(mediaModel)
                    }
                }
            }
        }
        withContext(Dispatchers.Main) {
            if (type == MediaModel.IS_VIDEO) {
                videoList.postValue(section)
            } else {
                imageList.postValue(section)
            }
        }
    }
}