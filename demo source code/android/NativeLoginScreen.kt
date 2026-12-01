package com.snivertech.nexusprm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NativeLoginScreen(
    company: String, address: String, serverError: String, submitting: Boolean,
    canRecover: Boolean, onSubmit: (String, String, Boolean) -> Unit,
    onRecover: () -> Unit, onChangeCompany: () -> Unit
) {
    var username by rememberSaveable(address) { mutableStateOf("") }
    // Passwords intentionally do not participate in saved-instance state.
    var password by remember(address) { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var remember by rememberSaveable(address) { mutableStateOf(false) }
    var validation by remember { mutableStateOf("") }
    val keyboard = LocalSoftwareKeyboardController.current
    val ink = Color(0xFF19354A)
    val muted = Color(0xFF64748B)
    fun submit() {
        if (submitting) return
        if (username.isBlank() || password.isEmpty()) {
            validation = "Enter your username and password."; return
        }
        validation = ""
        keyboard?.hide()
        onSubmit(username, password, remember)
        password = ""; visible = false
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFF5F8FC)).testTag("native-login")
        .verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 24.dp)) {
        Spacer(Modifier.height(12.dp))
        Surface(color = Color(0xFFE5F0FB), shape = RoundedCornerShape(18.dp), modifier = Modifier.size(60.dp)) {
            Box(contentAlignment = Alignment.Center) { ShellIcon("lock", NexusBlue, null, Modifier.size(28.dp)) }
        }
        Text("Welcome back", modifier = Modifier.padding(top = 22.dp), color = ink,
            fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
        Text("Sign in to $company", Modifier.padding(top = 8.dp, bottom = 28.dp), color = muted,
            fontSize = 15.sp, lineHeight = 22.sp)
        Surface(color = Color.White, shape = RoundedCornerShape(20.dp), shadowElevation = 1.dp) {
            Column(Modifier.padding(22.dp)) {
                Text("Your account", color = ink, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                OutlinedTextField(value = username, onValueChange = { username = it; validation = "" },
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp).testTag("login-username"),
                    label = { Text("Username") }, singleLine = true, enabled = !submitting,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next))
                OutlinedTextField(value = password, onValueChange = { password = it; validation = "" },
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp).testTag("login-password"),
                    label = { Text("Password") }, singleLine = true, enabled = !submitting,
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = { TextButton(onClick = { visible = !visible }, enabled = !submitting) {
                        Text(if (visible) "Hide" else "Show", fontSize = 12.sp)
                    } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Checkbox(checked = remember, onCheckedChange = { remember = it }, enabled = !submitting,
                        modifier = Modifier.testTag("login-remember"))
                    Text("Remember me", fontSize = 14.sp, color = ink)
                }
                val message = validation.ifBlank { serverError }
                if (message.isNotBlank()) Surface(color = Color(0xFFFFF0F0), shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
                    Text(message, Modifier.padding(12.dp).testTag("login-error"), color = Color(0xFFA52834), fontSize = 13.sp, lineHeight = 19.sp)
                }
                Button(onClick = { submit() }, enabled = !submitting,
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp).height(52.dp).testTag("login-submit"),
                    shape = RoundedCornerShape(12.dp)) {
                    if (submitting) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(if (submitting) "Signing in…" else "Sign in", fontWeight = FontWeight.SemiBold)
                }
                if (canRecover) TextButton(onClick = onRecover, enabled = !submitting,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp)) { Text("Forgot password?") }
            }
        }
        Text("Use your existing company account. Your access stays the same.",
            Modifier.padding(top = 24.dp), color = muted, fontSize = 12.sp, lineHeight = 18.sp)
        HorizontalDivider(Modifier.padding(top = 28.dp, bottom = 12.dp), color = Color(0xFFE1E9F1))
        Text(address.removePrefix("https://").removePrefix("http://").trimEnd('/'),
            color = muted, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        if (CompanySwitchEnabled) TextButton(onClick = onChangeCompany, enabled = !submitting, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Use a different company", fontSize = 13.sp)
        }
    }
}
