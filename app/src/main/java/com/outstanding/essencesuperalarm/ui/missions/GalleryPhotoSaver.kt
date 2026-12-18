package com.outstanding.essencesuperalarm.ui.missions

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GalleryPhotoSaver {

    const val GALLERY_ALBUM_FOLDER = "EssenceSuperAlarm"

    fun buildFileName(targetObject: String, timestampMillis: Long = System.currentTimeMillis()): String {
        val sanitized = targetObject
            .trim()
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "Object" }
        val formattedTime = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(timestampMillis))
        return "Essence_${sanitized}_$formattedTime.jpg"
    }

    fun buildContentValues(targetObject: String, timestampMillis: Long = System.currentTimeMillis()): ContentValues {
        val fileName = buildFileName(targetObject, timestampMillis)
        return ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/$GALLERY_ALBUM_FOLDER"
            )
        }
    }

    fun captureAndSaveToGallery(
        context: Context,
        imageCapture: ImageCapture,
        targetObject: String,
        onSaved: (Uri?) -> Unit,
        onError: (String) -> Unit
    ) {
        val contentValues = buildContentValues(targetObject)
        val outputOptions = ImageCapture.OutputFileOptions.Builder(
            context.contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        ).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    onSaved(outputFileResults.savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception.localizedMessage ?: "Failed to save photo")
                }
            }
        )
    }
}
