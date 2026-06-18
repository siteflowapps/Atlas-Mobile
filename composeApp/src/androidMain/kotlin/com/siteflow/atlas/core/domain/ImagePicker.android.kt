// androidMain
package com.siteflow.atlas.core.domain

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.io.File

actual class ImagePicker {

    private lateinit var activity: ComponentActivity

    private var onImagePicked: ((String) -> Unit)? = null
    private var onPermissionDenied: (() -> Unit)? = null
    private lateinit var photoFile: File

    private lateinit var cameraPermissionLauncher: ActivityResultLauncher<String>
    private lateinit var cameraLauncher: ActivityResultLauncher<Uri>
    private lateinit var galleryLauncher: ActivityResultLauncher<String>

    fun bind(activity: ComponentActivity) {
        this.activity = activity

        cameraPermissionLauncher =
            activity.registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) launchCamera()
                else onPermissionDenied?.invoke()
            }

        cameraLauncher =
            activity.registerForActivityResult(
                ActivityResultContracts.TakePicture()
            ) { success ->
                if (success) onImagePicked?.invoke(photoFile.absolutePath)
            }

        galleryLauncher =
            activity.registerForActivityResult(
                ActivityResultContracts.GetContent()
            ) { uri ->
                uri?.let {
                    onImagePicked?.invoke(copyUriToCache(it))
                }
            }
    }

    actual fun openCamera(
        onImagePicked: (String) -> Unit,
        onPermissionDenied: () -> Unit
    ) {
        this.onImagePicked = onImagePicked
        this.onPermissionDenied = onPermissionDenied

        val hasPermission =
            ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) launchCamera()
        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    actual fun openGallery(onImagePicked: (String) -> Unit) {
        this.onImagePicked = onImagePicked
        galleryLauncher.launch("image/*")
    }

    private fun launchCamera() {
        photoFile = createTempImageFile()
        val uri = FileProviderUtil.getUri(activity, photoFile)
        cameraLauncher.launch(uri)
    }

    private fun createTempImageFile(): File {
        val dir = File(activity.cacheDir, "images").apply { mkdirs() }
        return File.createTempFile("camera_", ".jpg", dir)
    }

    private fun copyUriToCache(uri: Uri): String {
        val file = createTempImageFile()
        activity.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        return file.absolutePath
    }
}
