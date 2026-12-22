package com.igcs.mobile

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Navy = Color(0xFF10264B)
private val Gold = Color(0xFFE8B64C)
private val Ink = Color(0xFF18243A)
private val Paper = Color(0xFFF5F7FB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IgcsApp() }
    }
}

private enum class Screen { HOME, ABOUT, PROGRAMMES, PARENTS, IGCSE_GUIDE, LEARNING_HUB, STUDY_PLANNER, FAQ, SIGN_IN, ACCOUNT, PRIVACY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IgcsApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var messageIsError by remember { mutableStateOf(false) }
    var session by remember { mutableStateOf<AuthSession?>(null) }
    val context = LocalContext.current
    val plannerPreferences = remember { context.getSharedPreferences("igcs_study_planner", Context.MODE_PRIVATE) }
    val defaultPlannerTasks = listOf(
        "Mathematics — Algebra: practise solving linear equations",
        "English — Reading: read a passage and write a short summary",
        "Biology — Cells: revise cell structures and their functions",
        "Chemistry — Atoms: review atomic structure and elements",
        "Physics — Motion: practise speed, distance and time questions",
        "Mathematics — Geometry: revise angles and shape properties",
        "Weekly review — correct mistakes and prepare next week's topics"
    )
    val plannerTasks = remember {
        mutableStateListOf<String>().apply {
            val saved = plannerPreferences.getString("study_topics", null)
            addAll(if (saved.isNullOrBlank()) defaultPlannerTasks else saved.split("\n").filter { it.isNotBlank() })
        }
    }
    val plannerCompleted = remember {
        mutableStateListOf<Boolean>().apply {
            repeat(plannerTasks.size) { index -> add(plannerPreferences.getBoolean("task_$index", false)) }
        }
    }
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    BackHandler(enabled = screen != Screen.HOME) {
        screen = Screen.HOME
        message = ""
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Gold, background = Paper)) {
        Scaffold(
            containerColor = Paper,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("IGCS", color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
                            Text("ONLINE TUTORING & STUDY SUPPORT", color = Navy.copy(alpha = 0.7f), fontSize = 9.sp, letterSpacing = 1.1.sp)
                        }
                    },
                    navigationIcon = {
                        if (screen != Screen.HOME) {
                            IconButton(
                                onClick = {
                                    screen = Screen.HOME
                                    message = ""
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back to home",
                                    tint = Navy
                                )
                            }
                        }
                    }
                )
            }
        ) { insets ->
            Column(
                modifier = Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (screen) {
                    Screen.HOME -> {
                        if (message.isNotBlank()) {
                            Text(message, color = if (messageIsError) Color(0xFFB3261E) else Color(0xFF167344), fontSize = 13.sp)
                        }
                        Text("Where Every Child Becomes a Genius.", color = Navy, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold)
                        Text("Quality online tutoring, thoughtful guidance and learning that builds confidence.", color = Ink, fontSize = 15.sp, lineHeight = 23.sp)
                        Box(
                            modifier = Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(22.dp)).padding(22.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("LEARN • GROW • ACHIEVE", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Big dreams begin with great learning.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = { screen = Screen.PROGRAMMES },
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Navy),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Explore programmes", fontWeight = FontWeight.Bold) }
                            }
                        }
                        SectionCard("About IGCS", "Discover our purpose, learning approach and online tutoring model.", Icons.Default.MenuBook) { screen = Screen.ABOUT }
                        SectionCard("Learning programmes", "Explore online tutoring pathways and learning support.", Icons.Default.MenuBook) { screen = Screen.PROGRAMMES }
                        SectionCard("Information for parents", "Understand how IGCS tutoring works and how families can support learning.", Icons.Default.Person) { screen = Screen.PARENTS }
                        SectionCard("What is IGCSE?", "Understand the qualification, subjects, exams and how to prepare.", Icons.Default.MenuBook) { screen = Screen.IGCSE_GUIDE }
                        SectionCard("Contact IGCS", "Send a question or tutoring enquiry to the IGCS owner by email.", Icons.Default.Person) { openIgcsOwnerEmail(context) }
                        SectionCard("Learning hub", "Try short practice questions and build a healthy study routine.", Icons.Default.MenuBook) { screen = Screen.LEARNING_HUB }
                        SectionCard("Study planner", "Create a simple weekly routine and track your study sessions.", Icons.Default.MenuBook) { screen = Screen.STUDY_PLANNER }
                        SectionCard("Common questions", "Find answers about online tutoring, programmes and family access.", Icons.Default.MenuBook) { screen = Screen.FAQ }
                        SectionCard("Existing family account", "Sign in to an account already registered with IGCS.", Icons.Default.Person) { screen = Screen.SIGN_IN }
                        SectionCard("Privacy information", "Read the current privacy preparation notice and its approval status.", Icons.Default.MenuBook) { screen = Screen.PRIVACY }
                        NoticeCard(
                            title = "Family registration is temporarily closed",
                            body = "IGCS is completing its privacy notice, contact-information and child-safeguarding review. New family registration, learner profiles and enquiries remain unavailable until that review is complete."
                        )
                        Text("IGCS is an online tutoring service. Lessons and support are delivered remotely.", color = Color.Gray, fontSize = 12.sp)
                    }

                    Screen.ABOUT -> {
                        Text("About IGCS", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("Imperial Genius Child School is an online tutoring service focused on helping children build knowledge, confidence and strong learning habits.", color = Ink, fontSize = 15.sp, lineHeight = 23.sp)
                        Box(
                            modifier = Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(20.dp)).padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("OUR MOTTO", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                                Text("Where Every Child Becomes a Genius.", color = Color.White, fontSize = 23.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        InfoCard("Learning with purpose", "Our programme pathways are designed to support children at different stages, from early learning foundations to primary learning support and secondary exam preparation.", "OUR APPROACH")
                        InfoCard("Confidence and progress", "IGCS aims to make learning clear and encouraging, helping learners strengthen understanding and develop more independent study habits.", "OUR PRIORITY")
                        InfoCard("Online tutoring", "IGCS operates online. Tutoring is delivered remotely; this app does not represent a physical school campus or walk-in location.", "HOW WE OPERATE")
                        NoticeCard("Programme arrangements", "Specific subjects, tutor availability, lesson schedules and fees must be confirmed directly by IGCS before a family makes an enrolment decision.")
                        OutlinedButton(onClick = { screen = Screen.PROGRAMMES }, modifier = Modifier.fillMaxWidth()) {
                            Text("View learning programmes")
                        }
                    }

                    Screen.PROGRAMMES -> {
                        Text("Learning programmes", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("Learning pathways designed to support each stage of a child's education.", color = Ink)
                        InfoCard("Early Learners", "Playful, guided support for early literacy, numeracy, communication and discovery.", "EARLY YEARS")
                        InfoCard("Primary Learning Support", "Structured support to strengthen core subjects, confidence and independent study habits.", "PRIMARY")
                        InfoCard("Secondary & Exam Preparation", "Subject-focused tutoring, revision strategies and guided preparation for assessments.", "SECONDARY")
                        InfoCard("Building strong foundations", "Early learning support can focus on recognising letters and sounds, early reading, number sense, counting, communication and curiosity through age-appropriate activities.", "EARLY LEARNERS")
                        InfoCard("Strengthening core skills", "Primary learning support can reinforce reading comprehension, writing, numeracy, problem-solving and the confidence to explain how an answer was reached.", "PRIMARY")
                        InfoCard("Preparing with confidence", "Secondary learners can benefit from topic review, structured revision, practice questions, identifying knowledge gaps and learning how to manage study time.", "SECONDARY")
                        InfoCard("Progress through feedback", "Helpful learning feedback identifies what is understood, what needs more practice and a practical next step. Specific progress reporting arrangements are confirmed by IGCS.", "LEARNING APPROACH")
                        NoticeCard(
                            title = "Programme availability",
                            body = "Subjects, tutor matching, lesson format, schedules and availability are confirmed directly by IGCS. Enquiry submissions are not currently open."
                        )
                        OutlinedButton(onClick = { screen = Screen.SIGN_IN }, modifier = Modifier.fillMaxWidth()) {
                            Text("Existing family account sign in")
                        }
                    }

                    Screen.PARENTS -> {
                        ParentInformationScreen(onContactOwner = { openIgcsOwnerEmail(context) })
                    }

                    Screen.IGCSE_GUIDE -> {
                        IgcsIGCSEGuideScreen(onContactOwner = { openIgcsOwnerEmail(context) })
                    }

                    Screen.LEARNING_HUB -> {
                        LearningHubScreen()
                    }

                    Screen.STUDY_PLANNER -> {
                        StudyPlannerScreen(
                            tasks = plannerTasks,
                            completed = plannerCompleted,
                            addTask = { task ->
                                plannerTasks.add(task)
                                plannerCompleted.add(false)
                                plannerPreferences.edit()
                                    .putString("study_topics", plannerTasks.joinToString("\n"))
                                    .putBoolean("task_${plannerTasks.lastIndex}", false)
                                    .apply()
                            },
                            removeTask = { index ->
                                if (index in plannerTasks.indices) {
                                    plannerTasks.removeAt(index)
                                    plannerCompleted.removeAt(index)
                                    val editor = plannerPreferences.edit().clear()
                                    editor.putString("study_topics", plannerTasks.joinToString("\n"))
                                    plannerCompleted.forEachIndexed { taskIndex, isDone ->
                                        editor.putBoolean("task_$taskIndex", isDone)
                                    }
                                    editor.apply()
                                }
                            },
                            saveCompletion = { index, checked ->
                                plannerCompleted[index] = checked
                                plannerPreferences.edit().putBoolean("task_$index", checked).apply()
                            },
                            resetCompletion = {
                                for (index in plannerCompleted.indices) {
                                    plannerCompleted[index] = false
                                    plannerPreferences.edit().putBoolean("task_$index", false).apply()
                                }
                            }
                        )
                    }

                    Screen.FAQ -> {
                        FaqScreen()
                    }

                    Screen.SIGN_IN -> {
                        Text("Family account sign in", color = Navy, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("Use the email address and password for your existing IGCS account.", color = Ink)
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it.trimStart(); message = "" },
                            label = { Text("Email address") },
                            supportingText = {
                                if (email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                                    Text("Enter a valid email address.")
                                }
                            },
                            isError = email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; message = "" },
                            label = { Text("Password") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                            enabled = !busy,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                TextButton(onClick = { passwordVisible = !passwordVisible }, enabled = !busy) {
                                    Text(if (passwordVisible) "Hide" else "Show")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            enabled = !busy && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() && password.isNotEmpty(),
                            onClick = {
                                busy = true
                                message = ""
                                scope.launch {
                                    when (val result = SupabaseAuthRepository.signIn(email.trim(), password)) {
                                        is AuthOutcome.SignedIn -> {
                                            session = result.session
                                            password = ""
                                            passwordVisible = false
                                            keyboardController?.hide()
                                            screen = Screen.ACCOUNT
                                            message = ""
                                        }
                                        is AuthOutcome.Failed -> {
                                            message = result.message
                                            messageIsError = true
                                        }
                                    }
                                    busy = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            if (busy) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Sign in")
                            }
                        }
                        if (message.isNotBlank()) {
                            Text(message, color = if (messageIsError) Color(0xFFB3261E) else Color(0xFF167344), fontSize = 13.sp)
                        }
                        NoticeCard(
                            title = "New family accounts are not open yet",
                            body = "The IGCS privacy information is still marked for owner review. This app does not collect new parent or child information until the policy and safeguarding requirements are approved."
                        )
                        Text("For account access problems, please use the official IGCS contact channel once it is published.", color = Color.Gray, fontSize = 12.sp)
                    }

                    Screen.PRIVACY -> {
                        Text("Privacy information", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        NoticeCard(
                            title = "Working draft — operational details still being completed",
                            body = "The IGCS operator has approved the privacy contact, collection of only information necessary for tutoring, parent or legal guardian authorisation before child registration, and requests by parents or guardians to correct or delete a child's information. The lawful basis, retention period and operational deletion procedure still need to be documented before family data collection opens."
                        )
                        InfoCard("Operator and contact", "IGCS is operated by Afolabi Medina, Imperial Genius. Parents and guardians can contact imperialgenius4@gmail.com with privacy questions or requests.", "PRIVACY CONTACT")
                        InfoCard("Information and purpose", "IGCS intends to collect only the minimum parent, guardian and learner information needed to arrange tutoring and respond to enquiries. The public enquiry form is currently disabled.", "COLLECTION STATUS")
                        InfoCard("Parent and guardian rights", "A parent or legal guardian must authorise a child's registration. Parents and guardians may request correction or deletion of a child's personal information by contacting imperialgenius4@gmail.com. IGCS must verify authority and complete a secure request process before this service opens.", "FAMILY SAFEGUARDS")
                        InfoCard("Storage and access", "Enquiry records are intended to be stored in the IGCS Supabase database with access limited to authorised administrators. Public and ordinary authenticated users currently cannot create enquiry records.", "DATA SECURITY")
                        Button(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://imperialgenius4-byte.github.io/Imperial-genius-/privacy.html")))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Open full privacy preparation notice") }
                        Text("This information is not legal advice and is not a final privacy policy. Please do not send personal or learner information through this app while registration and enquiries are closed.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                    }

                    Screen.ACCOUNT -> {
                        Text("Your IGCS account", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("Signed in as", color = Color.Gray, fontSize = 13.sp)
                        Text(session?.email.orEmpty(), color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        NoticeCard(
                            title = "Family services are not activated",
                            body = "Learner records, enrolment and family enquiries remain disabled while IGCS completes its privacy and safeguarding review. Signing in does not grant tutor or administrator permissions."
                        )
                        Text("For your security, this app keeps the sign-in session in memory only. You will need to sign in again after restarting the app.", color = Color.Gray, fontSize = 12.sp)
                        OutlinedButton(
                            enabled = !busy,
                            onClick = {
                                val activeSession = session
                                busy = true
                                message = ""
                                scope.launch {
                                    val revoked = activeSession?.let {
                                        SupabaseAuthRepository.signOut(it.accessToken)
                                    } ?: true
                                    session = null
                                    email = ""
                                    password = ""
                                    passwordVisible = false
                                    keyboardController?.hide()
                                    screen = Screen.HOME
                                    message = if (revoked) {
                                        "You have signed out securely."
                                    } else {
                                        "You have been signed out on this device. The server could not confirm session revocation; sign out again when online."
                                    }
                                    messageIsError = !revoked
                                    busy = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (busy) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Sign out")
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("IGCS • Online tutoring", color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    action: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = action),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(30.dp))
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(description, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String, category: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(category, color = Color(0xFF1D4F91), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(description, color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}

@Composable
private fun NoticeCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7E3))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Color(0xFF6A4D0B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(body, color = Color(0xFF594B2C), fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

private data class PracticeQuestion(
    val subject: String,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: Int,
    val explanation: String
)

@Composable
private fun LearningHubScreen() {
    val questions = remember {
        listOf(
            PracticeQuestion(
                "MATHEMATICS",
                "Solve: 2x + 5 = 17.",
                listOf("x = 5", "x = 6", "x = 7", "x = 11"),
                1,
                "Subtract 5 from both sides: 2x = 12. Divide by 2, so x = 6."
            ),
            PracticeQuestion(
                "MATHEMATICS",
                "A triangle has a base of 10 cm and a perpendicular height of 6 cm. What is its area?",
                listOf("16 cm²", "30 cm²", "60 cm²", "120 cm²"),
                1,
                "Area of a triangle = ½ × base × perpendicular height = ½ × 10 × 6 = 30 cm²."
            ),
            PracticeQuestion(
                "ENGLISH",
                "In the sentence “Although the rain was heavy, the match continued”, which words form the subordinate clause?",
                listOf("the match continued", "Although the rain was heavy", "the rain was", "the match"),
                1,
                "“Although the rain was heavy” cannot stand alone as a complete sentence in this context; it depends on the main clause."
            ),
            PracticeQuestion(
                "ENGLISH",
                "Choose the sentence written in the passive voice.",
                listOf("The class completed the experiment.", "The experiment was completed by the class.", "The class is completing the experiment.", "The class will complete the experiment."),
                1,
                "In the passive sentence, the subject receives the action: the experiment was completed."
            ),
            PracticeQuestion(
                "BIOLOGY",
                "Which word equation represents photosynthesis?",
                listOf("Glucose + oxygen → carbon dioxide + water", "Carbon dioxide + water → glucose + oxygen", "Oxygen + water → glucose + carbon dioxide", "Glucose + water → oxygen + carbon dioxide"),
                1,
                "Using light energy, plants convert carbon dioxide and water into glucose and oxygen."
            ),
            PracticeQuestion(
                "PHYSICS",
                "A cyclist travels 150 metres in 10 seconds. What is the average speed?",
                listOf("10 m/s", "15 m/s", "25 m/s", "1500 m/s"),
                1,
                "Average speed = distance ÷ time = 150 m ÷ 10 s = 15 m/s."
            ),
            PracticeQuestion(
                "CHEMISTRY",
                "Which subatomic particle has a negative electrical charge?",
                listOf("Proton", "Neutron", "Electron", "Nucleus"),
                2,
                "Electrons carry a negative charge. Protons are positive and neutrons have no electrical charge."
            ),
            PracticeQuestion(
                "BIOLOGY",
                "Which cell structure controls what enters and leaves the cell?",
                listOf("Cell membrane", "Cell wall", "Cytoplasm", "Vacuole"),
                0,
                "The cell membrane controls the movement of substances into and out of the cell."
            ),
            PracticeQuestion(
                "PHYSICS",
                "A 12 V supply is connected across a 4 Ω resistor. What current flows?",
                listOf("2 A", "3 A", "8 A", "48 A"),
                1,
                "Using V = I × R, current I = V ÷ R = 12 ÷ 4 = 3 A."
            ),
            PracticeQuestion(
                "MATHEMATICS",
                "A bag costs £80 and is reduced by 15%. What is the sale price?",
                listOf("£12", "£65", "£68", "£75"),
                2,
                "15% of £80 is £12. Subtract the reduction: £80 − £12 = £68."
            ),
            PracticeQuestion(
                "ENGLISH",
                "Choose the sentence with the apostrophe used correctly.",
                listOf("The students books are here.", "The student's books are here. (one student)", "The students's books are here.", "The student book's are here."),
                1,
                "For one student, the possessive form is student's. For several students, it would be students'."
            ),
            PracticeQuestion(
                "PHYSICS",
                "What is the SI unit of force?",
                listOf("Joule", "Watt", "Newton", "Pascal"),
                2,
                "Force is measured in newtons (N). A joule measures energy and a watt measures power."
            )
        )
    }
    val subjectOptions = listOf("All subjects") + questions.map { it.subject }.distinct()
    var selectedSubject by remember { mutableStateOf("All subjects") }
    val visibleQuestions = questions.filter { selectedSubject == "All subjects" || it.subject == selectedSubject }
    var questionIndex by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    val question = visibleQuestions[questionIndex]

    Text("Learning hub", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text("Practise core Mathematics, English and Science skills with short IGCSE-style questions and clear explanations. These are practice questions, not official exam papers.", color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
    InfoCard("A simple study routine", "1. Choose one topic.  2. Study for 20–25 minutes.  3. Take a short break.  4. Practise questions without looking at notes.  5. Review mistakes and try again.", "STUDY SMART")
    InfoCard("Make learning stick", "Explain a new idea in your own words, use examples, and revisit difficult topics over several days. Ask a trusted adult or tutor when something is unclear.", "LEARNING TIP")
    InfoCard("IGCSE exam technique", "Read each question carefully. Pay attention to command words: describe means give features, explain means give reasons, compare means show similarities and differences, and evaluate means make a judgement using evidence. Show your working in calculations and check units.", "EXAM SKILLS")
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("IGCSE-STYLE PRACTICE", color = Color(0xFF1D4F91), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("Choose a subject", color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subjectOptions.forEach { subjectName ->
                    OutlinedButton(
                        onClick = {
                            selectedSubject = subjectName
                            questionIndex = 0
                            selectedAnswer = null
                            score = 0
                            finished = false
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selectedSubject == subjectName) Navy else Color.White,
                            contentColor = if (selectedSubject == subjectName) Color.White else Navy
                        )
                    ) { Text(subjectName) }
                }
            }
            if (finished) {
                Text("Practice complete", color = Navy, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                val percentage = (score * 100) / visibleQuestions.size
                Text("You scored $score out of ${visibleQuestions.size} ($percentage%).", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        percentage == 100 -> "Excellent work! You answered every question correctly."
                        percentage >= 60 -> "Good progress. Review the explanations and keep practising."
                        else -> "Keep going. Review each explanation and try again — mistakes help us learn."
                    },
                    color = Ink,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Button(
                    onClick = {
                        questionIndex = 0
                        selectedAnswer = null
                        score = 0
                        finished = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Try again") }
            } else {
                Text("Question ${questionIndex + 1} of ${visibleQuestions.size} • ${question.subject}", color = Navy, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                LinearProgressIndicator(
                    progress = { (questionIndex + 1).toFloat() / visibleQuestions.size.toFloat() },
                    modifier = Modifier.fillMaxWidth(),
                    color = Gold,
                    trackColor = Paper
                )
                Text(question.prompt, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 23.sp)
                question.options.forEachIndexed { index, option ->
                    val chosen = selectedAnswer == index
                    OutlinedButton(
                        onClick = { if (selectedAnswer == null) selectedAnswer = index },
                        enabled = selectedAnswer == null,
                        modifier = Modifier.fillMaxWidth().selectable(
                            selected = chosen,
                            onClick = { if (selectedAnswer == null) selectedAnswer = index },
                            role = Role.RadioButton
                        ).semantics {
                            selected = chosen
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (chosen) Navy else Ink
                        )
                    ) {
                        Text(option)
                    }
                }
                if (selectedAnswer != null) {
                    val correct = selectedAnswer == question.correctAnswer
                    Text(
                        if (correct) "Correct!" else "Not quite. The correct answer is ${question.options[question.correctAnswer]}.",
                        color = if (correct) Color(0xFF167344) else Color(0xFFB3261E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(question.explanation, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
                    Button(
                        onClick = {
                            if (correct) score += 1
                            if (questionIndex == visibleQuestions.lastIndex) {
                                finished = true
                            } else {
                                questionIndex += 1
                                selectedAnswer = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (questionIndex == visibleQuestions.lastIndex) "See my score" else "Next question") }
                }
            }
        }
    }
    Text("Practice questions are for learning support and are not formal assessments or official exam questions.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
}

@Composable
private fun StudyPlannerScreen(
    tasks: MutableList<String>,
    completed: MutableList<Boolean>,
    addTask: (String) -> Unit,
    removeTask: (Int) -> Unit,
    saveCompletion: (Int, Boolean) -> Unit,
    resetCompletion: () -> Unit
) {
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    var subject by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    val doneCount = completed.count { it }
    val progress = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size.toFloat()

    Text("Study planner", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text("Plan the IGCSE topics you want to study, follow your weekly routine and tick off each topic as you complete it.", color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("ADD A STUDY TOPIC", color = Color(0xFF1D4F91), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject (e.g. Mathematics)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Topic to study (e.g. Algebra)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val cleanSubject = subject.trim()
                    val cleanTopic = topic.trim()
                    if (cleanSubject.isNotEmpty() && cleanTopic.isNotEmpty()) {
                        addTask("$cleanSubject — $cleanTopic")
                        subject = ""
                        topic = ""
                    }
                },
                enabled = subject.isNotBlank() && topic.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add to my study plan") }
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("YOUR WEEK", color = Color(0xFF1D4F91), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("$doneCount of ${tasks.size} topics completed", color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = Gold,
                trackColor = Paper
            )
            if (tasks.isEmpty()) {
                Text("Add your first subject and topic above to begin planning.", color = Ink, fontSize = 13.sp)
            }
            tasks.forEachIndexed { index, task ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(days[index % days.size], color = Color(0xFF1D4F91), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().toggleable(
                            value = completed.getOrElse(index) { false },
                            role = Role.Checkbox,
                            onValueChange = { saveCompletion(index, it) }
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = completed.getOrElse(index) { false },
                            onCheckedChange = null
                        )
                        Text(
                            task,
                            color = if (completed.getOrElse(index) { false }) Color.Gray else Ink,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    TextButton(
                        onClick = { removeTask(index) },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("Remove topic") }
                }
            }
            OutlinedButton(
                onClick = resetCompletion,
                modifier = Modifier.fillMaxWidth(),
                enabled = doneCount > 0
            ) { Text("Reset weekly checklist") }
        }
    }
    InfoCard("A simple study routine", "Choose a manageable topic, study for 20–25 minutes, take a short break, then practise questions. Revisit difficult topics during the week.", "STUDY SMART")
    Text("Your study plan is saved only on this device. It is not linked to an account or sent to IGCS. Parent progress sharing will be enabled only after IGCS completes its privacy and safeguarding approval.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
}
@Composable
private fun FaqScreen() {
    Text("Common questions", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text("Helpful information about IGCS and its online tutoring service.", color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
    InfoCard("Is IGCS a physical school?", "No. IGCS is an online tutoring service. Learning support is delivered remotely; there is no physical campus or walk-in school address represented by this app.", "ABOUT IGCS")
    InfoCard("What learning stages are supported?", "The programme overview covers Early Learners, Primary Learning Support, and Secondary & Exam Preparation. Specific subjects and learner suitability are confirmed by IGCS.", "PROGRAMMES")
    InfoCard("How are lessons arranged?", "Lesson format, tutor availability, schedules and any fees must be confirmed directly by IGCS before a family makes an enrolment decision.", "LESSON ARRANGEMENTS")
    InfoCard("Can a new family register in the app?", "Not yet. New family registration, learner profiles and enquiries are currently closed while IGCS completes its privacy and child-safeguarding review.", "FAMILY ACCESS")
    InfoCard("Can I sign in if I already have an account?", "Yes. The sign-in screen is for an existing IGCS family account. Signing in does not activate learner records, enrolment or tutor and administrator permissions.", "EXISTING ACCOUNTS")
    InfoCard("Does the Learning Hub replace tutoring?", "No. The practice quiz and study planner are general learning-support tools. They do not replace a tutor, formal assessment or official examination materials.", "LEARNING SUPPORT")
    NoticeCard("Contact information", "IGCS will publish confirmed contact and enrolment information when its family services are ready to open.")
}


private fun openIgcsOwnerEmail(context: Context) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:imperialgenius4@gmail.com")
        putExtra(Intent.EXTRA_SUBJECT, "Message to IGCS")
    }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    }
}

@Composable
private fun IgcsIGCSEGuideScreen(onContactOwner: () -> Unit) {
    Text("What is IGCSE?", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text("IGCSE means International General Certificate of Secondary Education. It is an internationally recognised qualification usually studied by secondary-school learners. It helps students build subject knowledge and prepare for further education.", color = Ink, fontSize = 15.sp, lineHeight = 23.sp)
    InfoCard("How does it work?", "Learners study a selection of subjects. Each subject has its own syllabus and assessment structure. Depending on the subject and exam board, assessment may include written examinations, practical work, coursework or other components.", "THE BASICS")
    InfoCard("Which subjects can I study?", "Common subject areas include Mathematics, English, Biology, Chemistry, Physics, ICT or Computer Science, Business Studies, Economics, Geography and languages. The exact subjects offered depend on the examination board and school or tutor arrangements.", "SUBJECTS")
    InfoCard("What are exam boards?", "Organisations such as Cambridge International and Pearson Edexcel provide their own syllabuses, subject specifications and examination arrangements. Always check the correct syllabus and exam-board requirements for your course.", "EXAM BOARDS")
    InfoCard("How should I prepare?", "Read the syllabus, make a realistic weekly study plan, learn one topic at a time, practise questions, review mistakes and use past papers from the correct exam board and examination session.", "STUDY PLAN")
    InfoCard("What do command words mean?", "State or identify means give a short answer. Describe means give features. Explain means give reasons. Compare means show similarities and differences. Evaluate means make a reasoned judgement using evidence.", "EXAM SKILLS")
    InfoCard("A useful reminder", "IGCSE is a qualification, not a single subject or one universal exam. Subject content, grading and assessment details vary by exam board and syllabus.", "REMEMBER")
    Button(onClick = onContactOwner, modifier = Modifier.fillMaxWidth()) {
        Text("Ask IGCS about IGCSE tutoring")
    }
    Text("For official syllabus details, check the website of the exam board named by your school or examination centre.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
}
 
@Composable
private fun ParentInformationScreen(onContactOwner: () -> Unit) {
    Text("Information for parents", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text(
        "A clear introduction to how Imperial Genius Child School supports learners online and how parents or guardians can stay involved.",
        color = Ink, fontSize = 15.sp, lineHeight = 23.sp
    )
    InfoCard(
        "1. Learning begins with the child",
        "IGCS offers online tutoring support for early learners, primary learners and secondary students preparing for examinations. The right learning pathway, subject focus and suitability are discussed with the parent or legal guardian before lessons are arranged.",
        "OUR APPROACH"
    )
    InfoCard(
        "2. Understand the learning goals",
        "Learning support can focus on strengthening foundations, explaining difficult topics, practising questions, improving study habits and preparing for assessments. A learner's needs and goals should guide the topics selected.",
        "LEARNING GOALS"
    )
    InfoCard(
        "3. Lessons take place online",
        "IGCS is an online tutoring service, not a physical school campus. Families should confirm the lesson platform, timetable, tutor availability, lesson length and any fees directly with IGCS before making arrangements.",
        "HOW TUTORING WORKS"
    )
    InfoCard(
        "4. Parents remain involved",
        "Parents and legal guardians are important partners in a child's learning. They can help provide a quiet study space, encourage a regular routine, discuss learning goals and contact IGCS when they have a question or concern.",
        "FAMILY SUPPORT"
    )
    InfoCard(
        "5. Practice and progress",
        "The app includes general IGCSE-style practice and a study planner. The planner is saved privately on the device and is not shared with IGCS. Formal tutor feedback, progress reports and parent access to learner records are not yet activated.",
        "PROGRESS AND FEEDBACK"
    )
    InfoCard(
        "6. Safe family arrangements",
        "New family registration, learner profiles and parent enquiries remain closed while IGCS completes its privacy and child-safeguarding arrangements. A parent or legal guardian must authorise a child's registration when the service opens.",
        "CHILD SAFEGUARDING"
    )
    InfoCard(
        "7. Contact the IGCS owner",
        "For questions about programmes, subjects, tutor availability, lesson arrangements or fees, parents can contact the IGCS owner by email. This opens the email app on your device; the app does not provide live chat.",
        "CONTACT"
    )
    Button(onClick = onContactOwner, modifier = Modifier.fillMaxWidth()) {
        Text("Email the IGCS owner")
    }
    Text(
        "Please do not email sensitive medical, financial or other private information. Use the official process once family registration and enquiries are approved.",
        color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp
    )
}

