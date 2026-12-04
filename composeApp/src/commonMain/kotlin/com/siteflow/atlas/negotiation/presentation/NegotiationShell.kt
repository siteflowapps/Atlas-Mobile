package com.siteflow.atlas.negotiation.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.networking.util.JwtUtils
import com.siteflow.atlas.core.domain.FileKind
import com.siteflow.atlas.core.domain.FilePicker
import com.siteflow.atlas.core.navigation.AppDestination
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.appbar.AtlasTopBar
import com.siteflow.atlas.core.presentation.components.appbar.BackTopBar
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.jobs.presentation.JobDetailScreen
import com.siteflow.atlas.jobs.presentation.JobNegotiationHandles
import com.siteflow.atlas.jobs.presentation.NegAttachmentUi
import com.siteflow.atlas.negotiation.domain.NegotiationActionViewModel
import com.siteflow.atlas.negotiation.domain.NegotiationJobsViewModel
import com.siteflow.atlas.notifications.data.NotificationRepository
import com.siteflow.atlas.notifications.presentation.NotificationScreen
import com.siteflow.atlas.profile.presentation.ProfileScreen
import org.koin.compose.koinInject

/**
 * Post-login home surface for the PROCUREMENT_NEGOTIATION role. A single primary
 * surface — the negotiation queue (jobs awaiting negotiation) — with the shared
 * job detail pushed on tap. Matches the web negotiation dashboard: only the jobs
 * list, tap through to detail.
 */
@Composable
fun NegotiationShell(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    tokenStorage: TokenStorage = koinInject(),
    notificationRepository: NotificationRepository = koinInject(),
    filePicker: FilePicker = koinInject(),
) {
    val colors = MaterialTheme.appColors
    val navController = rememberNavController()
    // Hoisted so an approve/reject/clarify can refresh the queue on return.
    val jobsViewModel: NegotiationJobsViewModel = koinInject()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val initials by produceState(initialValue = "") {
        val name = tokenStorage.getAccessToken()?.let { JwtUtils.extractName(it) }
        value = JwtUtils.initialsFromName(name)
    }

    val hasUnread by produceState(initialValue = false) {
        value = (notificationRepository.getUnreadCount() as? com.siteflow.atlas.core.data.networking.result.NetworkResult.Success)
            ?.data?.let { it > 0 } ?: false
    }

    val openJob: (String) -> Unit = { ref -> navController.navigate(AppDestination.JobDetail.route(ref)) }

    // Pushed screens render their own back bar and cover the top chrome.
    val isJobDetail = currentRoute?.startsWith(AppDestination.JobDetail.PREFIX) == true
    val isProfile = currentRoute == AppDestination.Profile.route
    val isNotifications = currentRoute == AppDestination.Notifications.route
    val hideChrome = isJobDetail || isProfile || isNotifications

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        if (!hideChrome) {
            AtlasTopBar(
                avatarInitials = initials,
                hasUnread = hasUnread,
                onBellClick = { navController.navigate(AppDestination.Notifications.route) },
                onAvatarClick = { navController.navigate(AppDestination.Profile.route) },
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = AppDestination.NegJobs.route,
            ) {
                composable(AppDestination.NegJobs.route) {
                    NegotiationJobsScreen(modifier = Modifier.fillMaxSize(), onOpenJob = openJob, viewModel = jobsViewModel)
                }
                composable(AppDestination.Notifications.route) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        BackTopBar(title = AppStrings.NOTIFICATIONS_TITLE, onBack = { navController.popBackStack() })
                        NotificationScreen(modifier = Modifier.fillMaxSize())
                    }
                }
                composable(AppDestination.Profile.route) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        BackTopBar(title = AppStrings.NAV_PROFILE, onBack = { navController.popBackStack() })
                        ProfileScreen(onLoggedOut = onLogout)
                    }
                }
                composable(
                    route = AppDestination.JobDetail.route,
                    arguments = listOf(navArgument(AppDestination.JobDetail.ARG) { type = NavType.StringType }),
                ) { entry ->
                    val ref = entry.arguments
                        ?.read { getStringOrNull(AppDestination.JobDetail.ARG) }
                        .orEmpty()
                    val actionViewModel: NegotiationActionViewModel = koinInject()
                    val actionState by actionViewModel.state.collectAsState()
                    LaunchedEffect(ref) { actionViewModel.start(ref) }
                    LaunchedEffect(actionState.actionCompleted) {
                        if (actionState.actionCompleted) {
                            jobsViewModel.refresh()
                            navController.popBackStack()
                        }
                    }
                    JobDetailScreen(
                        jobRef = ref,
                        onBack = { navController.popBackStack() },
                        negotiation = JobNegotiationHandles(
                            isActing = actionState.isActing,
                            isUploading = actionState.isUploading,
                            actionError = actionState.actionError,
                            attachments = actionState.files.map {
                                NegAttachmentUi(id = it.id, name = it.name, isUploading = it.isUploading, error = it.error)
                            },
                            onApprove = actionViewModel::approve,
                            onReject = actionViewModel::reject,
                            onClarify = actionViewModel::clarify,
                            onPickFile = {
                                filePicker.pickFile(FileKind.PDF_OR_IMAGE, onPicked = actionViewModel::pickFile, onCancelled = {})
                            },
                            onRemoveFile = actionViewModel::removeFile,
                            onDismissError = actionViewModel::dismissActionError,
                        ),
                    )
                }
            }
        }
    }
}
