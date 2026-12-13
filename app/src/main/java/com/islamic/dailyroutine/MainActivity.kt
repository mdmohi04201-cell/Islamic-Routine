package com.islamic.dailyroutine

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

val EmeraldGreen = Color(0xFF0F5132)
val SoftGold = Color(0xFFD4AF37)
val OffWhite = Color(0xFFF8F9FA)
val DarkMidnight = Color(0xFF0D1117)
val DarkCard = Color(0xFF1E262C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IslamicRoutineApp() }
    }
}

data class TaskItem(val id: Int, val title: String, val time: String, var isDone: Boolean = false)
data class QazaItem(val id: Int, val prayerName: String, val date: String, var isCompleted: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicRoutineApp() {
    var isDarkMode by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    var isFocusLocked by remember { mutableStateOf(false) }
    var focusSecondsLeft by remember { mutableStateOf(0) }

    LaunchedEffect(isFocusLocked, focusSecondsLeft) {
        if (isFocusLocked && focusSecondsLeft > 0) {
            delay(1000L)
            focusSecondsLeft -= 1
        } else if (focusSecondsLeft == 0) {
            isFocusLocked = false
        }
    }

    BackHandler(enabled = isFocusLocked) { }

    val bgColor = if (isDarkMode) DarkMidnight else OffWhite
    val cardColor = if (isDarkMode) DarkCard else Color.White
    val textColor = if (isDarkMode) Color(0xFFE6EDF3) else Color(0xFF1E293B)

    if (isFocusLocked) {
        FocusLockScreen(secondsLeft = focusSecondsLeft, onEmergencyUnlock = { isFocusLocked = false })
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ইসলামিক ডেইলি রুটিন", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("২৩ জমাদিউস সানি, ১৪৪৮ হিজরি", fontSize = 12.sp, color = SoftGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EmeraldGreen),
                actions = {
                    IconButton(onClick = { isDarkMode = !isDarkMode }) {
                        Icon(if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode, "Theme", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = cardColor) {
                val navItems = listOf("রুটিন", "নামাজ ও কাজা", "দোয়া ও বার", "স্টাডি লক", "রিভিউ")
                val navIcons = listOf(Icons.Default.CheckCircle, Icons.Default.Notifications, Icons.Default.MenuBook, Icons.Default.Lock, Icons.Default.BarChart)
                navItems.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(navIcons[index], label) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(bgColor).padding(padding).padding(16.dp)) {
            when (selectedTab) {
                0 -> HomeRoutineTab(cardColor, textColor)
                1 -> PrayerAndQazaTab(cardColor, textColor)
                2 -> DuaAndDayTab(cardColor, textColor)
                3 -> StudyFocusTab(cardColor, textColor) { minutes ->
                    focusSecondsLeft = minutes * 60
                    isFocusLocked = true
                }
                4 -> ReviewAndMuhasabahTab(cardColor, textColor)
            }
        }
    }
}

@Composable
fun HomeRoutineTab(cardColor: Color, textColor: Color) {
    val tasks = remember {
        mutableStateListOf(
            TaskItem(1, "ফজরের নামাজ ও সকালের জিকির", "ভোর ৫:১৫"),
            TaskItem(2, "কুরআন তিলাওয়াত ও পড়াশোনা", "সকাল ৬:০০"),
            TaskItem(3, "যোহরের নামাজ ও সুন্নাহ আমল", "দুপুর ১:১৫"),
            TaskItem(4, "আসরের নামাজ ও সন্ধ্যার জিকির", "বিকাল ৪:৩০"),
            TaskItem(5, "মাগরিবের নামাজ ও সূরা ওয়াকিয়াহ", "সন্ধ্যা ৫:৪৫"),
            TaskItem(6, "এশার নামাজ ও রাতের রিভিশন", "রাত ৮:০০")
        )
    }
    var dailyNote by remember { mutableStateOf("") }
    var newTaskTitle by remember { mutableStateOf("") }
    val progress = if (tasks.isNotEmpty()) tasks.count { it.isDone }.toFloat() / tasks.size else 0f

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = EmeraldGreen), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("আজকের আমলের অগ্রগতি: ${(progress * 100).toInt()}%", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(progress = progress, color = SoftGold, modifier = Modifier.fillMaxWidth().height(8.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("হাদিস: 'জ্ঞান অর্জন করা প্রত্যেক মুসলিমের ওপর ফরজ।' (ইবনে মাজাহ)", color = Color(0xFFE2E8F0), fontSize = 12.sp)
                }
            }
        }
        items(tasks) { task ->
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = task.isDone, onCheckedChange = { tasks[tasks.indexOf(task)] = task.copy(isDone = it) })
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, color = textColor, fontWeight = FontWeight.SemiBold)
                        Text(task.time, color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = newTaskTitle,
                onValueChange = { newTaskTitle = it },
                label = { Text("নতুন কাজ যোগ করুন") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            tasks.add(TaskItem(tasks.size + 1, newTaskTitle, "কাস্টম সময়"))
                            newTaskTitle = ""
                        }
                    }) { Icon(Icons.Default.Add, "Add") }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = dailyNote,
                onValueChange = { dailyNote = it },
                label = { Text("সারাদিন কী কাজ করলেন নোট লিখুন...") },
                modifier = Modifier.fillMaxWidth().height(90.dp)
            )
        }
    }
}

@Composable
fun PrayerAndQazaTab(cardColor: Color, textColor: Color) {
    val context = LocalContext.current
    var autoSilent by remember { mutableStateOf(false) }
    val prayers = listOf("ফজর (৫:১৫)", "যোহর (১:১৫)", "আসর (৪:৩০)", "মাগরিব (৫:৪৫)", "এশা (৮:০০)")
    val qazaList = remember { mutableStateListOf(QazaItem(1, "আসর নামাজ", "গতকাল")) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("নামাজের সময় অটো-সাইলেন্ট", color = textColor, fontWeight = FontWeight.Bold)
                        Text("ওয়াক্ত শুরু হলে সাইলেন্ট হবে ও ২৫ মিনিট পর অন হবে", color = Color.Gray, fontSize = 12.sp)
                    }
                    Switch(checked = autoSilent, onCheckedChange = {
                        autoSilent = it
                        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        if (it && !nm.isNotificationPolicyAccessGranted) {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                        }
                    })
                }
            }
        }
        items(prayers) { prayer ->
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(prayer, color = textColor, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Button(
                        onClick = { qazaList.add(QazaItem(qazaList.size + 1, prayer, "আজ")) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("কাজা হয়েছে", fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            Text("কাজা নামাজের তালিকা (পড়া হলে টিক দিন):", color = textColor, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        }
        items(qazaList) { qaza ->
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = qaza.isCompleted, onCheckedChange = { qazaList[qazaList.indexOf(qaza)] = qaza.copy(isCompleted = it) })
                    Text("${qaza.prayerName} (${qaza.date})", color = textColor)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaAndDayTab(cardColor: Color, textColor: Color) {
    var tasbihCount by remember { mutableStateOf(0) }
    var selectedDay by remember { mutableStateOf("শুক্রবার") }
    val days = listOf("শনি", "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্রবার")

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("বার অনুযায়ী বিশেষ আমল:", color = textColor, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 6.dp)) {
                days.forEach { day ->
                    FilterChip(selected = selectedDay == day, onClick = { selectedDay = day }, label = { Text(day, fontSize = 11.sp) })
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                Text(
                    text = when (selectedDay) {
                        "শুক্রবার" -> "আজ জুমার দিন: সূরা কাহাফ তিলাওয়াত ও বেশি বেশি দরুদ শরিফ পাঠ করুন।"
                        "সোম", "বৃহঃ" -> "আজ সুন্নাহ নফল রোজা রাখার বিশেষ ফজিলত রয়েছে।"
                        else -> "$selectedDay বারের আমল: ১০০ বার ইস্তিগফার ও তাসবিহ পাঠ করুন।"
                    },
                    color = textColor,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("নামাজ পরবর্তী তাসবিহ ও ডিজিটাল কাউন্টার", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("سُبْحَانَ اللَّهِ ، الْحَمْدُ لِلَّهِ ، اللَّهُ أَكْبَرُ", fontSize = 20.sp, color = textColor)
                    Text("উচ্চারণ: সুবহানাল্লাহ (৩৩), আলহামদুলিল্লাহ (৩৩), আল্লাহু আকবার (৩৪)", fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { tasbihCount++ },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("তাসবিহ গণনা করুন: $tasbihCount বার", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StudyFocusTab(cardColor: Color, textColor: Color, onStartLock: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = EmeraldGreen), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("পড়াশোনার দোয়া: رَبِّ زِدْنِي عِلْمًا", color = SoftGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("অর্থ: হে আমার প্রতিপালক! আমার জ্ঞান বৃদ্ধি করে দিন।", color = Color.White, fontSize = 13.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("পড়াশোনার ফোকাস লক মোড", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("টাইমার চালু করলে নির্ধারিত সময় পর্যন্ত ফোন লক থাকবে", color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onStartLock(120) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("২ ঘণ্টা পড়াশোনার জন্য ফোন লক করুন")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = { onStartLock(25) }, modifier = Modifier.fillMaxWidth()) {
                    Text("২৫ মিনিট পোমোডোরো সেশন")
                }
            }
        }
    }
}

@Composable
fun FocusLockScreen(secondsLeft: Int, onEmergencyUnlock: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(DarkMidnight).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Lock, "Locked", tint = SoftGold, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("পড়াশোনার ফোকাস মোড চালু আছে", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("মনোযোগ দিয়ে পড়াশোনা করুন। সময় শেষ না হওয়া পর্যন্ত ফোন লক থাকবে।", color = Color.Gray, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(24.dp))
        Text(String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60), color = SoftGold, fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        TextButton(onClick = onEmergencyUnlock) {
            Text("জরুরি প্রয়োজনে আনলক করুন", color = Color(0xFFEF4444))
        }
    }
}

@Composable
fun ReviewAndMuhasabahTab(cardColor: Color, textColor: Color) {
    var goodDeedNote by remember { mutableStateOf("") }
    val goodDeeds = remember { mutableStateListOf("মা-বাবার খেদমত করেছি", "দান-সদকা করেছি") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("রাতে শোবার দোয়া", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    Text("بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا", fontSize = 18.sp, color = textColor)
                    Text("উচ্চারণ: বিসমিকা আল্লাহুম্মা আমুতু ওয়া আহইয়া।", fontSize = 13.sp, color = Color.Gray)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("আজকের ভালো কাজের তালিকা ও উল্লেখ", color = textColor, fontWeight = FontWeight.Bold)
                    goodDeeds.forEach { Text("✓ $it", color = EmeraldGreen, modifier = Modifier.padding(vertical = 2.dp)) }
                    OutlinedTextField(
                        value = goodDeedNote,
                        onValueChange = { goodDeedNote = it },
                        label = { Text("কী ভালো কাজ করলেন লিখুন...") },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = {
                                if (goodDeedNote.isNotBlank()) {
                                    goodDeeds.add(goodDeedNote)
                                    goodDeedNote = ""
                                }
                            }) { Icon(Icons.Default.Check, "Save") }
                        }
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = EmeraldGreen), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("মাসিক উন্নতি রিপোর্ট (Monthly Review)", color = SoftGold, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• নামাজ আদায়ের হার: ৮৮% (গত মাসের চেয়ে +১২% বেশি)", color = Color.White, fontSize = 13.sp)
                    Text("• কাজা নামাজ আদায়: ৫ ওয়াক্ত সম্পন্ন", color = Color.White, fontSize = 13.sp)
                    Text("• মোট পড়াশোনা: ৪২ ঘণ্টা সম্পন্ন", color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}
