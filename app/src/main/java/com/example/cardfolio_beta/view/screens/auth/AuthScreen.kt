package com.example.cardfolio_beta.view.screens.auth

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardfolio_beta.viewmodel.AuthUiState

private val Navy = Color(0xFF101827)
private val Panel = Color(0xFF1C293B)
private val Gold = Color(0xFFFFC857)
private val Muted = Color(0xFF9CA8B8)

@Composable
fun AuthScreen(state: AuthUiState, onDemo: () -> Unit, onLogin: (String, String) -> Unit, onRegister: (String, String, String) -> Unit) {
    var registerMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(Navy).safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("CARDFOLIO", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
        Spacer(Modifier.height(12.dp))
        Text(if (registerMode) "Create your account" else "Welcome back.", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Your Collection, Your Story.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (registerMode) AuthField(name, { name = it }, "Full name")
                AuthField(email, { email = it }, "Email address", KeyboardType.Email)
                AuthField(password, { password = it }, "Password", KeyboardType.Password, true)
                if (registerMode) Text("Name 2–60 characters · Password 8+ characters, up to 72 bytes", color = Muted, fontSize = 12.sp)
                state.error?.let { Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp) }
                Button(
                    onClick = {
                        if (registerMode) onRegister(name, email, password) else onLogin(email, password)
                    },
                    enabled = !state.loading && android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() &&
                        password.isNotEmpty() && (!registerMode || (name.trim().length in 2..60 &&
                        password.length >= 8 && password.toByteArray().size <= 72)),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (state.loading) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Navy, strokeWidth = 2.dp)
                    else Text(if (registerMode) "Create Account" else "Sign In", fontWeight = FontWeight.Bold)
                }
                TextButton(enabled = !state.loading, onClick = { registerMode = !registerMode }) {
                    Text(if (registerMode) "Already have an account? Sign in" else "New to Cardfolio? Create account", color = Gold)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedButton(onClick = onDemo, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
            Text("Try demo", color = Gold)
        }
        Text("Demo changes stay on this device.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun AuthField(value: String, onValueChange: (String) -> Unit, label: String, keyboard: KeyboardType = KeyboardType.Text, password: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedBorderColor = Gold, unfocusedBorderColor = Muted,
            focusedLabelColor = Gold, unfocusedLabelColor = Muted,
            cursorColor = Gold
        )
    )
}
