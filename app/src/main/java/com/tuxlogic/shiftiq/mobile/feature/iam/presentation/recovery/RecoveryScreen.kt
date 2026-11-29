package com.tuxlogic.shiftiq.mobile.feature.iam.presentation.recovery

import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.AuthErrorBanner
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.AuthLabeledField
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.AuthPrimaryButton
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.AuthScaffold
import com.tuxlogic.shiftiq.mobile.core.designsystem.icon.lockOutline
import com.tuxlogic.shiftiq.mobile.core.designsystem.icon.mailOutline
import com.tuxlogic.shiftiq.mobile.core.designsystem.icon.visibility
import com.tuxlogic.shiftiq.mobile.core.designsystem.icon.visibilityOff
import com.tuxlogic.shiftiq.mobile.core.localization.AppLanguageStore
import com.tuxlogic.shiftiq.mobile.core.localization.AppTranslations

@Composable
fun RecoveryScreen(
    viewModel: RecoveryViewModel = hiltViewModel(),
    onBackToLogin: () -> Unit,
    onRecoverySuccess: () -> Unit = onBackToLogin
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val isRequestStep = state.step == RecoveryStep.EMAIL
    val title = "Recuperar contraseña"
    val subtitle = if (isRequestStep) {
        "Ingresa tu correo registrado para recibir un token de recuperación."
    } else {
        "Ingresa el token enviado a tu correo y define tu nueva contraseña."
    }

    AuthScaffold(
        title = title,
        subtitle = subtitle,
        showBackButton = true,
        showLogo = false,
        onBack = onBackToLogin
    ) {
        state.errorMessage?.let { AuthErrorBanner(message = it) }

        if (isRequestStep) {
            AuthLabeledField(
                label = "Correo electrónico",
                value = state.email,
                onValueChange = viewModel::onEmailChanged,
                hint = "ej. example@email.com",
                leadingIcon = mailOutline,
                isError = state.emailError != null,
                errorMessage = state.emailError,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                )
            )
            Spacer(Modifier.height(24.dp))
            AuthPrimaryButton(
                label = "Enviar código de recuperación",
                isLoading = state.isLoading,
                enabled = !state.isLoading,
                onClick = viewModel::onRequestRecovery
            )
        } else {
            AuthLabeledField(
                label = "Token de recuperación",
                value = state.recoveryToken,
                onValueChange = viewModel::onRecoveryTokenChanged,
                hint = "Pega el token recibido por correo",
                leadingIcon = lockOutline,
                isError = state.tokenError != null,
                errorMessage = state.tokenError,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )
            Spacer(Modifier.height(18.dp))
            AuthLabeledField(
                label = "Nueva contraseña",
                value = state.newPassword,
                onValueChange = viewModel::onNewPasswordChanged,
                hint = "••••••••••••",
                leadingIcon = lockOutline,
                isError = state.passwordError != null,
                errorMessage = state.passwordError,
                visualTransformation = if (state.isPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                trailingIcon = {
                    androidx.compose.material3.IconButton(onClick = viewModel::onTogglePasswordVisibility) {
                        androidx.compose.material3.Icon(
                            imageVector = if (state.isPasswordVisible) visibilityOff else visibility,
                            contentDescription = if (state.isPasswordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                        )
                    }
                }
            )
            Spacer(Modifier.height(24.dp))
            AuthPrimaryButton(
                label = "Restablecer contraseña",
                isLoading = state.isLoading,
                enabled = !state.isLoading,
                onClick = {
                    viewModel.onResetPassword {
                        Toast.makeText(
                            context,
                            AppTranslations.translate(
                                "Contraseña actualizada. Ya puedes iniciar sesión.",
                                AppLanguageStore.current
                            ),
                            Toast.LENGTH_LONG
                        ).show()
                        onRecoverySuccess()
                    }
                }
            )
        }
    }
}
