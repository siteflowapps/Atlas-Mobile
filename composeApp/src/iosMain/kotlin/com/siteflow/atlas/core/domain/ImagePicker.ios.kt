package com.siteflow.atlas.core.domain

import platform.AVFoundation.*
import platform.Foundation.*
import platform.UIKit.*
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import kotlinx.cinterop.ExperimentalForeignApi

actual class ImagePicker {

    private var onImagePicked: ((String) -> Unit)? = null
    private var onPermissionDenied: (() -> Unit)? = null

    actual fun openCamera(
        onImagePicked: (String) -> Unit,
        onPermissionDenied: () -> Unit
    ) {
        this.onImagePicked = onImagePicked
        this.onPermissionDenied = onPermissionDenied

        val status = AVCaptureDevice.authorizationStatusForMediaType(
            AVMediaTypeVideo
        )

        when (status) {
            AVAuthorizationStatusAuthorized -> {
                presentPicker(
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                )
            }

            AVAuthorizationStatusNotDetermined -> {
                AVCaptureDevice.requestAccessForMediaType(
                    AVMediaTypeVideo
                ) { granted ->
                    if (granted) {
                        dispatch_async(dispatch_get_main_queue()) {
                            presentPicker(
                                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                            )
                        }
                    } else {
                        onPermissionDenied()
                    }
                }
            }

            AVAuthorizationStatusDenied,
            AVAuthorizationStatusRestricted -> {
                onPermissionDenied()
            }

            else -> {
                onPermissionDenied()
            }
        }
    }

    actual fun openGallery(
        onImagePicked: (String) -> Unit
    ) {
        this.onImagePicked = onImagePicked
        presentPicker(
            UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
        )
    }

    // ------------------------------------------------------

    private fun presentPicker(
        sourceType: UIImagePickerControllerSourceType
    ) {
        val picker = UIImagePickerController().apply {
            this.sourceType = sourceType
            this.delegate = PickerDelegate()
        }

        getTopViewController()
            ?.presentViewController(picker, true, null)
    }

    private inner class PickerDelegate :
        NSObject(),
        UIImagePickerControllerDelegateProtocol,
        UINavigationControllerDelegateProtocol {

        override fun imagePickerController(
            picker: UIImagePickerController,
            didFinishPickingMediaWithInfo: Map<Any?, *>
        ) {
            val image =
                didFinishPickingMediaWithInfo[
                    UIImagePickerControllerOriginalImage
                ] as? UIImage

            if (image != null) {
                val path = saveImage(image)
                onImagePicked?.invoke(path)
            }

            picker.dismissViewControllerAnimated(true, null)
        }

        override fun imagePickerControllerDidCancel(
            picker: UIImagePickerController
        ) {
            picker.dismissViewControllerAnimated(true, null)
        }
    }

    // ------------------------------------------------------

    private fun saveImage(image: UIImage): String {
        val data = UIImageJPEGRepresentation(image, 0.9)
        val fileName = "recce_${NSDate().timeIntervalSince1970}.jpg"
        val path = NSTemporaryDirectory() + fileName
        data?.writeToFile(path, true)
        return path
    }

    // ------------------------------------------------------

    @OptIn(ExperimentalForeignApi::class)
    private fun getTopViewController(): UIViewController? {

        val window = UIApplication.sharedApplication.keyWindow
            ?: return null

        var topController = window.rootViewController

        while (topController?.presentedViewController != null) {
            topController = topController.presentedViewController
        }

        return topController
    }


}
