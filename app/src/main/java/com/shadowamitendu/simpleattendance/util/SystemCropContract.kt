package com.shadowamitendu.simpleattendance.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

data class SystemCropInput(
    val sourceUri: Uri
)

class SystemCropContract : ActivityResultContract<SystemCropInput, String?>() {
    private var outputPath: String? = null

    override fun createIntent(context: Context, input: SystemCropInput): Intent {
        val outputFile = File(context.filesDir, "profile_${UUID.randomUUID()}.jpg")
        outputPath = outputFile.absolutePath

        val outputUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outputFile
        )

        val srcUri = if (input.sourceUri.scheme == null || input.sourceUri.scheme == "file") {
            val path = input.sourceUri.path ?: input.sourceUri.toString()
            val file = File(path)
            if (file.exists()) {
                try {
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                } catch (e: Throwable) {
                    input.sourceUri
                }
            } else {
                input.sourceUri
            }
        } else {
            input.sourceUri
        }

        val intent = Intent("com.android.camera.action.CROP").apply {
            setDataAndType(srcUri, "image/*")
            putExtra("crop", "true")
            putExtra("aspectX", 1)
            putExtra("aspectY", 1)
            putExtra("outputX", 512)
            putExtra("outputY", 512)
            putExtra("scale", true)
            putExtra("scaleUpIfNeeded", true)
            putExtra("circleCrop", "true")
            putExtra("return-data", false)
            putExtra(MediaStore.EXTRA_OUTPUT, outputUri)
            putExtra("outputFormat", Bitmap.CompressFormat.JPEG.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }

        try {
            val resInfoList = context.packageManager.queryIntentActivities(intent, 0)
            for (resolveInfo in resInfoList) {
                val packageName = resolveInfo.activityInfo.packageName
                context.grantUriPermission(packageName, srcUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                context.grantUriPermission(
                    packageName,
                    outputUri,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }

        return intent
    }

    override fun parseResult(resultCode: Int, intent: Intent?): String? {
        return if (resultCode == Activity.RESULT_OK) {
            outputPath
        } else {
            null
        }
    }
}
