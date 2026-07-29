package com.siteflow.atlas.brandmanager.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.prs.presentation.PrListScreen

/**
 * Which Brand Manager PR feed to render. [Approvals] is the L1 approval queue
 * (`queue=approvals`, PRs at `PENDING_L1`); [MyPrs] is every PR across the BM's
 * brands.
 */
enum class BrandManagerPrMode { Approvals, MyPrs }

/**
 * Brand Manager PR list. Rather than duplicate the paginated / pull-to-refresh /
 * infinite-scroll list, this reuses the shared [PrListScreen] and only supplies
 * the BM-specific queue, status filter and copy per [mode].
 */
@Composable
fun BrandManagerPrsScreen(
    mode: BrandManagerPrMode,
    modifier: Modifier = Modifier,
    onOpenPr: (String) -> Unit = {},
) {
    when (mode) {
        BrandManagerPrMode.Approvals -> PrListScreen(
            modifier = modifier,
            queue = AppConstants.QueryParam.QUEUE_APPROVALS,
            statusFilter = PrStatus.APPROVALS_FILTER,
            title = AppStrings.BM_APPROVALS_TITLE,
            emptyMessage = AppStrings.BM_APPROVALS_EMPTY,
            emptyDescription = AppStrings.BM_APPROVALS_EMPTY_SUB,
            onOpenPr = onOpenPr,
        )

        BrandManagerPrMode.MyPrs -> PrListScreen(
            modifier = modifier,
            queue = AppConstants.QueryParam.QUEUE_MINE,
            statusFilter = PrStatus.MY_PRS_FILTER,
            title = AppStrings.BM_MY_PRS_TITLE,
            emptyMessage = AppStrings.BM_MY_PRS_EMPTY,
            emptyDescription = AppStrings.BM_MY_PRS_EMPTY_SUB,
            onOpenPr = onOpenPr,
        )
    }
}
