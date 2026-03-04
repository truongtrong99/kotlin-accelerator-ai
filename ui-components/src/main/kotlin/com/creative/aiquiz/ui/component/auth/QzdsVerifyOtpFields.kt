package com.creative.aiquiz.ui.component.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.creative.aiquiz.theme.Grey700
import com.creative.aiquiz.theme.RadiusMedium
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.typographyBody1
import com.creative.aiquiz.theme.typographyCaption1

@Composable
internal fun QzdsVerifyOtpFields(
    otpCode: String,
    onOtpCodeChange: (String) -> Unit,
    resetEmail: String,
    textFieldColors: TextFieldColors,
    isLoading: Boolean,
    onVerify: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(Modifier.fillMaxWidth()) {
        Text(
            "Enter the 6-digit code sent to $resetEmail",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = SpaceXS),
            style = typographyCaption1,
            color = Grey700,
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = otpCode,
            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) onOtpCodeChange(it) },
            label = { Text("Verification Code", style = typographyCaption1) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onVerify()
                }
            ),
            shape = RoundedCornerShape(RadiusMedium),
            colors = textFieldColors,
            textStyle = typographyBody1.copy(textAlign = TextAlign.Center),
            enabled = !isLoading
        )
    }
}
