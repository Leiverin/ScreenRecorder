package com.volio.vn.boom_project.utils.dialog.text

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.volio.model.TypeStyleText
import javax.inject.Inject

class TextDialogViewModel @Inject constructor() : ViewModel() {
    val typeStyleText = MutableLiveData(TypeStyleText.NORMAL)

}