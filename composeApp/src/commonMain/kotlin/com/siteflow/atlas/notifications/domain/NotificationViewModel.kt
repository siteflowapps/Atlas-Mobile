package com.siteflow.atlas.notifications.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.notifications.data.NotificationRepository
import com.siteflow.atlas.notifications.domain.model.AppNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationListState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val items: List<AppNotification> = emptyList(),
    val error: String? = null,
    val hasLoadedOnce: Boolean = false,
)

/** Loads the in-app notification feed (`GET /notifications/in-app`). */
class NotificationViewModel(
    private val scope: CoroutineScope,
    private val repository: NotificationRepository,
) {

    private val _state = MutableStateFlow(NotificationListState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getNotifications()
                .onSuccess { items ->
                    _state.update {
                        it.copy(isLoading = false, isRefreshing = false, items = items, hasLoadedOnce = true)
                    }
                }
                .onError { error ->
                    _state.update { it.copy(isLoading = false, isRefreshing = false, error = error.message) }
                }
        }
    }

    fun refresh() {
        _state.update { it.copy(isRefreshing = true) }
        load()
    }
}
