package com.igcs.learning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

private const val URL = "https://dywutidgzmwgwigeisxp.supabase.co"
private const val KEY = "sb_publishable_W_YJl7MKcAT3RpxlzvXx9w_eIbxjIW-"
private val client = OkHttpClient()
private val media = "application/json".toMediaType()
private val navy = Color(0xFF102B4E)
private val gold = Color(0xFFE6B84B)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { IGCSApp() } }
}

@Composable
fun IGCSApp() {
 var email by remember { mutableStateOf("") }
 var password by remember { mutableStateOf("") }
 var name by remember { mutableStateOf("") }
 var token by remember { mutableStateOf<String?>(null) }
 var role by remember { mutableStateOf("parent") }
 var registering by remember { mutableStateOf(false) }
 var busy by remember { mutableStateOf(false) }
 var note by remember { mutableStateOf("Online tutoring. Personal guidance. Bright futures.") }
 var page by remember { mutableIntStateOf(0) }
 var child by remember { mutableStateOf("") }
 var age by remember { mutableStateOf("") }
 val scope = rememberCoroutineScope()
 MaterialTheme(colorScheme = lightColorScheme(primary = navy, secondary = gold)) {
  Scaffold(containerColor = Color(0xFFF5F7FB), bottomBar = {
   if (token != null) NavigationBar { listOf("Home","Learn","Account").forEachIndexed { i,s -> NavigationBarItem(selected=page==i,onClick={page=i},icon={},label={Text(s)}) } }
  }) { padding ->
   if (token == null) LazyColumn(Modifier.fillMaxSize().padding(padding).padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally) {
    item { Spacer(Modifier.height(32.dp)); Box(Modifier.size(76.dp).background(navy,RoundedCornerShape(22.dp)),Alignment.Center){Text("✦",color=gold,style=MaterialTheme.typography.displayMedium)}; Text("IGCS",style=MaterialTheme.typography.displaySmall,color=navy,fontWeight=FontWeight.Black); Text("WHERE EVERY CHILD BECOMES A GENIUS",color=navy); Spacer(Modifier.height(24.dp)); Text(if(registering)"Create family account" else "Welcome back",style=MaterialTheme.typography.headlineSmall,color=navy); Text(note,color=Color.Gray); Spacer(Modifier.height(16.dp)) }
    if(registering) item { OutlinedTextField(name,{name=it},label={Text("Parent / guardian name")},modifier=Modifier.fillMaxWidth()) }
    item { OutlinedTextField(email,{email=it},label={Text("Email address")},modifier=Modifier.fillMaxWidth()); OutlinedTextField(password,{password=it},label={Text("Password (8+ characters)")},visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth()); Spacer(Modifier.height(16.dp)); Button(enabled=!busy,onClick={
     if(!email.contains("@") || password.length<8 || (registering && name.isBlank())) { note="Enter a valid email, password and required name."; return@Button }
     busy=true
     scope.launch { val result=withContext(Dispatchers.IO){authenticate(email.trim(),password,if(registering)name else null)}; busy=false
      if(result.first!=null){token=result.first;role=result.second;note="Securely signed in."} else note=result.third ?: "Account created. Verify your email, then sign in."
     }
    },modifier=Modifier.fillMaxWidth().height(52.dp)){Text(if(busy)"Please wait…" else if(registering)"Create account" else "Sign in")}
    TextButton(onClick={registering=!registering;note="Your family account is protected by Supabase authentication."}){Text(if(registering)"Already registered? Sign in" else "New to IGCS? Create a parent account")} }
   }
   else when(page) {
    0 -> LazyColumn(Modifier.fillMaxSize().padding(padding).padding(22.dp)) {
     item { Text("IGCS",color=navy,fontWeight=FontWeight.Bold); Text("Hello, "+email.substringBefore("@"),style=MaterialTheme.typography.headlineMedium,color=navy,fontWeight=FontWeight.Bold); Text("Your learning journey starts here.",color=Color.Gray); Spacer(Modifier.height(20.dp)); Card(colors=CardDefaults.cardColors(containerColor=navy),shape=RoundedCornerShape(22.dp)){Column(Modifier.padding(22.dp)){Text("WHERE EVERY CHILD",color=gold,fontWeight=FontWeight.Bold);Text("BECOMES A GENIUS.",color=Color.White,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Black);Text("Learn. Grow. Achieve.",color=Color.White)}}; Spacer(Modifier.height(20.dp)); Text("Family workspace",style=MaterialTheme.typography.titleLarge,color=navy); Text(if(role=="admin")"Administrator account verified." else if(role=="tutor")"Tutor workspace account." else "Manage learner profiles and explore online tutoring.",color=Color.DarkGray) }
    }
    1 -> LazyColumn(Modifier.fillMaxSize().padding(padding).padding(22.dp)) {
     item { Text("Learning programmes",style=MaterialTheme.typography.headlineMedium,color=navy,fontWeight=FontWeight.Bold); Text("Online support for every stage.",color=Color.Gray); Spacer(Modifier.height(16.dp)) }
     item { Course("Early Learners","Early literacy, numeracy, communication and discovery.","EARLY YEARS") }
     item { Course("Primary Learning Support","Core subjects, confidence and independent study habits.","PRIMARY") }
     item { Course("Secondary & Exam Preparation","Subject support, revision strategies and assessment preparation.","SECONDARY") }
     item { Text("Contact IGCS to confirm subjects, lesson format and availability.",color=Color.Gray) }
    }
    else -> LazyColumn(Modifier.fillMaxSize().padding(padding).padding(22.dp)) {
     item { Text("My account",style=MaterialTheme.typography.headlineMedium,color=navy,fontWeight=FontWeight.Bold); Text(email); Text("Account type: "+role); Spacer(Modifier.height(20.dp)) }
     if(role=="parent") item { Text("Add learner profile",style=MaterialTheme.typography.titleLarge,color=navy); OutlinedTextField(child,{child=it},label={Text("Child's first name")},modifier=Modifier.fillMaxWidth()); OutlinedTextField(age,{age=it},label={Text("Child's age")},modifier=Modifier.fillMaxWidth()); Button(enabled=!busy,onClick={
      val a=age.toIntOrNull()
      if(child.isBlank()||a==null||a !in 2..19){note="Enter a name and age from 2 to 19.";return@Button}
      busy=true; scope.launch { val ok=withContext(Dispatchers.IO){addChild(token!!,child,a)};busy=false;note=if(ok)"Learner profile saved securely." else "Profile save needs the IGCS database migration. See setup file in the repository." }
     }){Text("Save learner profile")}; Text(note,color=Color.Gray) }
     item { Spacer(Modifier.height(20.dp)); OutlinedButton(onClick={token=null;email="";password="";page=0},modifier=Modifier.fillMaxWidth()){Text("Sign out")} }
    }
   }
  }
 }
}

@Composable private fun Course(title:String,detail:String,stage:String){
 Card(Modifier.fillMaxWidth().padding(bottom=12.dp),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=Color.White)){Column(Modifier.padding(18.dp)){Text(stage,color=Color(0xFF1D4F91),fontWeight=FontWeight.Bold);Text(title,style=MaterialTheme.typography.titleLarge,color=navy,fontWeight=FontWeight.Bold);Text(detail,color=Color.DarkGray);Text("ONLINE TUTORING",color=Color(0xFF1D4F91))}}
}

private fun authenticate(email:String,password:String,name:String?):Triple<String?,String,String?> = try {
 val body=JSONObject().put("email",email).put("password",password)
 val path=if(name!=null)"/auth/v1/signup" else "/auth/v1/token?grant_type=password"
 if(name!=null)body.put("data",JSONObject().put("full_name",name).put("account_type","parent"))
 val req=Request.Builder().url(URL+path).addHeader("apikey",KEY).post(body.toString().toRequestBody(media)).build()
 client.newCall(req).execute().use { r ->
  val raw=r.body?.string().orEmpty();val obj=JSONObject(raw)
  if(!r.isSuccessful)Triple(null,"parent",obj.optString("msg",obj.optString("message","Authentication failed.")))
  else {val access=obj.optString("access_token");val user=obj.optJSONObject("user");val userRole=user?.optJSONObject("app_metadata")?.optString("role","parent")?:"parent";if(access.isBlank())Triple(null,"parent","Account created. Verify your email, then sign in.")else Triple(access,userRole,null)}
 }
} catch(e:Exception){Triple(null,"parent",e.message?:"Network error.")}

private fun addChild(token:String,name:String,age:Int):Boolean=try{
 val body=JSONObject().put("child_name",name).put("age",age)
 val req=Request.Builder().url(URL+"/rest/v1/igcs_children").addHeader("apikey",KEY).addHeader("Authorization","Bearer "+token).addHeader("Content-Type","application/json").addHeader("Prefer","return=minimal").post(body.toString().toRequestBody(media)).build()
 client.newCall(req).execute().use{it.isSuccessful}
}catch(_:Exception){false}
