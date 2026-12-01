package com.snivertech.nexusprm

import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch

val NexusBlue = Color(0xFF0F66AA)
val NexusDarkBlue = Color(0xFF085088)
private val Ink = Color(0xFF19354A)
private val Muted = Color(0xFF64748B)
private val Paper = Color(0xFFF5F8FC)
// Temporarily require clearing app data to choose another company URL.
internal const val CompanySwitchEnabled = false
// Restore the setup branding and explanatory text by enabling this flag.
private const val CompanySetupIntroEnabled = false

@Composable
fun NexusApp(
    selectedUrl: String?, company: String, user: String, title: String, currentUrl: String,
    menu: List<MenuEntry>, busy: Boolean, progress: Float, error: String?, webView: WebView?,
    canGoBack: Boolean, onConnect: (String) -> Unit, onNavigate: (String) -> Unit,
    onBack: () -> Unit, onRefresh: () -> Unit, onSwitch: () -> Unit, onPrint: () -> Unit,
    onMenuOpen: () -> Unit,
    loginPage: LoginPage? = null, signingIn: Boolean = false,
    onSignIn: (String, String, Boolean) -> Unit = { _, _, _ -> }, onForgotPassword: () -> Unit = {},
    drawerProfile: DrawerProfile = DrawerProfile()
) {
    if (selectedUrl == null) { CompanySetup(onConnect); return }
    if (loginPage != null && error == null) {
        Column(Modifier.fillMaxSize().background(Paper).navigationBarsPadding().imePadding()) {
            Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(NexusDarkBlue))
            NativeLoginScreen(company, selectedUrl, loginPage.error, signingIn,
                loginPage.forgot.isNotBlank(), onSignIn, onForgotPassword, {})
        }
        return
    }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var confirmSwitch by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf<MenuEntry?>(null) }
    var overflow by remember { mutableStateOf(false) }
    val close = { scope.launch { drawer.close() }; Unit }
    BackHandler(drawer.isOpen || canGoBack) { if (drawer.isOpen) close() else onBack() }

    ModalNavigationDrawer(drawerState = drawer, gesturesEnabled = drawer.isOpen, drawerContent = {
        ModalDrawerSheet(modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth(0.86f),
            drawerContainerColor = Color.White, drawerShape = RoundedCornerShape(0.dp),
            windowInsets = WindowInsets(0, 0, 0, 0)) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                DrawerHeader(company, drawerProfile)
                Spacer(Modifier.height(12.dp))
                if (menu.isEmpty()) Text(if (busy) "Loading your workspace…" else "Sign in to see your company menu.",
                    Modifier.padding(24.dp), color = Muted, style = MaterialTheme.typography.bodyMedium)
                MenuItems(menu, currentUrl) { entry ->
                    close()
                    if (entry.logout) confirmLogout = entry else onNavigate(entry.url)
                }
                if (menu.lastOrNull()?.isSection != true) DrawerDivider()
                DrawerSectionTitle("WORKSPACE")
                DrawerAction("Refresh page", "refresh") { close(); onRefresh() }
                DrawerAction("Print / save PDF", "print") { close(); onPrint() }
                if (CompanySwitchEnabled) DrawerAction("Change company", "company") { close(); confirmSwitch = true }
                Spacer(Modifier.weight(1f))
                Text("NexusPRM  •  1.0", Modifier.padding(24.dp).navigationBarsPadding(), color = Muted, fontSize = 12.sp)
            }
        }
    }) {
        Column(Modifier.fillMaxSize().background(Paper).navigationBarsPadding().imePadding()) {
            Row(Modifier.fillMaxWidth().background(NexusBlue).statusBarsPadding().height(64.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onMenuOpen(); scope.launch { drawer.open() } }) { ShellIcon("menu", Color.White, "Open menu") }
                Column(Modifier.weight(1f)) {
                    Text(company, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (user.isBlank()) "Company workspace" else title.ifBlank { user }, color = Color.White.copy(alpha = .8f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box {
                    IconButton(onClick = { overflow = true }) { ShellIcon("more", Color.White, "More options") }
                    DropdownMenu(expanded = overflow, onDismissRequest = { overflow = false }) {
                        DropdownMenuItem(text = { Text("Refresh") }, onClick = { overflow = false; onRefresh() })
                        if (CompanySwitchEnabled) DropdownMenuItem(text = { Text("Change company") }, onClick = { overflow = false; confirmSwitch = true })
                    }
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (webView != null) AndroidView(factory = { webView }, modifier = Modifier.fillMaxSize(), update = {
                    it.importantForAccessibility = if (busy || error != null || loginPage != null)
                        android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                    else android.view.View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
                })
                if (busy || error != null) {
                    Column(Modifier.fillMaxSize().background(Paper).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        if (busy) {
                            CircularProgressIndicator(color = NexusBlue, strokeWidth = 3.dp, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(24.dp))
                            Text("Opening your workspace", fontWeight = FontWeight.SemiBold, color = Ink)
                            Text(company, color = Muted, modifier = Modifier.padding(top = 8.dp))
                        } else {
                            ShellIcon("company", NexusBlue, null, Modifier.size(42.dp))
                            Text("Let’s get you connected", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.padding(top = 24.dp, bottom = 12.dp))
                            Text(error ?: "", color = Muted, style = MaterialTheme.typography.bodyMedium)
                            Button(onClick = onRefresh, modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) { Text("Try again") }
                            if (CompanySwitchEnabled) TextButton(onClick = { confirmSwitch = true }) { Text("Change website address") }
                        }
                    }
                }
                if (busy) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Color(0xFF82C8FF), trackColor = NexusDarkBlue)
            }
        }
    }
    if (CompanySwitchEnabled && confirmSwitch) AlertDialog(onDismissRequest = { confirmSwitch = false }, title = { Text("Change company?") },
        text = { Text("This clears this app’s saved website and sign-in session. Any unsaved work on this page will be lost.") },
        confirmButton = { TextButton(onClick = { confirmSwitch = false; onSwitch() }) { Text("Change company") } },
        dismissButton = { TextButton(onClick = { confirmSwitch = false }) { Text("Cancel") } })
    confirmLogout?.let { entry ->
        AlertDialog(onDismissRequest = { confirmLogout = null }, title = { Text("Sign out?") },
            text = { Text("You’ll stay connected to this company and can sign in again. Save any unfinished work first.") },
            confirmButton = { TextButton(onClick = { confirmLogout = null; onNavigate(entry.url) }) { Text("Sign out") } },
            dismissButton = { TextButton(onClick = { confirmLogout = null }) { Text("Cancel") } })
    }
}

@Composable
private fun CompanySetup(onConnect: (String) -> Unit) {
    var address by rememberSaveable { mutableStateOf("") }
    var issue by rememberSaveable { mutableStateOf<String?>(null) }
    var insecure by remember { mutableStateOf<String?>(null) }
    fun submit() {
        runCatching { CompanyUrl.normalize(address, allowHttp = BuildConfig.DEBUG) }.onSuccess {
            issue = null
            if (it.startsWith("http://")) insecure = it else onConnect(it)
        }.onFailure { issue = it.message }
    }
    Column(Modifier.fillMaxSize().background(Paper).systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(28.dp)) {
        Spacer(Modifier.height(32.dp))
        if (CompanySetupIntroEnabled) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(NexusBlue), contentAlignment = Alignment.Center) {
                    Text("N", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
                Text("NexusPRM", Modifier.padding(start = 12.dp), fontSize = 20.sp, color = Ink, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(56.dp))
            Text("YOUR WORK. CONNECTED.", color = NexusBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("One workspace.\nYour company.", Modifier.padding(top = 14.dp), fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Enter your company’s Nexus website to get started", Modifier.padding(top = 16.dp, bottom = 32.dp), color = Muted, fontSize = 15.sp, lineHeight = 23.sp)
        }
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp) {
            Column(Modifier.padding(22.dp)) {
                Text("NEXUS Site", fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = Ink)
                OutlinedTextField(value = address, onValueChange = { address = it; issue = null },
                    label = { Text("Url") }, placeholder = { Text("nexus.yourcompany.com") },
                    singleLine = true, isError = issue != null,
                    supportingText = { Text(issue ?: "Use the address provided by your administrator.") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { submit() }),
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 18.dp))
                Button(onClick = { submit() }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(52.dp), shape = RoundedCornerShape(12.dp)) {
                    Text("Connect to workspace", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (CompanySetupIntroEnabled) {
            Row(Modifier.padding(top = 24.dp), verticalAlignment = Alignment.Top) {
                ShellIcon("lock", Muted, null, Modifier.size(18.dp))
                Text("Sign in with your existing company account on the next screen.", Modifier.padding(start = 10.dp), fontSize = 12.sp, lineHeight = 18.sp, color = Muted)
            }
        }
        Spacer(Modifier.height(40.dp))
    }
    insecure?.let { url ->
        AlertDialog(onDismissRequest = { insecure = null }, title = { Text("Use an HTTP connection?") },
            text = { Text("This address doesn’t encrypt your connection. Use HTTPS for company accounts. Continue only for a trusted local development or internal network.") },
            confirmButton = { TextButton(onClick = { insecure = null; onConnect(url) }) { Text("Continue") } },
            dismissButton = { TextButton(onClick = { insecure = null }) { Text("Edit address") } })
    }
}

@Composable
private fun DrawerHeader(company: String, profile: DrawerProfile) {
    Box(Modifier.fillMaxWidth().background(NexusBlue)) {
        Column(Modifier.statusBarsPadding().padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 42.dp)) {
            Text(company, color = Color.White, fontSize = 24.sp, lineHeight = 30.sp,
                fontWeight = FontWeight.Bold)
            Text(profile.username.ifBlank { "Your company workspace" }, color = Color.White,
                fontSize = 19.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp))
            if (profile.username.isNotBlank()) {
                Text(profile.fullName.ifBlank { "Full name not set" }, color = Color.White.copy(alpha = .95f),
                    fontSize = 15.sp, modifier = Modifier.padding(top = 6.dp))
                Text(profile.designation.ifBlank { "Designation not set" }, color = Color.White.copy(alpha = .8f),
                    fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
            }
        }
        Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(24.dp)) {
            val wave = Path().apply {
                moveTo(0f, size.height * .35f)
                cubicTo(size.width * .5f, size.height * 1.7f, size.width * .55f, -size.height * .55f, size.width, size.height * .35f)
                lineTo(size.width, size.height); lineTo(0f, size.height); close()
            }
            drawPath(wave, Color.White)
        }
    }
}

@Composable
private fun MenuItems(items: List<MenuEntry>, currentUrl: String, onClick: (MenuEntry) -> Unit) {
    items.forEachIndexed { index, item ->
        if (item.isSection) {
            if (index == 0 || !items[index - 1].isSection) DrawerDivider()
            DrawerSectionTitle(item.label)
            MenuItems(item.children, currentUrl, onClick)
            DrawerDivider()
        } else {
            DrawerAction(item.label, menuIcon(item.label, item.logout), currentUrl == item.url) { onClick(item) }
            if (item.children.isNotEmpty()) MenuItems(item.children, currentUrl, onClick)
        }
    }
}

private val MenuEntry.isSection: Boolean get() = url.isBlank() && children.isNotEmpty()

// This file is a demo excerpt. The rest of the implementation is private.
