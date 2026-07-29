package com.siteflow.atlas.core.domain

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.UniformTypeIdentifiers.UTType
import platform.darwin.NSObject
import platform.posix.memcpy

/**
 * iOS [FilePicker] backed by `UIDocumentPickerViewController`. Content types are
 * resolved from the [FileKind] mime types; the picked security-scoped URL is
 * read fully into memory. Mirrors the delegate-retention approach in [ImagePicker].
 */
@OptIn(ExperimentalForeignApi::class)
actual class FilePicker {

    // Held strongly so the delegate isn't collected while the picker is open.
    private var delegate: PickerDelegate? = null

    actual fun pickFile(
        kind: FileKind,
        onPicked: (PickedFile) -> Unit,
        onCancelled: () -> Unit,
    ) {
        val types = kind.mimeTypes.mapNotNull { UTType.typeWithMIMEType(it) }
        val picker = UIDocumentPickerViewController(forOpeningContentTypes = types, asCopy = true)

        val del = PickerDelegate(onPicked, onCancelled) { delegate = null }
        delegate = del
        picker.delegate = del

        getTopViewController()?.presentViewController(picker, true, null)
    }

    private inner class PickerDelegate(
        private val onPicked: (PickedFile) -> Unit,
        private val onCancelled: () -> Unit,
        private val onFinished: () -> Unit,
    ) : NSObject(), UIDocumentPickerDelegateProtocol, UINavigationControllerDelegateProtocol {

        override fun documentPicker(
            controller: UIDocumentPickerViewController,
            didPickDocumentsAtURLs: List<*>,
        ) {
            val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
            val picked = url?.let { readUrl(it) }
            if (picked != null) onPicked(picked) else onCancelled()
            onFinished()
        }

        override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
            onCancelled()
            onFinished()
        }
    }

    private fun readUrl(url: NSURL): PickedFile? {
        val accessed = url.startAccessingSecurityScopedResource()
        try {
            val data = NSData.dataWithContentsOfURL(url) ?: return null
            val name = url.lastPathComponent ?: "file"
            return PickedFile(
                name = name,
                mimeType = mimeForExtension(url.pathExtension),
                bytes = data.toByteArray(),
            )
        } finally {
            if (accessed) url.stopAccessingSecurityScopedResource()
        }
    }

    private fun NSData.toByteArray(): ByteArray {
        val size = length.toInt()
        if (size == 0) return ByteArray(0)
        val out = ByteArray(size)
        out.usePinned { pinned -> memcpy(pinned.addressOf(0), bytes, size.convert()) }
        return out
    }

    private fun mimeForExtension(ext: String?): String = when (ext?.lowercase()) {
        "pdf" -> "application/pdf"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "zip" -> "application/zip"
        else -> "application/octet-stream"
    }

    private fun getTopViewController(): UIViewController? {
        val window = UIApplication.sharedApplication.keyWindow ?: return null
        var top = window.rootViewController
        while (top?.presentedViewController != null) {
            top = top.presentedViewController
        }
        return top
    }
}
