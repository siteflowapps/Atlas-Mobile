package com.siteflow.atlas.core.domain

// commonMain
// commonMain
expect class ImagePicker {
    fun openCamera(
        onImagePicked: (String) -> Unit,
        onPermissionDenied: () -> Unit
    )

    fun openGallery(
        onImagePicked: (String) -> Unit
    )
}
