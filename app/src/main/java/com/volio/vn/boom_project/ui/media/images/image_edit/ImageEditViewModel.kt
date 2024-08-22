package com.volio.vn.boom_project.ui.media.images.image_edit

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.TypeDraw
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.data.permission.PermissionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ImageEditViewModel @Inject constructor(
    val permissionManager: PermissionManager
) : BaseViewModel() {
    val typeDraw = MutableLiveData(TypeDraw.NONE)
    var brushSize: MutableLiveData<Float> = MutableLiveData(MMKVUtils.brushSize)
    var penSize: MutableLiveData<Float> = MutableLiveData(MMKVUtils.penOpacitySize)
    var eraserSize: MutableLiveData<Float> = MutableLiveData(MMKVUtils.eraserSize)
    var color: MutableLiveData<Int> = MutableLiveData(MMKVUtils.currentColor)
    fun changeType(typeDraw: TypeDraw) {
        if (this.typeDraw.value == typeDraw) {
            this.typeDraw.postValue(TypeDraw.NONE)
        } else {
            this.typeDraw.postValue(typeDraw)
        }
    }
}