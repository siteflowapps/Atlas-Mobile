package com.siteflow.atlas.prs.data.dto

import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.prs.domain.model.Invoice
import com.siteflow.atlas.prs.domain.model.PrDetail
import com.siteflow.atlas.prs.domain.model.PrLocation
import com.siteflow.atlas.prs.domain.model.ShortCloseSummary
import com.siteflow.atlas.prs.domain.model.TimelineEntry
import kotlin.math.roundToLong

fun PrDetailDto.toDomain(
    invoices: List<Invoice>,
    shortClose: ShortCloseSummary?,
): PrDetail = PrDetail(
    ref = ref,
    status = PrStatus.fromKey(status),
    amount = amountInr.roundToLong(),
    remarks = remarks,
    submittedAt = submittedAt,
    raisedByName = raisedBy?.name.orEmpty(),
    raisedByRole = raisedBy?.role.orEmpty(),
    jobName = job?.jobName.orEmpty(),
    jobDescription = job?.jobDescription,
    jobType = job?.jobType.orEmpty(),
    category = job?.category.orEmpty(),
    brand = job?.brand.orEmpty(),
    budgetType = job?.budgetType.orEmpty(),
    activityLabel = job?.activityLabel.orEmpty(),
    vendorName = job?.vendor?.name,
    vendorTrade = job?.vendor?.trade,
    locations = job?.locations?.map { it.toDomain() }.orEmpty(),
    attachmentUrls = internalAttachmentUrls,
    timeline = timeline.map { it.toDomain() },
    invoices = invoices,
    shortClose = shortClose,
)

private fun PrLocationDto.toDomain() = PrLocation(region = region, state = state, city = city)

private fun TimelineEntryDto.toDomain() = TimelineEntry(
    status = PrStatus.fromKey(toStatus.orEmpty()),
    actorName = actor?.name.orEmpty(),
    actorRole = (actorRole ?: actor?.role).orEmpty(),
    comment = comment,
    at = at,
)

fun InvoiceDto.toDomain() = Invoice(
    invoiceNumber = invoiceNumber,
    invoiceDate = invoiceDate,
    amount = invoiceAmount.roundToLong(),
    percentComplete = percentComplete,
    status = status,
    submittedByName = submittedBy?.name,
    poNumber = po?.poNumber,
)

fun ShortCloseDto.toDomain() = ShortCloseSummary(
    allocatedAmount = allocatedAmount.roundToLong(),
    invoicedAmount = invoicedAmount.roundToLong(),
    remaining = remaining.roundToLong(),
    canRaise = canRaise,
    blockReason = blockReason,
)
