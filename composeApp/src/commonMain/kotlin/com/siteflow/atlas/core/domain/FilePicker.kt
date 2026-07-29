package com.siteflow.atlas.core.domain

/**
 * A document picked from device storage, materialised in memory ready for a
 * multipart upload. Kept small on purpose — files are size-capped by the caller.
 */
class PickedFile(
    val name: String,
    val mimeType: String,
    val bytes: ByteArray,
) {
    val sizeBytes: Long get() = bytes.size.toLong()
}

/** The categories of document the vendor quote form accepts. */
enum class FileKind(val mimeTypes: List<String>) {
    /** Proforma invoice / scope breakdown — PDF only. */
    PDF(listOf("application/pdf")),

    /** Site recce evidence — images or a zip bundle. */
    IMAGE_OR_ZIP(
        listOf(
            "image/jpeg",
            "image/png",
            "application/zip",
            "application/x-zip-compressed",
        )
    ),

    /** Supporting documents — a PDF or an image. */
    PDF_OR_IMAGE(listOf("application/pdf", "image/jpeg", "image/png")),
}

/**
 * Cross-platform document picker. Presents the native file browser filtered to
 * [FileKind]'s mime types and returns the chosen file's bytes.
 *
 * Android reads the content Uri; iOS reads the security-scoped document URL.
 * Provided per-platform via Koin (see platform DI modules).
 */
expect class FilePicker {
    fun pickFile(
        kind: FileKind,
        onPicked: (PickedFile) -> Unit,
        onCancelled: () -> Unit,
    )
}
