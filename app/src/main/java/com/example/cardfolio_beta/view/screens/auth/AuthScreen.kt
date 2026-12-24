package com.example.cardfolio_beta.view.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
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
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Wordmark()
        Showcase(
            remember { listOf(135, 137, 138).map { deltaReignCards[it - 1] } },
            Modifier.height(if (register) 112.dp else 158.dp),
        )
        Pearl(Modifier.widthIn(max = 440.dp).fillMaxWidth()) {
            Text(
                if (register) "Create account" else "Welcome back",
                color = Ink,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
            )
            Text("Your Pokémon cards, in one place.", color = Slate, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            if (register)
                OutlinedTextField(
                    name,
                    { name = it },
                    Modifier.fillMaxWidth(),
                    label = { Text("Display name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    isError = name.isNotEmpty() && name.trim().length !in 2..60,
                )
            OutlinedTextField(
                email,
                { email = it },
                Modifier.fillMaxWidth(),
                label = { Text("Email address") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            OutlinedTextField(
                password,
                { password = it },
                Modifier.fillMaxWidth(),
                label = { Text("Password") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation =
                    if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { reveal = !reveal }) {
                        Text(if (reveal) "Hide" else "Show")
                    }
                },
            )
            if (register)
                Text(
                    "Name 2–60 characters. Password at least 8 characters, up to 72 bytes.",
                    color = Slate,
                    fontSize = 12.sp,
                )
            state.error?.let { Text(it, color = Berry, fontSize = 13.sp) }
            Spacer(Modifier.height(16.dp))
            Action(
                if (state.loading) "Connecting…" else if (register) "Create account" else "Sign in",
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
                Text(if (register) "Already registered? Sign in" else "New here? Create account")
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedButton(
            onClick = onDemo,
            enabled = !state.loading,
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
        ) {
            Text("Try demo  ›")
        }
        Text("Demo changes stay on this device.", color = Slate, fontSize = 12.sp)
    }
}
