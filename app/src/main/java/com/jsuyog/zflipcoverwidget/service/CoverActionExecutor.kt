package com.jsuyog.zflipcoverwidget.service

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.widget.Toast
import com.jsuyog.zflipcoverwidget.data.GestureAction

object CoverActionExecutor {
    private var torchEnabled = false

    fun executeAction(
        context: Context,
        action: GestureAction,
        targetPackage: String = "",
        displayId: Int? = null,
        onLockScreen: (() -> Boolean)? = null
    ) {
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.LOCK_SCREEN -> {
                val locked = onLockScreen?.invoke() ?: false
                if (!locked) {
                    Toast.makeText(context, "Enable optional Lock Screen Admin in Settings", Toast.LENGTH_SHORT).show()
                }
            }
            GestureAction.ALARM -> openAlarms(context, displayId)
            GestureAction.CAMERA -> openCamera(context, displayId)
            GestureAction.OPEN_APP -> {
                if (targetPackage.isNotBlank()) {
                    launchApp(context, targetPackage, displayId)
                } else {
                    openCamera(context, displayId)
                }
            }
            GestureAction.FLASHLIGHT -> toggleFlashlight(context)
        }
    }

    fun openAlarms(context: Context, displayId: Int? = null) {
        val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startWithDisplay(context, intent, displayId)
    }

    fun openCamera(context: Context, displayId: Int? = null) {
        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startWithDisplay(context, intent, displayId)
    }

    fun launchApp(context: Context, packageName: String, displayId: Int? = null) {
        if (packageName.isBlank()) {
            openCamera(context, displayId)
            return
        }
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (intent != null) {
            startWithDisplay(context, intent, displayId)
        } else {
            Toast.makeText(context, "App not found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startWithDisplay(context: Context, intent: Intent, displayId: Int?) {
        runCatching {
            val opts = if (displayId != null && displayId > 0) {
                ActivityOptions.makeBasic().apply {
                    launchDisplayId = displayId
                }.toBundle()
            } else null
            context.startActivity(intent, opts)
        }.onFailure {
            runCatching { context.startActivity(intent) }
        }
    }

    fun toggleFlashlight(context: Context) {
        if (!torchEnabled) {
            FlashlightConfirmActivity.show(context)
        } else {
            setFlashlight(context, false)
        }
    }

    fun setFlashlight(context: Context, enable: Boolean) {
        runCatching {
            val cm = context.getSystemService(CameraManager::class.java) ?: return
            val camId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return
            torchEnabled = enable
            cm.setTorchMode(camId, enable)
        }.onFailure {
            Toast.makeText(context, "Flashlight unavailable", Toast.LENGTH_SHORT).show()
        }
    }
}
