package com.siteflow.atlas.categorylead.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.prs.presentation.PrListScreen

/** Which Category Lead PR feed to render — the L2 approval queue or the category PRs. */
enum class CategoryLeadPrMode { Approvals, MyPrs }

/**
 * Category Lead PR list. Reuses the shared [PrListScreen], supplying the CL
 * queue/status/copy per [mode]. [Approvals] is the L2 queue (`PENDING_L2`).
 */
@Composable
fun CategoryLeadPrsScreen(
    mode: CategoryLeadPrMode,
    modifier: Modifier = Modifier,
    onOpenPr: (String) -> Unit = {},
) {
    when (mode) {
        CategoryLeadPrMode.Approvals -> PrListScreen(
            modifier = modifier,
            queue = AppConstants.QueryParam.QUEUE_APPROVALS,
            statusFilter = PrStatus.L2_APPROVALS_FILTER,
            title = AppStrings.CL_APPROVALS_TITLE,
            emptyMessage = AppStrings.CL_APPROVALS_EMPTY,
            emptyDescription = AppStrings.CL_APPROVALS_EMPTY_SUB,
            onOpenPr = onOpenPr,
        )

        CategoryLeadPrMode.MyPrs -> PrListScreen(
            modifier = modifier,
            queue = AppConstants.QueryParam.QUEUE_MINE,
            statusFilter = PrStatus.MY_PRS_FILTER,
            title = AppStrings.CL_MY_PRS_TITLE,
            emptyMessage = AppStrings.CL_MY_PRS_EMPTY,
            emptyDescription = AppStrings.CL_MY_PRS_EMPTY_SUB,
            onOpenPr = onOpenPr,
        )
    }
}
