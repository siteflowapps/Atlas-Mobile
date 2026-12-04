package com.siteflow.atlas.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.button.AtlasButton
import com.siteflow.atlas.core.presentation.components.button.AtlasButtonVariant
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.profile.domain.ProfileViewModel
import com.siteflow.atlas.profile.domain.model.UserProfile
import org.koin.compose.koinInject

@Composable
fun ProfileScreen(
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.profile != null,
        onRetry = viewModel::load,
        modifier = modifier,
    ) {
        state.profile?.let { profile ->
            ProfileContent(profile = profile, onLogout = { viewModel.logout(onLoggedOut) })
        }
    }
}

@Composable
private fun ProfileContent(profile: UserProfile, onLogout: () -> Unit) {
    val colors = MaterialTheme.appColors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.screenBackground)
            .verticalScroll(rememberScrollState())
            .padding(AppDimens.spaceXl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(AppDimens.iconContainerMd)
                .clip(CircleShape)
                .background(colors.brandPrimary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = profile.initials,
                color = colors.onBrandPrimary,
                fontSize = AppDimens.font28,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(AppDimens.spaceLg))
        Text(
            text = profile.name,
            color = colors.primaryText,
            fontSize = AppDimens.fontH1,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = profile.roleLabel,
            color = colors.secondaryText,
            fontSize = AppDimens.fontLg,
        )

        Spacer(Modifier.height(AppDimens.spaceXxl))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            InfoRow(AppStrings.PROFILE_EMAIL, profile.email)
            RowDivider()
            InfoRow(AppStrings.PROFILE_BUSINESS, profile.businessName)
            if (!profile.reportsToName.isNullOrBlank()) {
                RowDivider()
                InfoRow(AppStrings.PROFILE_REPORTS_TO, profile.reportsToName)
            }
        }

        Spacer(Modifier.height(AppDimens.spaceXxl))
        AtlasButton(
            text = AppStrings.PROFILE_LOGOUT,
            onClick = onLogout,
            variant = AtlasButtonVariant.Destructive,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val colors = MaterialTheme.appColors
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = AppDimens.spaceMd)) {
        Text(
            text = label,
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
        )
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(
            text = value,
            color = colors.primaryText,
            fontSize = AppDimens.fontLg,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun RowDivider() {
    val colors = MaterialTheme.appColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(AppDimens.dividerThickness)
            .background(colors.divider),
    )
}
