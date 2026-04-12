package com.creative.aiquiz.ui.component.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
internal fun QzdsSignInFields(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    textFieldColors: TextFieldColors,
    isLoading: Boolean = false,
    onSignIn: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email", style = QzdsTheme.typography.caption1) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            shape = QzdsPrimitiveShape.Md,
            colors = textFieldColors,
            textStyle = QzdsTheme.typography.body2,
            enabled = !isLoading
        )

        Spacer(Modifier.height(QzdsPrimitiveSpacing.Xs))

        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password", style = QzdsTheme.typography.caption1) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSignIn()
                }
            ),
            shape = QzdsPrimitiveShape.Md,
            colors = textFieldColors,
            textStyle = QzdsTheme.typography.body2,
            enabled = !isLoading
        )

        Text(
            "Forgot Password?",
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = QzdsPrimitiveSpacing.Xs)
                .clickable(enabled = !isLoading) { onForgotPassword() },
            style = QzdsTheme.typography.caption1,
            color = if (isLoading) QzdsPrimitiveColors.Blue500.copy(alpha = 0.4f) else QzdsPrimitiveColors.Blue500
        )
    }
}
