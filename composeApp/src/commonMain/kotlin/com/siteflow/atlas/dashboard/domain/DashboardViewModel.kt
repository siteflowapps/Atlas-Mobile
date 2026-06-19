package com.siteflow.atlas.dashboard.domain

import com.siteflow.atlas.budget.data.BudgetRepository
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.dashboard.data.DashboardRepository
import com.siteflow.atlas.notifications.data.NotificationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val ACTIVITY_LIMIT = 5

/**
 * Aggregates the Home dashboard from several endpoints in parallel:
 * `/dashboard` (counts), `/budget/wallet` (spend), `/notifications/in-app`
 * (activity) and the unread count. The core `/dashboard` call drives the
 * loading/error state; the others are best-effort enrichment.
 */
class DashboardViewModel(
    private val scope: CoroutineScope,
    private val dashboardRepository: DashboardRepository,
    private val budgetRepository: BudgetRepository,
    private val notificationRepository: NotificationRepository,
) {

    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun onAction(action: DashboardAction) {
        when (action) {
            DashboardAction.Refresh -> load()
        }
    }

    private fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                coroutineScope {
                    val summaryDeferred = async { dashboardRepository.getDashboard() }
                    val walletDeferred = async { budgetRepository.getWallet() }
                    val activityDeferred = async { notificationRepository.getNotifications() }
                    val unreadDeferred = async { notificationRepository.getUnreadCount() }

                    val summaryResult = summaryDeferred.await()
                    val wallet = (walletDeferred.await() as? NetworkResult.Success)?.data
                    val activity = (activityDeferred.await() as? NetworkResult.Success)?.data.orEmpty()
                    val unread = (unreadDeferred.await() as? NetworkResult.Success)?.data ?: 0

                    when (summaryResult) {
                        is NetworkResult.Success -> _state.update {
                            it.copy(
                                isLoading = false,
                                summary = summaryResult.data,
                                wallet = wallet,
                                recentActivity = activity.take(ACTIVITY_LIMIT),
                                unreadCount = unread,
                            )
                        }
                        is NetworkResult.Error -> _state.update {
                            it.copy(isLoading = false, error = summaryResult.error.message)
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: AppStrings.ERROR_GENERIC) }
            }
        }
    }
}
