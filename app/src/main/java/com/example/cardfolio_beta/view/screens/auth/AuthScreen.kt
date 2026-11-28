package com.example.cardfolio_beta.view.screens.auth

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
fun AuthScreen(state: AuthUiState, onLogin: (String, String) -> Unit, onRegister: (String, String, String) -> Unit) {
    var registerMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(Navy).padding(24.dp),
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
                state.error?.let { Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp) }
                Button(
                    onClick = {
                        if (registerMode) onRegister(name, email, password) else onLogin(email, password)
                    },
                    enabled = !state.loading && email.isNotBlank() && password.isNotBlank() && (!registerMode || name.isNotBlank()),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (state.loading) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Navy, strokeWidth = 2.dp)
                    else Text(if (registerMode) "Create Account" else "Sign In", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { registerMode = !registerMode }) {
                    Text(if (registerMode) "Already have an account? Sign in" else "New to Cardfolio? Create account", color = Gold)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("A personal space for your Pokémon TCG collection.", color = Muted, fontSize = 11.sp)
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
