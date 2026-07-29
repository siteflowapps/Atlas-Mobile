package com.siteflow.atlas.vendor.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.button.AtlasButton
import com.siteflow.atlas.core.presentation.components.button.AtlasButtonVariant
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.vendor.domain.QuoteFileSlot

/** A card holding a single-file slot (proforma / scope / PO copy) with pick / replace / remove. */
@Composable
fun SingleFileSlot(
    label: String,
    hint: String,
    slot: QuoteFileSlot?,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = modifier.fillMaxWidth()) {
        SlotHeader(label, hint)
        if (slot == null) {
            AtlasButton(text = AppStrings.QUOTE_ADD_FILE, onClick = onPick, variant = AtlasButtonVariant.Secondary)
        } else {
            FileRow(slot = slot, onReplace = onPick, onRemove = onRemove)
        }
    }
}

/** A card holding a growable list of files (recce / invoice copies / work proof). */
@Composable
fun MultiFileSection(
    label: String,
    hint: String,
    slots: List<QuoteFileSlot>,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    AtlasCard(modifier = modifier.fillMaxWidth()) {
        SlotHeader(label, hint)
        slots.forEach { slot ->
            FileRow(slot = slot, onReplace = null, onRemove = { onRemove(slot.id) })
            Spacer(Modifier.height(AppDimens.spaceSm))
        }
        AtlasButton(text = AppStrings.QUOTE_ADD_FILE, onClick = onAdd, variant = AtlasButtonVariant.Secondary)
    }
}

@Composable
private fun SlotHeader(label: String, hint: String) {
    val colors = MaterialTheme.appColors
    Text(label, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(AppDimens.spaceXxs))
    Text(hint, color = colors.secondaryText, fontSize = AppDimens.fontSm)
    Spacer(Modifier.height(AppDimens.spaceMd))
}

/** One picked-file row: name + size (or uploading / error), with replace/remove actions. */
@Composable
private fun FileRow(
    slot: QuoteFileSlot,
    onReplace: (() -> Unit)?,
    onRemove: () -> Unit,
) {
    val colors = MaterialTheme.appColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(slot.name, color = colors.primaryText, fontSize = AppDimens.fontMd, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(AppDimens.spaceXxs))
            val subtitle = when {
                slot.isUploading -> AppStrings.QUOTE_UPLOADING
                slot.error != null -> slot.error
                else -> formatFileSize(slot.sizeBytes)
            }
            Text(
                subtitle,
                color = if (slot.error != null) colors.error else colors.secondaryText,
                fontSize = AppDimens.fontSm,
            )
        }
        Spacer(Modifier.width(AppDimens.spaceMd))
        if (onReplace != null) {
            AtlasButton(text = AppStrings.QUOTE_REPLACE_FILE, onClick = onReplace, variant = AtlasButtonVariant.Ghost)
        }
        AtlasButton(text = AppStrings.QUOTE_REMOVE_FILE, onClick = onRemove, variant = AtlasButtonVariant.Ghost)
    }
}

/** Human-readable byte size, e.g. "1.4 MB" / "820 KB". */
fun formatFileSize(bytes: Long): String {
    val kb = bytes / 1024.0
    if (kb < 1024) return "${kb.toInt()} KB"
    val mb = kb / 1024.0
    val rounded = (mb * 10).toLong() / 10.0
    return "$rounded MB"
}
