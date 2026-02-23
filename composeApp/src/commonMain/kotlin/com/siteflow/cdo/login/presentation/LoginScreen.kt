package com.siteflow.cdo.login.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siteflow.cdo.core.domain.EmailUtils
import com.siteflow.cdo.core.presentation.components.button.SiteFlowPrimaryButton
import com.siteflow.cdo.core.presentation.components.textfield.SiteFlowTextField
import com.siteflow.cdo.core.presentation.design.AppColors
import com.siteflow.cdo.core.presentation.design.AppTypography
import com.siteflow.cdo.login.domain.LoginAction
import com.siteflow.cdo.login.domain.LoginEvent
import com.siteflow.cdo.login.domain.LoginViewModel
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import cdo.composeapp.generated.resources.Res
import cdo.composeapp.generated.resources.ic_email
import cdo.composeapp.generated.resources.ic_lock
import cdo.composeapp.generated.resources.ic_password

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit, viewModel: LoginViewModel = koinInject()
) {
    val state by viewModel.state.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            if (event is LoginEvent.NavigateHome) {
                onLoginSuccess()
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding()
                .padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(32.dp))

            // 🔒 Lock Icon
            Box(
                modifier = Modifier.size(72.dp).background(
                        color = AppColors.blueEB, shape = RoundedCornerShape(16.dp)
                    ), contentAlignment = Alignment.Center
            ) {
                LockIcon(modifier = Modifier.size(40.dp))
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Welcome Back",
                style = AppTypography.TitleLarge,
                color = AppColors.InputTextColor
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Sign in to your account", style = AppTypography.BodySecondary
            )

            Spacer(Modifier.height(32.dp))

            /* ---------------- EMAIL ---------------- */

            Text(
                "Email",
                style = AppTypography.BodySecondary,
                color = AppColors.grey51,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))

            SiteFlowTextField(
                value = state.email, onValueChange = {
                    viewModel.onAction(LoginAction.EmailChanged(it))
                }, placeholder = "Enter your email", leadingIcon = Res.drawable.ic_email
            )

            Spacer(Modifier.height(6.dp))

            if (state.email.isNotEmpty()) {
                val isValidEmail = EmailUtils.isValid(state.email)
                Text(
                    text = if (isValidEmail) "Valid email address"
                    else "Please enter a valid email address",
                    color = if (isValidEmail) Color(0xFF2E7D32)
                    else Color(0xFFB00020),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))

            /* ---------------- PASSWORD ---------------- */

            Text(
                "Password",
                style = AppTypography.BodySecondary,
                color = AppColors.grey51,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))

            Box {
                SiteFlowTextField(
                    value = state.password,
                    onValueChange = {
                        viewModel.onAction(LoginAction.PasswordChanged(it))
                    },
                    placeholder = "Enter your password",
                    leadingIcon = Res.drawable.ic_password,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = AppTypography.BodyPrimary,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    }
                )

                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Outlined.Visibility
                        } else {
                            Icons.Outlined.VisibilityOff
                        },
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = AppColors.grey80
                    )
                }

            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Forgot Password?",
                modifier = Modifier.align(Alignment.End),
                style = AppTypography.Caption,
                color = AppColors.blueEB
            )

            Spacer(Modifier.height(24.dp))

            /* ---------------- LOGIN BUTTON ---------------- */

            SiteFlowPrimaryButton(
                text = "Sign In",
                onClick = { viewModel.onAction(LoginAction.Submit) },
                enabled = state.isValid,
                modifier = Modifier.fillMaxWidth(),
                height = 52,
                containerColor = AppColors.blueEB
            )


        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun LockIcon(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(Res.drawable.ic_lock),
        contentDescription = null,
        modifier = modifier
    )
}
