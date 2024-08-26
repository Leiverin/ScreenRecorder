package com.volio.vn.data.permission

interface PermissionController {

    fun hasNotification(): Boolean

    fun hasWriteStoragePermission(): Boolean

    fun hasReadStoragePermission(): Boolean

}