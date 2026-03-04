package com.creative.aiquiz.ui.component.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.creative.aiquiz.theme.Blue500
import com.creative.aiquiz.theme.RadiusMedium
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.typographyBody2
import com.creative.aiquiz.theme.typographyCaption1

@Composable
internal fun QzdsSignInFields(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    textFieldColors: TextFieldColors,
    isLoading: Boolean,
    onSignIn: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email", style = typographyCaption1) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            shape = RoundedCornerShape(RadiusMedium),
            colors = textFieldColors,
            textStyle = typographyBody2,
            enabled = !isLoading
        )

        Spacer(Modifier.height(SpaceXS))

        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password", style = typographyCaption1) },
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
            shape = RoundedCornerShape(RadiusMedium),
            colors = textFieldColors,
            textStyle = typographyBody2,
            enabled = !isLoading
        )

        Text(
            "Forgot Password?",
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = SpaceXS)
                .clickable(enabled = !isLoading) { onForgotPassword() },
            style = typographyCaption1,
            color = if (isLoading) Blue500.copy(alpha = 0.4f) else Blue500
        )
    }
}
