package com.siteflow.atlas.dashboard.domain

import com.siteflow.atlas.budget.domain.model.BudgetWallet
import com.siteflow.atlas.dashboard.domain.model.DashboardSummary
import com.siteflow.atlas.notifications.domain.model.AppNotification

data class DashboardState(
    val isLoading: Boolean = true,
    val summary: DashboardSummary? = null,
    val wallet: BudgetWallet? = null,
    val recentActivity: List<AppNotification> = emptyList(),
    val unreadCount: Int = 0,
    val error: String? = null,
)

sealed interface DashboardAction {
    data object Refresh : DashboardAction
}
