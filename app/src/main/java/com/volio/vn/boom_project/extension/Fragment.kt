package com.volio.vn.boom_project.extension

import android.Manifest
import android.os.Build
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.fragment.findNavController
import com.github.florent37.runtimepermission.PermissionResult
import com.github.florent37.runtimepermission.RuntimePermission
import com.github.florent37.runtimepermission.kotlin.KotlinRuntimePermission
import com.github.florent37.runtimepermission.kotlin.askPermission

fun Fragment.askPermissions(pers: List<String>, onGranted: (Boolean) -> Unit) {
    if (pers.isEmpty()) return
    val kotlinRuntimePermission =
        askPermission(pers) {
            if (it.isAccepted) onGranted(true)
        }
    kotlinRuntimePermission.onDeclined {
        onGranted(false)
    }
}

fun Fragment.askPermission(
    pers: List<String>,
    acceptedBlock: (PermissionResult) -> Unit
): KotlinRuntimePermission {
    return KotlinRuntimePermission(
        RuntimePermission.askPermission(activity)
            .request(pers)
            .onAccepted(acceptedBlock)
    )
}

fun Fragment.askReadStoragePermission(onResult: (PermissionResult) -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        askPermission(Manifest.permission.READ_MEDIA_IMAGES) {
            onResult(it)
        }
    } else {
        askPermission(Manifest.permission.READ_EXTERNAL_STORAGE) {
            onResult(it)
        }
    }
}


fun Fragment.askPermission(permission: String, onSuccess: (Boolean) -> Unit) {
    askPermission(permission) {
        if (context?.hasPermission(arrayOf(permission)) == true) {
            onSuccess.invoke(true)
        } else {
            onSuccess.invoke(false)
        }
    }
}

fun Fragment.askWriteStoragePermission(onResult: (PermissionResult) -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        askPermission(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO) {
            onResult(it)
        }
    } else {
        askPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) {
            onResult(it)
        }
    }
}

fun Fragment.safeCall(onCall: () -> Unit) {
    lifecycle.addObserver(object : LifecycleEventObserver {
        override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
            if (event == Lifecycle.Event.ON_RESUME) {
                onCall.invoke()
                lifecycle.removeObserver(this)
            }
            if (event == Lifecycle.Event.ON_DESTROY) {
                lifecycle.removeObserver(this)
            }
        }
    })
}


fun <T> Fragment.getNavigationResult(key: String = "result") =
    findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<T>(key)

fun <T> Fragment.setNavigationResult(result: T, key: String = "result") {
    findNavController().previousBackStackEntry?.savedStateHandle?.set(key, result)
}

fun Fragment.runInAppResume(onActon: () -> Unit) {
    lifecycle.addObserver(object : LifecycleEventObserver {
        override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
            if (event == Lifecycle.Event.ON_RESUME) {
                lifecycle.removeObserver(this)
                onActon.invoke()
            }
        }
    })
}