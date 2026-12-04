// androidMain
package com.siteflow.atlas.core.domain

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts

/**
 * Android [FilePicker] backed by the Storage Access Framework
 * (`ActivityResultContracts.OpenDocument`). Must be [bind]-ed to the hosting
 * activity before [pickFile] is called — mirrors [ImagePicker].
 */
actual class FilePicker {

    private lateinit var activity: ComponentActivity
    private lateinit var launcher: ActivityResultLauncher<Array<String>>

    private var onPicked: ((PickedFile) -> Unit)? = null
    private var onCancelled: (() -> Unit)? = null

    fun bind(activity: ComponentActivity) {
        this.activity = activity
        launcher = activity.registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri == null) {
                onCancelled?.invoke()
            } else {
                val picked = readUri(activity, uri)
                if (picked != null) onPicked?.invoke(picked) else onCancelled?.invoke()
            }
        }
    }

    actual fun pickFile(
        kind: FileKind,
        onPicked: (PickedFile) -> Unit,
        onCancelled: () -> Unit,
    ) {
        this.onPicked = onPicked
        this.onCancelled = onCancelled
        launcher.launch(kind.mimeTypes.toTypedArray())
    }

    private fun readUri(context: Context, uri: Uri): PickedFile? {
        val resolver = context.contentResolver
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null

        var name = "file"
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                cursor.getString(nameIndex)?.let { name = it }
            }
        }

        val mime = resolver.getType(uri) ?: "application/octet-stream"
        return PickedFile(name = name, mimeType = mime, bytes = bytes)
    }
}
