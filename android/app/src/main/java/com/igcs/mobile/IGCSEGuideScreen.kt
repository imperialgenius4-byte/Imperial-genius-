package com.igcs.mobile

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GuideNavy = Color(0xFF10264B)
private val GuideInk = Color(0xFF18243A)

@Composable
fun IGCSEGuideScreen(onContactOwner: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Your IGCSE starter guide", color = GuideNavy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(
            "New to IGCSE? Start here. This guide explains the qualification in simple language and gives you a practical way to begin learning.",
            color = GuideInk, fontSize = 15.sp, lineHeight = 23.sp
        )
        GuideCard(
            "What does IGCSE mean?",
            "IGCSE means International General Certificate of Secondary Education. It is a school-level qualification taken by learners in many countries. It is designed to assess knowledge, understanding and the ability to apply what you have learned."
        )
        GuideCard(
            "Who is it for?",
            "It is commonly studied by learners around ages 14–16, although the right age and course length depend on the learner, school and examination route. You do not need to know everything before you begin."
        )
        GuideCard(
            "What subjects can I study?",
            "Subject choices vary by school and examination board. Common options include Mathematics, English Language, Biology, Chemistry, Physics, Business Studies, Economics, Geography, History and Computer Science. Always check which subjects and syllabuses your chosen centre offers."
        )
        GuideCard(
            "How do IGCSE exams work?",
            "Assessment depends on the subject and examination board. A subject may use written papers, practical or coursework components, or a combination. Your syllabus explains the topics, assessment structure and rules for that subject."
        )
        GuideCard(
            "What are grades?",
            "The grading scale depends on the examination board and qualification route. Read the current syllabus and grading information for your exact subject and exam session rather than assuming every subject uses the same scale."
        )
        GuideCard(
            "How should I prepare?",
            "Start with the syllabus. Break it into small topics, learn one idea at a time, make short notes, practise questions, mark your work and review mistakes. Use past papers only for the correct subject, examination board and syllabus version."
        )
        GuideCard(
            "A simple weekly study plan",
            "1. Choose two topics to focus on.\n2. Study in short, focused sessions.\n3. Practise questions without looking at the answers.\n4. Check your work and write down mistakes.\n5. Revisit difficult topics later in the week.\n6. Take breaks and ask for help when you need it."
        )
        GuideCard(
            "What can IGCS help with?",
            "IGCS is an online tutoring service. Its programme overview includes early learning support, primary learning support, and secondary and exam preparation. Confirm the exact subjects, tutors, lesson arrangements and availability directly with IGCS."
        )
        GuideCard(
            "A useful reminder",
            "IGCS practice activities in this app are learning support, not official examination papers or a guarantee of an examination result. For official syllabus and exam information, use the website of your examination board or ask your school or exam centre."
        )
        Button(onClick = onContactOwner, modifier = Modifier.fillMaxWidth()) {
            Text("Message the IGCS owner")
        }
        Text(
            "This opens your email app to contact IGCS. It is not a live in-app chat yet.",
            color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp
        )
    }
}

@Composable
private fun GuideCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(title, color = GuideNavy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(body, color = GuideInk, fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}

fun openOwnerEmail(context: Context) {
    val intent = Intent(
        Intent.ACTION_SENDTO,
        Uri.parse("mailto:imperialgenius4@gmail.com?subject=Message%20for%20IGCS")
    )
    context.startActivity(Intent.createChooser(intent, "Contact IGCS"))
}
