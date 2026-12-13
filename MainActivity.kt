package com.prosper.chat

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF20C77A)
private val Muted = Color(0xFF89958E)
private val Ink = Color(0xFF101512)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ProsperApp() }
    }
}

@Composable
private fun ProsperApp() {
    var tab by remember { mutableIntStateOf(0) }
    var dark by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val bg = if (dark) Color(0xFF080D0A) else Color(0xFFF3F6F4)
    val fg = if (dark) Color(0xFFF4F8F5) else Ink
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Green, background = bg, surface = Color(0xFF17201B)) else lightColorScheme(primary = Green, background = bg, surface = Color.White)) {
        Box(Modifier.fillMaxSize().background(bg)) {
            Box(Modifier.offset(x = 210.dp, y = (-90).dp).size(220.dp).blur(90.dp).background(Green.copy(alpha = .17f), CircleShape))
            Scaffold(containerColor = Color.Transparent, bottomBar = {
                GlassBar(tab, dark) { tab = it }
            }) { padding ->
                AnimatedContent(targetState = tab, label = "main-tabs") { page ->
                    when (page) {
                        0 -> HomeScreen(fg, dark, { openWhatsApp(context) }, { tab = it })
                        1 -> ChatsScreen(fg, dark, { openWhatsApp(context) })
                        2 -> PeopleScreen(fg, dark)
                        3 -> RemindersScreen(fg, dark)
                        else -> SettingsScreen(fg, dark, { dark = it })
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassBar(selected: Int, dark: Boolean, onSelect: (Int) -> Unit) {
    val items = listOf(
        Icons.Filled.Home to "Home", Icons.Filled.ChatBubbleOutline to "Chats",
        Icons.Filled.PeopleAlt to "People", Icons.Filled.NotificationsNone to "Reminders",
        Icons.Filled.Settings to "Settings"
    )
    Surface(
        Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
        shape = RoundedCornerShape(28.dp),
        color = if (dark) Color(0xDD202B25) else Color(0xEFFFFFFF),
        shadowElevation = 16.dp,
        border = BorderStroke(1.dp, if (dark) Color.White.copy(.12f) else Color.White)
    ) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 9.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            items.forEachIndexed { index, item ->
                Column(
                    Modifier.clip(RoundedCornerShape(16.dp)).clickable { onSelect(index) }.padding(horizontal = 9.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(item.first, item.second, tint = if (selected == index) Green else Muted, modifier = Modifier.size(22.dp))
                    Text(item.second, fontSize = 10.sp, color = if (selected == index) Green else Muted)
                }
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String, fg: Color) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp)) {
        Text(title, color = fg, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.7).sp)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun HomeScreen(fg: Color, dark: Boolean, open: () -> Unit, select: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(bottom = 88.dp).verticalScroll(rememberScrollState())) {
        Header("Good evening", "Your messages, your rhythm.", fg)
        Box(Modifier.padding(horizontal = 18.dp).fillMaxWidth().clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF17432E), Color(0xFF0D2118), Color(0xFF17251D))))
            .padding(22.dp)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(.13f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Forum, null, tint = Green, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("PROSPER CHAT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Your WhatsApp companion", color = Color.White.copy(.68f), fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text("A calmer way to\nstay connected.", color = Color.White, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(18.dp))
                Button(onClick = open, colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color(0xFF062113)), shape = RoundedCornerShape(18.dp)) {
                    Icon(Icons.Filled.Chat, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open WhatsApp", fontWeight = FontWeight.Bold)
                }
            }
        }
        SectionLabel("YOUR SPACE")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickTile("Quick replies", Icons.Filled.FlashOn, "Save message drafts", dark) { select(1) }
            QuickTile("People", Icons.Filled.PeopleAlt, "Chat shortcuts", dark) { select(2) }
            QuickTile("Reminders", Icons.Filled.NotificationsNone, "Follow up later", dark) { select(3) }
        }
        SectionLabel("PRIVACY FIRST")
        InfoCard(dark, "Your conversations stay yours", "PROSPER CHAT does not read WhatsApp's private chat database or bypass end-to-end encryption.", Icons.Filled.Shield)
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, Modifier.padding(start = 22.dp, top = 24.dp, bottom = 12.dp), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
}

@Composable
private fun QuickTile(title: String, icon: ImageVector, desc: String, dark: Boolean, click: () -> Unit) {
    Surface(Modifier.width(145.dp).height(126.dp).clickable { click() }, shape = RoundedCornerShape(23.dp),
        color = if (dark) Color(0xCC202B25) else Color(0xDFFFFFFF), tonalElevation = 3.dp) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = Green, modifier = Modifier.size(24.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(desc, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun InfoCard(dark: Boolean, title: String, body: String, icon: ImageVector) {
    Surface(Modifier.padding(horizontal = 18.dp).fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        color = if (dark) Color(0xCC202B25) else Color(0xDFFFFFFF), tonalElevation = 2.dp) {
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = Green, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(body, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
private fun ChatsScreen(fg: Color, dark: Boolean, open: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(bottom = 90.dp)) {
        Header("Chats", "Your WhatsApp, one tap away.", fg)
        InfoCard(dark, "Continue in WhatsApp", "Actual conversations stay inside the official WhatsApp app. PROSPER CHAT gives you a matching companion experience and handy tools.", Icons.Filled.ChatBubbleOutline)
        Spacer(Modifier.height(14.dp))
        Button(onClick = open, modifier = Modifier.padding(horizontal = 18.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color(0xFF062113))) { Text("Open WhatsApp") }
        SectionLabel("CHAT TOOLS")
        InfoCard(dark, "Quick replies", "Keep reusable message drafts here, then copy and send them in WhatsApp.", Icons.Filled.FlashOn)
        Spacer(Modifier.height(10.dp))
        InfoCard(dark, "Follow-up reminders", "Set a reminder to return to a conversation later.", Icons.Filled.Schedule)
    }
}

@Composable
private fun PeopleScreen(fg: Color, dark: Boolean) {
    var phone by remember { mutableStateOf("") }
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(bottom = 90.dp)) {
        Header("People", "Start a WhatsApp chat.", fg)
        OutlinedTextField(value = phone, onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' }.take(16) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp), label = { Text("Phone number with country code") },
            placeholder = { Text("+2348012345678") }, singleLine = true, shape = RoundedCornerShape(18.dp))
        Spacer(Modifier.height(12.dp))
        Button(onClick = { openNumber(context, phone) }, enabled = phone.count { it.isDigit() } >= 8,
            modifier = Modifier.padding(horizontal = 18.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color(0xFF062113))) {
            Text("Open conversation in WhatsApp")
        }
        Spacer(Modifier.height(18.dp))
        InfoCard(dark, "Your contacts stay private", "This first build uses only the number you enter. It does not upload your address book.", Icons.Filled.LockOpen)
    }
}

@Composable
private fun RemindersScreen(fg: Color, dark: Boolean) {
    var draft by remember { mutableStateOf("") }
    var items by remember { mutableStateOf(listOf<String>()) }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(bottom = 90.dp).verticalScroll(rememberScrollState())) {
        Header("Reminders", "A little nudge when you need it.", fg)
        OutlinedTextField(value = draft, onValueChange = { draft = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp), label = { Text("What should you follow up on?") },
            shape = RoundedCornerShape(18.dp))
        Button(onClick = { if (draft.isNotBlank()) { items = items + draft.trim(); draft = "" } },
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color(0xFF062113))) { Text("Add reminder") }
        items.forEach { item ->
            ListItem(headlineContent = { Text(item) }, leadingContent = { Icon(Icons.Filled.NotificationsNone, null, tint = Green) })
        }
        if (items.isEmpty()) InfoCard(dark, "Nothing pending", "Add a reminder when you want to remember a conversation.", Icons.Filled.EventAvailable)
    }
}

@Composable
private fun SettingsScreen(fg: Color, dark: Boolean, setDark: (Boolean) -> Unit) {
    var previews by remember { mutableStateOf(true) }
    var sounds by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(bottom = 90.dp).verticalScroll(rememberScrollState())) {
        Header("Settings", "Make the experience yours.", fg)
        SectionLabel("APPEARANCE")
        PreferenceRow("Dark appearance", "Use a deeper glass-inspired theme", dark, setDark)
        SectionLabel("NOTIFICATIONS")
        PreferenceRow("Notification previews", "Show previews in PROSPER CHAT", previews) { previews = it }
        PreferenceRow("Sounds", "Play app interaction sounds", sounds) { sounds = it }
        SectionLabel("ABOUT")
        InfoCard(dark, "PROSPER CHAT", "Version 1.0 • An independent WhatsApp companion. Not affiliated with WhatsApp or Apple.", Icons.Filled.Info)
    }
}

@Composable
private fun PreferenceRow(title: String, subtitle: String, checked: Boolean, change: (Boolean) -> Unit) {
    ListItem(headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
        supportingContent = { Text(subtitle, color = Muted, fontSize = 12.sp) },
        trailingContent = { Switch(checked = checked, onCheckedChange = change) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent))
}

private fun openWhatsApp(context: Context) {
    val intent = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
        ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/"))
    try { context.startActivity(intent) } catch (_: Exception) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.whatsapp.com/android/")))
    }
}

private fun openNumber(context: Context, phone: String) {
    val clean = phone.filter { it.isDigit() }
    if (clean.length >= 8) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$clean"))) } catch (_: Exception) { }
    }
}
