package com.example.cardfolio_beta.view.screens.profile

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardfolio_beta.viewmodel.AuthUiState

private val Navy = Color(0xFF101827)
private val Panel = Color(0xFF1C293B)
private val Gold = Color(0xFFFFC857)
private val Muted = Color(0xFF9CA8B8)

@Composable
fun ProfileScreen(
    state: AuthUiState,
    owned: Int, wanted: Int,
    onSave: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = state.user
    var name by remember(user?.name) { mutableStateOf(user?.name.orEmpty()) }

    Column(
        modifier.fillMaxSize().background(Navy).imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("MY ACCOUNT", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("Your Profile", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(84.dp).background(Navy, CircleShape), contentAlignment = Alignment.Center) {
                    Text(user?.name?.firstOrNull()?.uppercase() ?: "C", color = Gold, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Text(user?.name ?: "Collector", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(user?.email.orEmpty(), color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Surface(color = Navy, shape = RoundedCornerShape(50)) {
                    Text((user?.role ?: "user").uppercase(), color = Gold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("$owned collected   ·   $wanted on wishlist", color = Gold)
        user?.createdAt?.let { Text("Member since ${it.take(10)}", color = Muted) }
        if (user?.id == 0L) Text("Demo profile · Local changes only", color = Muted)
        Text("PERSONAL INFORMATION", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Display name") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedBorderColor = Gold, unfocusedBorderColor = Muted,
                focusedLabelColor = Gold, unfocusedLabelColor = Muted, cursorColor = Gold
            )
        )
        OutlinedTextField(
            value = user?.email.orEmpty(),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email address") },
            enabled = false,
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        Button(
            onClick = { onSave(name) },
            enabled = !state.loading && name.trim().length in 2..60 && name.trim() != user?.name,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy),
            shape = RoundedCornerShape(12.dp)
        ) { Text(if (state.loading) "Saving..." else "Save Changes", fontWeight = FontWeight.Bold) }
        state.message?.let { Text(it, color = Gold, fontSize = 12.sp) }
        state.error?.let { Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp) }

        OutlinedButton(
            onClick = onLogout, enabled = !state.loading,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF8A80))
        ) { Text("Sign Out") }
        Text("CARDFOLIO • PERSONAL COLLECTION MANAGER", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
    }
}
