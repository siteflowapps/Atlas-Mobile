package com.siteflow.atlas.files.domain.model

/** A file that has been uploaded and assigned a server-side [fileId]. */
data class UploadedFile(
    val fileId: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
)
