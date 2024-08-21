package com.volio.vn.boom_project.ui.media.images.image_edit

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.draw.model.TypeDraw
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ImageEditViewModel @Inject constructor() : BaseViewModel() {
    val currentTypeDraw = MutableLiveData(TypeDraw.PENCIL)
    fun isDrawColor():Boolean{
        return currentTypeDraw.value == TypeDraw.COLOR
    }
    fun isDrawPencil():Boolean{
        return currentTypeDraw.value == TypeDraw.PENCIL
    }
    fun isDrawBrush():Boolean{
        return currentTypeDraw.value == TypeDraw.BRUSH
    }
    fun isDrawEraser():Boolean{
        return currentTypeDraw.value == TypeDraw.ERASER
    }
    fun isDrawText():Boolean{
        return currentTypeDraw.value == TypeDraw.TEXT
    }

}