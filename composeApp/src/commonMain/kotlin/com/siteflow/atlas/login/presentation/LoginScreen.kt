package com.siteflow.atlas.login.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.config.AppEnvironment
import com.siteflow.atlas.core.data.config.EnvironmentManager
import com.siteflow.atlas.login.data.QA_PASSWORD
import com.siteflow.atlas.login.data.QA_USERS
import com.siteflow.atlas.login.data.QaUser
import com.siteflow.atlas.core.domain.EmailUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.brand.AppBrandmark
import com.siteflow.atlas.core.presentation.components.button.AtlasButton
import com.siteflow.atlas.core.presentation.components.textfield.AtlasTextField
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.login.domain.LoginAction
import com.siteflow.atlas.login.domain.LoginEvent
import com.siteflow.atlas.login.domain.LoginViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject

private const val ENV_TAP_COUNT    = 5
private const val ENV_TAP_RESET_MS = 3000L

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    isDarkTheme: Boolean = true,
    onThemeToggle: () -> Unit = {},
    viewModel: LoginViewModel = koinInject(),
) {
    val colors      = MaterialTheme.appColors
    val state       by viewModel.state.collectAsState()
    val haptic      = LocalHapticFeedback.current
    val tokenStorage: TokenStorage = koinInject()

    var passwordVisible by remember { mutableStateOf(false) }

    // ── Environment selector state ─────────────────────────
    val currentEnv  by EnvironmentManager.currentEnv.collectAsState()
    var showEnvDialog by remember { mutableStateOf(false) }
    var tapCount    by remember { mutableIntStateOf(0) }

    // Reset tap count after inactivity
    LaunchedEffect(tapCount) {
        if (tapCount in 1 until ENV_TAP_COUNT) {
            delay(ENV_TAP_RESET_MS)
            tapCount = 0
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            if (event is LoginEvent.NavigateHome) onLoginSuccess()
        }
    }

    if (showEnvDialog) {
        EnvSelectorDialog(
            currentEnv = currentEnv,
            onSelect = { selected ->
                EnvironmentManager.switch(selected) { key -> tokenStorage.saveEnvironment(key) }
                showEnvDialog = false
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onDismiss = { showEnvDialog = false },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground),
    ) {

        // ── Radial glow ────────────────────────────────────
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.accent.copy(alpha = 0.09f), Color.Transparent),
                    center = center.copy(y = center.y * 0.6f),
                    radius = size.minDimension * 0.85f,
                ),
                radius = size.minDimension * 0.85f,
                center = center.copy(y = center.y * 0.6f),
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {

            // ── Upper half: brand (tap 5× to open env picker) ─
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .statusBarsPadding()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                    ) {
                        tapCount++
                        if (tapCount >= ENV_TAP_COUNT) {
                            tapCount = 0
                            showEnvDialog = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                AppBrandmark()

                // Env badge — hidden in PROD
                if (currentEnv != AppEnvironment.PROD) {
                    val badgeColor = if (currentEnv == AppEnvironment.QA)
                        Color(0xFFEF4444) else Color(0xFFF59E0B)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = AppDimens.spaceMd)
                            .background(badgeColor, RoundedCornerShape(AppDimens.radiusXs))
                            .padding(horizontal = AppDimens.spaceMd, vertical = AppDimens.spaceXxs),
                    ) {
                        Text(
                            text = currentEnv.badgeLabel,
                            color = Color.White,
                            fontSize = AppDimens.fontSm,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // ── Bottom card: login form ────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = colors.cardBackground,
                        shape = RoundedCornerShape(topStart = AppDimens.radiusXl, topEnd = AppDimens.radiusXl),
                    )
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppDimens.screenPaddingHorizontal, vertical = AppDimens.spaceXxl),
            ) {
                Text(
                    text = AppStrings.LOGIN_HEADING,
                    color = colors.primaryText,
                    fontSize = AppDimens.fontH1,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(modifier = Modifier.height(AppDimens.spaceMd))
                Text(
                    text = AppStrings.LOGIN_DESCRIPTION,
                    color = colors.secondaryText,
                    fontSize = AppDimens.fontLg,
                )
                Spacer(modifier = Modifier.height(AppDimens.spaceXxl))

                // ── QA quick-fill (hidden in PROD) ─────────
                if (currentEnv == AppEnvironment.QA) {
                    QaUserPicker(
                        onUserSelected = { user ->
                            viewModel.onAction(LoginAction.EmailChanged(user.email))
                            viewModel.onAction(LoginAction.PasswordChanged(QA_PASSWORD))
                        },
                    )
                    Spacer(modifier = Modifier.height(AppDimens.spaceXl))
                }

                AtlasTextField(
                    value = state.email,
                    onValueChange = { viewModel.onAction(LoginAction.EmailChanged(it)) },
                    label = AppStrings.LOGIN_EMAIL_LABEL,
                    placeholder = AppStrings.LOGIN_EMAIL_PLACEHOLDER,
                    errorMessage = if (state.email.isNotEmpty() && !EmailUtils.isValid(state.email))
                        AppStrings.LOGIN_EMAIL_INVALID else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(AppDimens.spaceXl))

                AtlasTextField(
                    value = state.password,
                    onValueChange = { viewModel.onAction(LoginAction.PasswordChanged(it)) },
                    label = AppStrings.LOGIN_PASSWORD_LABEL,
                    placeholder = AppStrings.LOGIN_PASSWORD_PLACEHOLDER,
                    visualTransformation = if (passwordVisible) VisualTransformation.None
                                           else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.Visibility
                                              else Icons.Outlined.VisibilityOff,
                                contentDescription = null,
                                tint = colors.iconTint,
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(AppDimens.spaceMd))

                Text(
                    text = AppStrings.LOGIN_FORGOT_PASSWORD,
                    color = colors.linkText,
                    fontSize = AppDimens.fontMd,
                    modifier = Modifier.align(Alignment.End),
                )
                Spacer(modifier = Modifier.height(AppDimens.spaceXxl))

                // ── API error ──────────────────────────────
                if (state.error != null) {
                    Spacer(modifier = Modifier.height(AppDimens.spaceSm))
                    Text(
                        text = state.error!!,
                        color = colors.error,
                        fontSize = AppDimens.fontMd,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(AppDimens.spaceMd))
                }

                AtlasButton(
                    text = AppStrings.LOGIN_BUTTON,
                    onClick = { viewModel.onAction(LoginAction.Submit) },
                    enabled = state.isValid,
                    loading = state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(AppDimens.spaceXl))
            }
        }

        // ── Theme toggle — drawn last so it sits on top of the tap area ──
        IconButton(
            onClick = onThemeToggle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(AppDimens.spaceMd),
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = null,
                tint = colors.secondaryText,
            )
        }
    }
}

// ── Environment Selector Dialog ────────────────────────────
@Composable
private fun EnvSelectorDialog(
    currentEnv: AppEnvironment,
    onSelect: (AppEnvironment) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = Color(0xFF1E293B),
        title = {
            Column {
                Text(
                    text = "🔧 Developer Settings",
                    color = Color.White,
                    fontSize = AppDimens.fontXl,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Select environment",
                    color = Color(0xFF94A3B8),
                    fontSize = AppDimens.fontMd,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppDimens.spaceMd)) {
                AppEnvironment.entries.forEach { env ->
                    val isSelected = env == currentEnv
                    val (bgColor, accentColor, dotColor) = when (env) {
                        AppEnvironment.QA -> Triple(
                            Color(0xFF7F1D1D).copy(alpha = if (isSelected) 1f else 0.4f),
                            Color(0xFFFCA5A5),
                            Color(0xFFEF4444),
                        )
                        AppEnvironment.PROD -> Triple(
                            Color(0xFF14532D).copy(alpha = if (isSelected) 1f else 0.4f),
                            Color(0xFF86EFAC),
                            Color(0xFF22C55E),
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(env) },
                        shape = RoundedCornerShape(AppDimens.radiusMd),
                        color = bgColor,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = AppDimens.spaceXl, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(AppDimens.spaceMd)
                                    .background(dotColor, CircleShape),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = env.displayName,
                                    color = accentColor,
                                    fontSize = AppDimens.fontLg,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                )
                                Text(
                                    text = env.apiHost,
                                    color = accentColor.copy(alpha = 0.7f),
                                    fontSize = AppDimens.fontXs,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(AppDimens.iconSm),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Close",
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    )
}

// ── QA User Picker (shown only in QA) ─────────────────────
@Composable
private fun QaUserPicker(onUserSelected: (QaUser) -> Unit) {
    val colors = MaterialTheme.appColors
    var expanded by remember { mutableStateOf(false) }
    val roleLabel: (com.siteflow.atlas.login.data.dto.UserRole) -> String = { role ->
        role.name.replace("_", " ")
            .split(" ")
            .joinToString(" ") { it.lowercase().replaceFirstChar { c -> c.uppercase() } }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Label
        Text(
            text = "Quick Sign In (QA)",
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
            fontWeight = FontWeight.Normal,
        )
        Spacer(modifier = Modifier.height(AppDimens.spaceSm))

        // Trigger row — same shape as AtlasTextField
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.inputBackground, RoundedCornerShape(AppDimens.radiusMd))
                .border(1.dp, if (expanded) colors.inputBorderActive else colors.inputBorder,
                    RoundedCornerShape(AppDimens.radiusMd))
                .clickable { expanded = !expanded }
                .padding(horizontal = AppDimens.spaceXl)
                .height(AppDimens.dimen_48),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = "Select a QA user…",
                color = colors.hintText,
                fontSize = AppDimens.fontLg,
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp
                              else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.iconTint,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }

        // Dropdown list
        if (expanded) {
            Spacer(modifier = Modifier.height(AppDimens.spaceXxs))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cardBackground, RoundedCornerShape(AppDimens.radiusMd))
                    .border(1.dp, colors.inputBorder, RoundedCornerShape(AppDimens.radiusMd)),
            ) {
                QA_USERS.forEachIndexed { index, user ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUserSelected(user)
                                expanded = false
                            }
                            .padding(horizontal = AppDimens.spaceXl, vertical = AppDimens.spaceLg),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
                    ) {
                        // Role badge
                        Box(
                            modifier = Modifier
                                .background(
                                    colors.brandPrimary.copy(alpha = 0.15f),
                                    RoundedCornerShape(AppDimens.radiusXs),
                                )
                                .padding(horizontal = AppDimens.spaceSm, vertical = AppDimens.spaceXxs),
                        ) {
                            Text(
                                text = roleLabel(user.role),
                                color = colors.brandPrimary,
                                fontSize = AppDimens.fontXs,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.name,
                                color = colors.primaryText,
                                fontSize = AppDimens.fontLg,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = user.email,
                                color = colors.secondaryText,
                                fontSize = AppDimens.fontMd,
                            )
                        }
                    }
                    if (index < QA_USERS.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(AppDimens.dividerThickness)
                                .padding(horizontal = AppDimens.spaceXl)
                                .background(colors.divider),
                        )
                    }
                }
            }
        }
    }
}
