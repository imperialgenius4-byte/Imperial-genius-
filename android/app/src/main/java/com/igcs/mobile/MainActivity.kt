package com.igcs.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

private val Navy = Color(0xFF10264B)
private val Gold = Color(0xFFE8B64C)
private val Ink = Color(0xFF18243A)
private val client = OkHttpClient()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IgcsApp() }
    }
}

@Composable
fun IgcsApp() {
    var page by remember { mutableStateOf("home") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    var signedIn by remember { mutableStateOf(false) }
    var accessToken by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Gold, background = Color(0xFFF5F7FB))) {
        Scaffold(containerColor = Color(0xFFF5F7FB), topBar = {
            Row(Modifier.fillMaxWidth().background(Navy).padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                if (page != "home") Icon(Icons.Default.ArrowBack, "Back", tint = Color.White, modifier = Modifier.clickable { page = "home" }.padding(end = 12.dp))
                Column {
                    Text("IGCS", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text("IMPERIAL GENIUS CHILD SCHOOL", color = Gold, fontSize = 9.sp, letterSpacing = 1.3.sp)
                }
                Spacer(Modifier.weight(1f))
                Text(if (signedIn) "ACCOUNT" else "LEARN • GROW • EXCEL", color = Color.White, fontSize = 10.sp)
            }
        }) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (page) {
                    "home" -> {
                        Spacer(Modifier.height(8.dp))
                        Text("Your child’s bright future starts here.", color = Navy, fontSize = 29.sp, fontWeight = FontWeight.Bold, lineHeight = 35.sp)
                        Text("Quality online tutoring, supportive tutors and learning that builds confidence.", color = Ink, fontSize = 15.sp, lineHeight = 23.sp)
                        Box(Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(22.dp)).padding(22.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("WHERE EVERY CHILD BECOMES A GENIUS", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Learn with purpose. Achieve with confidence.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Button(onClick = { page = "signup" }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy), modifier = Modifier.fillMaxWidth()) { Text("Get started", fontWeight = FontWeight.Bold) }
                            }
                        }
                        SectionCard("Parent & guardian", "Create an account and manage your learner’s journey.", Icons.Default.Person) { page = "signup" }
                        SectionCard("Learning programmes", "Explore guided online learning and tutoring.", Icons.Default.MenuBook) { page = "programmes" }
                        SectionCard("Tutor access", "A dedicated space for the IGCS teaching team.", Icons.Default.School) { page = "login" }
                        SectionCard("Administrator", "Secure staff access to operational tools.", Icons.Default.Shield) { page = "login" }
                        Text("Online tutoring service • Learn from wherever you are.", color = Color.Gray, fontSize = 12.sp)
                    }
                    "programmes" -> {
                        Text("Learning programmes", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("Structured support designed around each learner’s goals.", color = Ink)
                        listOf("Primary learning support" to "Build strong foundations in literacy, numeracy and core subjects.", "Secondary school support" to "Subject-focused teaching, practice and confidence building.", "Exam preparation" to "Focused revision, guided practice and exam-readiness support.", "Personalised tutoring" to "Learning support shaped around individual needs and progress.").forEach { (title, desc) -> InfoCard(title, desc) }
                        Text("Programme availability and tutor assignments are confirmed by IGCS.", color = Color.Gray, fontSize = 12.sp)
                        Button(onClick = { page = "signup" }, modifier = Modifier.fillMaxWidth()) { Text("Create parent account") }
                    }
                    "signup", "login" -> {
                        Text(if (page == "signup") "Create your parent account" else "Sign in to IGCS", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("Use your email to access the IGCS learning platform.", color = Ink)
                        if (page == "signup") OutlinedTextField(fullName, { fullName = it }, label = { Text("Parent / guardian name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(email, { email = it }, label = { Text("Email address") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(password, { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                        Button(enabled = !busy && email.contains("@") && password.length >= 6, onClick = {
                            busy = true; notice = ""
                            scope.launch {
                                val result = withContext(Dispatchers.IO) { authenticate(email.trim(), password, page == "signup", fullName.trim()) }
                                busy = false
                                notice = result.first
                                signedIn = result.second
                                if (signedIn) page = "account"
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Please wait…" else if (page == "signup") "Create account" else "Sign in") }
                        TextButton(onClick = { page = if (page == "signup") "login" else "signup"; notice = "" }) { Text(if (page == "signup") "Already registered? Sign in" else "New to IGCS? Create an account") }
                        if (notice.isNotBlank()) Text(notice, color = if (signedIn) Color(0xFF167344) else Color(0xFFB3261E), fontSize = 13.sp)
                        Text("Account creation is protected by IGCS privacy and consent requirements. Child records and enrolment are not enabled until the approved safeguarding and privacy setup is complete.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                    "account" -> {
                        Text("Welcome to IGCS", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        InfoCard("Parent account", "You are signed in. Your secure session is active for this app session.")
                        InfoCard("Learner profiles", "Learner profile creation remains paused until IGCS approves its child-data privacy notice and consent process.")
                        InfoCard("Next step", "Contact IGCS through its official verified channel for programme availability and enrolment.")
                        OutlinedButton(onClick = { signedIn = false; accessToken = ""; page = "home" }, modifier = Modifier.fillMaxWidth()) { Text("Sign out") }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = action), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) { Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(description, color = Ink, fontSize = 13.sp) }
        }
    }
}
@Composable
private fun InfoCard(title: String, description: String) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(description, color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}

private fun authenticate(email: String, password: String, signup: Boolean, name: String): Triple<String, Boolean, String> {
    return try {
        val endpoint = if (signup) "/auth/v1/signup" else "/auth/v1/token?grant_type=password"
        val payload = JSONObject().put("email", email).put("password", password)
        if (signup && name.isNotBlank()) payload.put("data", JSONObject().put("full_name", name))
        val body = payload.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder().url(BuildConfig.SUPABASE_URL + endpoint)
            .addHeader("apikey", BuildConfig.SUPABASE_KEY).addHeader("Content-Type", "application/json").post(body).build()
        client.newCall(request).execute().use { response ->
            val json = JSONObject(response.body?.string().orEmpty())
            if (response.isSuccessful) {
                if (signup && !json.has("access_token")) Triple("Check your email to confirm your account.", false, "")
                else Triple("Signed in successfully.", true, json.optString("access_token"))
            } else {
                val message = json.optString("msg", json.optString("message", json.optString("error_description", "Request failed. Check your details and try again.")))
                Triple(message.take(180), false, "")
            }
        }
    } catch (_: Exception) { Triple("Could not connect. Check your internet connection and try again.", false, "") }
}
