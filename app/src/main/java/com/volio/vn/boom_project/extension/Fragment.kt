package com.volio.vn.boom_project.extension

import androidx.fragment.app.Fragment
import com.github.florent37.runtimepermission.PermissionResult
import com.github.florent37.runtimepermission.RuntimePermission
import com.github.florent37.runtimepermission.kotlin.KotlinRuntimePermission

fun Fragment.askPermissions(pers: List<String>, onGranted:(Boolean)->Unit){
    if (pers.isEmpty()) return
    val kotlinRuntimePermission =
        askPermission(pers){
            if (it.isAccepted) onGranted(true)
        }
    kotlinRuntimePermission.onDeclined {
        onGranted(false)
    }
}

fun Fragment.askPermission(pers: List<String>, acceptedBlock: (PermissionResult) -> Unit): KotlinRuntimePermission {
    return KotlinRuntimePermission(
        RuntimePermission.askPermission(activity)
        .request(pers)
        .onAccepted(acceptedBlock))
}
