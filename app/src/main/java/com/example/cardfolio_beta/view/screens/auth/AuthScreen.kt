package com.example.cardfolio_beta.view.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import com.example.cardfolio_beta.R
import com.example.cardfolio_beta.data.catalog.deltaReignCards
import com.example.cardfolio_beta.ui.theme.*
import com.example.cardfolio_beta.view.components.*
import com.example.cardfolio_beta.viewmodel.AuthUiState

@Composable
fun AuthScreen(
    state: AuthUiState,
    onDemo: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
) {
    var register by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var reveal by remember { mutableStateOf(false) }
    val validEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val valid =
        validEmail &&
            password.isNotEmpty() &&
            (!register ||
                (name.trim().length in 2..60 &&
                    password.length >= 8 &&
                    password.toByteArray().size <= 72))
    Column(
        Modifier.fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = dimensionResource(R.dimen.screen_margin),
                vertical = dimensionResource(R.dimen.space_24),
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Wordmark()
        Showcase(
            remember { listOf(135, 137, 138).map { deltaReignCards[it - 1] } },
            Modifier.height(
                if (register) dimensionResource(R.dimen.signup_showcase_height)
                else dimensionResource(R.dimen.login_showcase_height)
            ),
        )
        Pearl(Modifier.widthIn(max = dimensionResource(R.dimen.auth_max_width)).fillMaxWidth()) {
            Text(
                if (register) stringResource(R.string.create_account)
                else stringResource(R.string.welcome_back),
                color = Ink,
                fontWeight = FontWeight.ExtraBold,
                fontSize = textDimension(R.dimen.text_title),
            )
            Text(
                stringResource(R.string.tagline),
                color = Slate,
                fontSize = textDimension(R.dimen.text_body),
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_12)))
            if (register)
                OutlinedTextField(
                    name,
                    { name = it },
                    Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.display_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_16)),
                    isError = name.isNotEmpty() && name.trim().length !in 2..60,
                )
            OutlinedTextField(
                email,
                { email = it },
                Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.email)) },
                singleLine = true,
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_16)),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            OutlinedTextField(
                password,
                { password = it },
                Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.password)) },
                singleLine = true,
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_16)),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation =
                    if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { reveal = !reveal }) {
                        Text(
                            if (reveal) stringResource(R.string.hide)
                            else stringResource(R.string.show)
                        )
                    }
                },
            )
            if (register)
                Text(
                    stringResource(R.string.signup_requirements),
                    color = Slate,
                    fontSize = textDimension(R.dimen.text_caption),
                )
            state.error?.let {
                Text(
                    stringResource(it),
                    color = Berry,
                    fontSize = textDimension(R.dimen.text_secondary),
                )
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.space_16)))
            Action(
                if (state.loading) stringResource(R.string.connecting)
                else if (register) stringResource(R.string.create_account)
                else stringResource(R.string.sign_in),
                { if (register) onRegister(name, email, password) else onLogin(email, password) },
                valid && !state.loading,
            )
            TextButton(
                onClick = {
                    register = !register
                    reveal = false
                },
                enabled = !state.loading,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    if (register) stringResource(R.string.already_registered)
                    else stringResource(R.string.new_account)
                )
            }
        }
        if (com.example.cardfolio_beta.BuildConfig.DEBUG) {
            Spacer(Modifier.height(dimensionResource(R.dimen.space_14)))
            OutlinedButton(
                onClick = onDemo,
                enabled = !state.loading,
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        containerColor = colorResource(R.color.panel)
                    ),
            ) {
                Text(stringResource(R.string.try_demo))
            }
            Text(
                stringResource(R.string.demo_hint),
                color = Slate,
                fontSize = textDimension(R.dimen.text_caption),
            )
        }
    }
}
