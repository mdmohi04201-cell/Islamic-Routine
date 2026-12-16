@file:OptIn(ExperimentalMaterial3Api::class)
package com.islamic.dailyroutine

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

val HeaderEmerald = Color(0xFF0F6B4E)
val SoftGold = Color(0xFFD4AF37)
val LightOffWhite = Color(0xFFF4F6F5)
val DarkMidnight = Color(0xFF0D1117)
val DarkSlateCard = Color(0xFF161B22)
val MintGreenHighlight = Color(0xFF2EA043)
val MosqueBlack = Color(0xFF0A0F0D)
val MosqueNeonGreen = Color(0xFF00E676)
val MosqueLedRed = Color(0xFFFF1744)
data class DistrictTimes(
    val name: String, val fajr: String, val dhuhr: String, val asr: String,
    val maghrib: String, val isha: String, val sunrise: String, val sunset: String,
    val sehri: String, val iftar: String
)

val bdDistricts = listOf(
    DistrictTimes("রাজশাহী", "০৫:২০", "১২:০৫", "০৩:৪৮", "০৫:২২", "০৬:৪২", "০৬:৩৮", "০৫:১৯", "০৫:১৪", "০৫:২২"),
    DistrictTimes("ঢাকা", "০৫:১৩", "১১:৫৮", "০৩:৪২", "০৫:১৬", "০৬:৩৫", "০৬:৩১", "০৫:১৩", "০৫:০৭", "০৫:১৬"),
    DistrictTimes("চট্টগ্রাম", "০৫:০৬", "১১:৫২", "০৩:৩৮", "০৫:১২", "০৬:৩০", "০৬:২৩", "০৫:০৯", "০৫:০০", "০৫:১২"),
    DistrictTimes("সিলেট", "০৫:০৮", "১১:৫২", "০৩:৩৪", "০৫:০৮", "০৬:২৮", "০৬:২৭", "০৫:০৫", "০৫:০২", "০৫:০৮"),
    DistrictTimes("খুলনা", "০৫:১৫", "১২:০১", "০৩:৪৭", "০৫:২১", "০৬:৪০", "০৬:৩২", "০৫:১৮", "০৫:০৯", "০৫:২১"),
    DistrictTimes("রংপুর", "০৫:২০", "১২:০২", "০৩:৪২", "০৫:১৫", "০৬:৩৬", "০৬:৪০", "০৫:১২", "০৫:১৪", "০৫:১৫"),
    DistrictTimes("বরিশাল", "০৫:১১", "১১:৫৮", "০৩:৪৪", "০৫:১৮", "০৬:৩৭", "০৬:২৮", "০৫:১৫", "০৫:০৫", "০৫:১৮"),
    DistrictTimes("ময়মনসিংহ", "০৫:১৪", "১১:৫৭", "০৩:৩৯", "০৫:১৩", "০৬:৩৩", "০৬:৩৩", "০৫:১০", "০৫:০৮", "০৫:১৩")
)

val hadithBanners = listOf(
    "“নবী (ﷺ) বলেনঃ তোমরা তোমাদের কাতারগুলো সোজা করে নিবে, কেননা কাতার সোজা করা সালাতের সৌন্দর্যের অন্তর্ভুক্ত।”\n[সহীহ বুখারী]",
    "“আল্লাহর রাসূল (ﷺ) বলেছেনঃ যখন তোমরা আযান শুনতে পাও তখন মুয়াজ্জিন যা বলে তোমরাও তাই বলবে।”\n[সহীহ বুখারী]",
    "“জ্ঞান অর্জন করা প্রত্যেক মুসলিমের ওপর ফরজ।”\n[সুনানে ইবনে মাজাহ]",
    "“তোমাদের মধ্যে সর্বোত্তম সেই ব্যক্তি, যে নিজে কুরআন শেখে এবং অন্যকে শেখায়।”\n[সহীহ বুখারী]",
    "“যে ব্যক্তি প্রতিদিন ১২ রাকআত সুন্নাত আদায় করে, আল্লাহ তার জন্য জান্নাতে একটি ঘর তৈরি করেন।”\n[তিরমিযি: ৪১৪]"
)

data class MonthlyRow(
    val day: Int, var jamat: Boolean = false, var qaza: Boolean = false, var roja: Boolean = false,
    var quranAyat: Boolean = false, var quranMeaning: Boolean = false, var quranTafsir: Boolean = false,
    var hadith: Boolean = false, var muhasabah: Boolean = false
)

data class CustomBookItem(val id: Int, val bookName: String, val targetMinutes: Int, var isDone: Boolean = false)
data class GridMenuItem(val id: String, val title: String, val icon: ImageVector, val tint: Color)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("IslamicSuperAppPrefs", Context.MODE_PRIVATE)
        setContent {
            var isLoggedIn by remember { mutableStateOf(prefs.getBoolean("isLoggedIn", false)) }
            var userName by remember { mutableStateOf(prefs.getString("userName", "মুসলিম শিক্ষার্থী") ?: "মুসলিম শিক্ষার্থী") }
            var userRole by remember { mutableStateOf(prefs.getString("userRole", "দাখিল / এসএসসি পরীক্ষার্থী") ?: "দাখিল / এসএসসি পরীক্ষার্থী") }
            var examDaysLeft by remember { mutableStateOf(prefs.getString("examDaysLeft", "৪৫") ?: "৪৫") }

            if (!isLoggedIn) {
                LoginAndOnboardingScreen(
                    onComplete = { name, role, days ->
                        userName = name; userRole = role; examDaysLeft = days; isLoggedIn = true
                        prefs.edit().putBoolean("isLoggedIn", true).putString("userName", name).putString("userRole", role).putString("examDaysLeft", days).apply()
                    }
                )
            } else {
                IslamicMasterApp(userName, userRole, examDaysLeft) {
                    isLoggedIn = false
                    prefs.edit().putBoolean("isLoggedIn", false).apply()
                }
            }
        }
    }
}

@Composable
fun LoginAndOnboardingScreen(onComplete: (String, String, String) -> Unit) {
    var loginTab by remember { mutableStateOf("PHONE") }
    var inputId by remember { mutableStateOf("") }
    var otpOrPass by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("স্কুল/মাদরাসা") }
    var examDays by remember { mutableStateOf("৪৫") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(LightOffWhite).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item {
            Icon(Icons.Default.Mosque, "Logo", tint = HeaderEmerald, modifier = Modifier.size(60.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text("ইসলামিক ডেইলি রুটিন ও স্টাডি", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = HeaderEmerald)
            Text("ইবাদত, সুন্নাহ ও পড়াশোনার পূর্ণাঙ্গ সঙ্গী", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = loginTab == "PHONE", onClick = { loginTab = "PHONE" }, label = { Text("ফোন নম্বর") }, modifier = Modifier.weight(1f))
                FilterChip(selected = loginTab == "EMAIL", onClick = { loginTab = "EMAIL" }, label = { Text("ইমেইল আইডি") }, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = inputId, onValueChange = { inputId = it }, label = { Text(if (loginTab == "PHONE") "মোবাইল নম্বর দিন (017...)" else "আপনার ইমেইল লিখুন") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = otpOrPass, onValueChange = { otpOrPass = it }, label = { Text(if (loginTab == "PHONE") "OTP কোড দিন" else "পাসওয়ার্ড দিন") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))

            Spacer(modifier = Modifier.height(12.dp))
            Text("আপনার পরিচয় নির্বাচন করুন:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HeaderEmerald, modifier = Modifier.fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("স্কুল/মাদরাসা", "কলেজ/ভার্সিটি", "কর্মজীবী").forEach { role ->
                    FilterChip(selected = selectedRole == role, onClick = { selectedRole = role }, label = { Text(role, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = examDays, onValueChange = { examDays = it }, label = { Text("সামনের পরীক্ষার আর কত দিন বাকি?") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))

            Spacer(modifier = Modifier.height(14.dp))
            Button(onClick = { onComplete(if (inputId.isNotBlank()) inputId else "সম্মানিত ইউজার", selectedRole, examDays) }, colors = ButtonDefaults.buttonColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(10.dp)) {
                Text("লগইন ও শুরু করুন", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { onComplete("Facebook User", selectedRole, examDays) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)), modifier = Modifier.fillMaxWidth().height(44.dp), shape = RoundedCornerShape(10.dp)) {
                Text("Facebook দিয়ে লগইন করুন", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = { onComplete("গেস্ট ইউজার", selectedRole, examDays) }) {
                Text("গেস্ট মোড (Skip Login) →", color = HeaderEmerald, fontWeight = FontWeight.Bold)
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicMasterApp(userName: String, userRole: String, examDaysLeft: String, onLogout: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("IslamicSuperAppPrefs", Context.MODE_PRIVATE) }

    var isDarkMode by remember { mutableStateOf(prefs.getBoolean("isDarkMode", false)) }
    var bottomTab by remember { mutableStateOf(0) }
    var activeFeature by remember { mutableStateOf("HOME_GRID") }
    var selectedDistrictIdx by remember { mutableStateOf(prefs.getInt("districtIdx", 0)) }
    var hadithIndex by remember { mutableStateOf((0 until hadithBanners.size).random()) }
    var bookmarkedHadiths by remember { mutableStateOf(prefs.getStringSet("bookmarks", emptySet()) ?: emptySet()) }

    var isFocusLocked by remember { mutableStateOf(false) }
    var focusSecondsLeft by remember { mutableStateOf(0) }
    var focusLabel by remember { mutableStateOf("পড়াশোনার ফোকাস মোড") }

    LaunchedEffect(isFocusLocked, focusSecondsLeft) {
        if (isFocusLocked && focusSecondsLeft > 0) {
            delay(1000L)
            focusSecondsLeft -= 1
        } else if (isFocusLocked && focusSecondsLeft == 0) {
            isFocusLocked = false
            try {
                val alarmUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                RingtoneManager.getRingtone(context, alarmUri).play()
            } catch (_: Exception) {}
            Toast.makeText(context, "সময় সম্পন্ন হয়েছে! আলহামদুলিল্লাহ।", Toast.LENGTH_LONG).show()
        }
    }

    BackHandler(enabled = isFocusLocked || activeFeature != "HOME_GRID") {
        if (!isFocusLocked && activeFeature != "HOME_GRID") activeFeature = "HOME_GRID"
    }

    val bgColor = if (isDarkMode) DarkMidnight else LightOffWhite
    val cardColor = if (isDarkMode) DarkSlateCard else Color.White
    val textColor = if (isDarkMode) Color(0xFFE6EDF3) else Color(0xFF1E293B)
    val accentGreen = if (isDarkMode) MintGreenHighlight else HeaderEmerald

    if (isFocusLocked) {
        StrictFocusLockScreen(label = focusLabel, secondsLeft = focusSecondsLeft, onEmergencyUnlock = { isFocusLocked = false })
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = cardColor) {
                val navItems = listOf("হোম", "স্টাডি লক", "বুকমার্ক", "রাতের রিভিউ")
                val navIcons = listOf(Icons.Default.Home, Icons.Default.MenuBook, Icons.Default.Bookmark, Icons.Default.Person)
                navItems.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = bottomTab == index,
                        onClick = { bottomTab = index; activeFeature = "HOME_GRID" },
                        icon = { Icon(navIcons[index], label) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(bgColor).padding(padding)) {
            when (bottomTab) {
                0 -> {
                    if (activeFeature == "HOME_GRID") {
                        AlHadithStyleHomeScreen(
                            userName, userRole, examDaysLeft, isDarkMode, cardColor, textColor, accentGreen,
                            hadithBanners[hadithIndex], bookmarkedHadiths.contains(hadithBanners[hadithIndex]),
                            onNextHadith = { hadithIndex = (hadithIndex + 1) % hadithBanners.size },
                            onToggleBookmark = {
                                val h = hadithBanners[hadithIndex]
                                val updated = bookmarkedHadiths.toMutableSet()
                                if (updated.contains(h)) updated.remove(h) else updated.add(h)
                                bookmarkedHadiths = updated
                                prefs.edit().putStringSet("bookmarks", updated).apply()
                            },
                            onToggleDark = { isDarkMode = !isDarkMode; prefs.edit().putBoolean("isDarkMode", isDarkMode).apply() },
                            onOpenFeature = { activeFeature = it }
                        )
                    } else {
                        FeatureDetailRouter(
                            activeFeature, cardColor, textColor, accentGreen, selectedDistrictIdx,
                            onSelectDistrict = { selectedDistrictIdx = it; prefs.edit().putInt("districtIdx", it).apply() },
                            onStartTimer = { title, mins -> focusLabel = title; focusSecondsLeft = mins * 60; isFocusLocked = true },
                            onBack = { activeFeature = "HOME_GRID" }
                        )
                    }
                }
                1 -> StudyZoneSection(cardColor, textColor, accentGreen) { title, mins -> focusLabel = title; focusSecondsLeft = mins * 60; isFocusLocked = true }
                2 -> BookmarkedHadithsScreen(bookmarkedHadiths.toList(), cardColor, textColor, accentGreen)
                3 -> NightRevisionAndBackupScreen(userName, cardColor, textColor, accentGreen, onLogout)
            }
        }
    }
}

@Composable
fun AlHadithStyleHomeScreen(
    userName: String, userRole: String, examDaysLeft: String, isDarkMode: Boolean,
    cardColor: Color, textColor: Color, accentGreen: Color, hadithText: String,
    isBookmarked: Boolean, onNextHadith: () -> Unit, onToggleBookmark: () -> Unit,
    onToggleDark: () -> Unit, onOpenFeature: (String) -> Unit
) {
    var isGridExpanded by remember { mutableStateOf(true) }
    val gridItems = listOf(
        GridMenuItem("PRAYER", "নামাজ ওয়াক্ত", Icons.Default.AccessTime, Color(0xFF0F6B4E)),
        GridMenuItem("ROUTINE", "দৈনিক রুটিন", Icons.Default.CheckCircle, Color(0xFF15803D)),
        GridMenuItem("CHART30", "৩০ দিন চার্ট", Icons.Default.GridOn, Color(0xFF0369A1)),
        GridMenuItem("KHATAM", "কুরআন খতম", Icons.Default.MenuBook, Color(0xFFB45309)),
        GridMenuItem("STUDY", "স্টাডি লক", Icons.Default.Lock, Color(0xFF4338CA)),
        GridMenuItem("DUA", "দোয়া ও আমল", Icons.Default.AutoAwesome, Color(0xFF0F766E)),
        GridMenuItem("MOOD", "মনের অবস্থা", Icons.Default.Favorite, Color(0xFFBE123C)),
        GridMenuItem("QIBLA", "কিবলা কম্পাস", Icons.Default.Explore, Color(0xFF047857)),
        GridMenuItem("MOSQUE", "মসজিদ খুঁজুন", Icons.Default.LocationOn, Color(0xFF1D4ED8)),
        GridMenuItem("ROJA", "রোজা ক্যালেন্ডার", Icons.Default.CalendarMonth, Color(0xFFD97706)),
        GridMenuItem("SADAQAH", "সাদাকাহ বক্স", Icons.Default.VolunteerActivism, Color(0xFF059669)),
        GridMenuItem("PARENTS", "মা-বাবার খেদমত", Icons.Default.FamilyRestroom, Color(0xFF7C3AED)),
        GridMenuItem("QUIZ", "কুইজ ও কার্ড", Icons.Default.Quiz, Color(0xFFEA580C))
    )
    val visibleItems = if (isGridExpanded) gridItems else gridItems.take(8)

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Box(modifier = Modifier.fillMaxWidth().background(HeaderEmerald, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)).padding(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ইসলামিক ডেইলি রুটিন", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("আসসালামু আলাইকুম, $userName ($userRole)", color = SoftGold, fontSize = 11.sp)
                        }
                        IconButton(onClick = onToggleBookmark) { Icon(if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, "Save", tint = SoftGold) }
                        IconButton(onClick = onToggleDark) { Icon(if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode, "Dark", tint = Color.White) }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(modifier = Modifier.fillMaxWidth().clickable { onNextHadith() }.padding(vertical = 8.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(hadithText, color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 20.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("(পরবর্তী হাদিস দেখতে ট্যাপ করুন ↻)", color = Color(0xFFA7F3D0), fontSize = 10.sp)
                        }
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0A4D38)), shape = RoundedCornerShape(20.dp), modifier = Modifier.padding(top = 4.dp)) {
                        Text("⏳ পরীক্ষার আর মাত্র $examDaysLeft দিন বাকি • সময়ের সঠিক ব্যবহার করুন", color = SoftGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), elevation = CardDefaults.cardElevation(4.dp), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).offset(y = (-14).dp)) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    visibleItems.chunked(4).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            rowItems.forEach { item ->
                                Column(modifier = Modifier.weight(1f).clickable { onOpenFeature(item.id) }, horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(modifier = Modifier.size(44.dp).background(item.tint.copy(alpha = 0.12f), CircleShape), contentAlignment = Alignment.Center) {
                                        Icon(item.icon, item.title, tint = item.tint, modifier = Modifier.size(24.dp))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(item.title, color = textColor, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 1)
                                }
                            }
                            repeat(4 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                    IconButton(onClick = { isGridExpanded = !isGridExpanded }, modifier = Modifier.size(28.dp)) {
                        Icon(if (isGridExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, "Toggle", tint = accentGreen)
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoStories, "Knowledge", tint = HeaderEmerald, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("উপকারী জ্ঞান ছড়িয়ে দিন", color = HeaderEmerald, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("প্রতিদিনের আমল, সুন্নাহ ও পড়াশোনার হিসাব রাখুন", color = Color(0xFF78350F), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureDetailRouter(
    featureId: String, cardColor: Color, textColor: Color, accentGreen: Color,
    selectedDistrictIdx: Int, onSelectDistrict: (Int) -> Unit,
    onStartTimer: (String, Int) -> Unit, onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("ফিরে যান", fontSize = 16.sp, color = Color.White) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = HeaderEmerald)
        )
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            when (featureId) {
                "PRAYER" -> PrayerAndMosqueClockSection(cardColor, textColor, accentGreen, selectedDistrictIdx, onSelectDistrict)
                "ROUTINE" -> DailyRoutineChecklistSection(cardColor, textColor, accentGreen)
                "CHART30" -> ThirtyDaysChartSection(cardColor, textColor, accentGreen)
                "KHATAM" -> QuranKhatamSection(cardColor, textColor, accentGreen)
                "STUDY" -> StudyZoneSection(cardColor, textColor, accentGreen, onStartTimer)
                "DUA" -> DuaAndJummahSection(cardColor, textColor, accentGreen)
                "MOOD" -> MoodBasedDuaSection(cardColor, textColor, accentGreen)
                "QIBLA" -> QiblaCompassSection(cardColor, textColor, accentGreen)
                "MOSQUE" -> NearbyMosqueFinderSection(cardColor, textColor, accentGreen)
                "ROJA" -> FastingCalendarSection(cardColor, textColor, accentGreen)
                "SADAQAH" -> SadaqahTrackerSection(cardColor, textColor, accentGreen)
                "PARENTS" -> ParentsServiceSection(cardColor, textColor, accentGreen)
                "QUIZ" -> IslamicQuizSection(cardColor, textColor, accentGreen)
            }
        }
    }
}

@Composable
fun PrayerAndMosqueClockSection(cardColor: Color, textColor: Color, accentGreen: Color, selectedIdx: Int, onSelectDistrict: (Int) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("IslamicSuperAppPrefs", Context.MODE_PRIVATE) }
    var autoSilent by remember { mutableStateOf(prefs.getBoolean("autoSilent", false)) }
    var preReminder10Min by remember { mutableStateOf(prefs.getBoolean("preReminder", true)) }
    var tahajjudAlarm by remember { mutableStateOf(prefs.getBoolean("tahajjudAlarm", false)) }
    var azanMode by remember { mutableStateOf(prefs.getString("azanMode", "আজানের সুর") ?: "আজানের সুর") }
    var liveClock by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            liveClock = SimpleDateFormat("hh : mm : ss a", Locale.getDefault()).format(Date())
            delay(1000L)
        }
    }

    val dist = bdDistricts[selectedIdx]
    val prayers = listOf("ফজর" to dist.fajr, "যোহর" to dist.dhuhr, "আসর" to dist.asr, "মাগরিব" to dist.maghrib, "এশা" to dist.isha)

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("জেলা নির্বাচন করুন:", color = accentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        bdDistricts.take(4).forEachIndexed { i, d -> FilterChip(selected = selectedIdx == i, onClick = { onSelectDistrict(i) }, label = { Text(d.name, fontSize = 10.sp) }, modifier = Modifier.weight(1f)) }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        bdDistricts.drop(4).forEachIndexed { i, d -> val idx = i + 4; FilterChip(selected = selectedIdx == idx, onClick = { onSelectDistrict(idx) }, label = { Text(d.name, fontSize = 10.sp) }, modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MosqueBlack), modifier = Modifier.fillMaxWidth().border(2.dp, MosqueNeonGreen, RoundedCornerShape(12.dp))) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${dist.name} জেলা — মসজিদ সময়সূচি বোর্ড", color = MosqueNeonGreen, fontWeight = FontWeight.Bold)
                    Text(liveClock, color = MosqueLedRed, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text("⏳ পরবর্তী ওয়াক্ত শুরু হতে বাকি: ০১ ঘণ্টা ২৪ মিনিট", color = SoftGold, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("সূর্যোদয়: ${dist.sunrise}", color = MosqueLedRed, fontSize = 12.sp)
                        Text("সূর্যাস্ত: ${dist.sunset}", color = MosqueLedRed, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("সেহরী শেষ: ${dist.sehri}", color = MosqueNeonGreen, fontSize = 12.sp)
                        Text("ইফতার: ${dist.iftar}", color = MosqueNeonGreen, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("আজান ও স্মার্ট অ্যালার্ম সেটিংস", color = accentGreen, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("তাহাজ্জুদ ও সেহরির অ্যালার্ম (ফজরের ৪০ মি. আগে)", color = textColor, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(checked = tahajjudAlarm, onCheckedChange = { tahajjudAlarm = it; prefs.edit().putBoolean("tahajjudAlarm", it).apply() })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("ওয়াক্তের ১০ মিনিট আগে রিমাইন্ডার", color = textColor, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(checked = preReminder10Min, onCheckedChange = { preReminder10Min = it; prefs.edit().putBoolean("preReminder", it).apply() })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("নামাজের সময় অটো-সাইলেন্ট (২৫ মি.)", color = textColor, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(checked = autoSilent, onCheckedChange = {
                            autoSilent = it; prefs.edit().putBoolean("autoSilent", it).apply()
                            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                            if (it && !nm.isNotificationPolicyAccessGranted) context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                        })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("আজানের সুর", "ভাইব্রেশন", "সাইলেন্ট").forEach { mode ->
                            FilterChip(selected = azanMode == mode, onClick = { azanMode = mode; prefs.edit().putString("azanMode", mode).apply() }, label = { Text(mode, fontSize = 11.sp) })
                        }
                    }
                }
            }
        }
        item {
            Column(modifier = Modifier.fillMaxWidth().border(1.dp, HeaderEmerald)) {
                Row(modifier = Modifier.fillMaxWidth().background(HeaderEmerald).padding(8.dp)) {
                    Text("ওয়াক্ত", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp)
                    Text("সময়", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp)
                    Text("আদায় (✓)", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp)
                    Text("কাজা (✓)", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp)
                }
                prayers.forEachIndexed { idx, (name, time) ->
                    var done by remember { mutableStateOf(prefs.getBoolean("p_done_$idx", false)) }
                    var qaza by remember { mutableStateOf(prefs.getBoolean("p_qaza_$idx", false)) }
                    Row(modifier = Modifier.fillMaxWidth().background(cardColor).border(0.5.dp, Color.LightGray), verticalAlignment = Alignment.CenterVertically) {
                        Text(name, color = textColor, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        Text(time, color = MosqueLedRed, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) { Checkbox(checked = done, onCheckedChange = { done = it; prefs.edit().putBoolean("p_done_$idx", it).apply() }) }
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) { Checkbox(checked = qaza, onCheckedChange = { qaza = it; prefs.edit().putBoolean("p_qaza_$idx", it).apply() }) }
                    }
                }
            }
        }
    }
}
@Composable
fun DailyRoutineChecklistSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("IslamicSuperAppPrefs", Context.MODE_PRIVATE) }
    var sunnahChallengeDone by remember { mutableStateOf(prefs.getBoolean("sunnah_challenge", false)) }
    val routineList = listOf(
        "ফজরের পূর্বে ২ ও ফরজের পর সকালের জিকির",
        "যোহরের পূর্বে ৪ ও পরে ২ রাকআত সুন্নাত (মোট ১২ রাকআত)",
        "আসরের পর সন্ধ্যার জিকির ও তাসবিহ",
        "মাগরিবের পর ২ রাকআত সুন্নাত ও সূরা ওয়াকিয়াহ",
        "এশার পর ২ রাকআত সুন্নাত ও বিতর সালাত"
    )
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🌟 আজকের বিশেষ সুন্নাহ চ্যালেঞ্জ:", color = SoftGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("ডান পা দিয়ে জুতা পরুন এবং বিসমিল্লাহ বলুন", color = Color.White, fontSize = 13.sp)
                    }
                    Checkbox(checked = sunnahChallengeDone, onCheckedChange = { sunnahChallengeDone = it; prefs.edit().putBoolean("sunnah_challenge", it).apply() })
                }
            }
        }
        items(routineList.indices.toList()) { idx ->
            var checked by remember { mutableStateOf(prefs.getBoolean("dr_$idx", false)) }
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked, onCheckedChange = { checked = it; prefs.edit().putBoolean("dr_$idx", it).apply() })
                    Text(routineList[idx], color = textColor, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ThirtyDaysChartSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("IslamicSuperAppPrefs", Context.MODE_PRIVATE) }
    val rows = remember {
        mutableStateListOf<MonthlyRow>().apply {
            for (i in 1..30) add(MonthlyRow(i, prefs.getBoolean("m_${i}_j", false), prefs.getBoolean("m_${i}_q", false), prefs.getBoolean("m_${i}_r", false), prefs.getBoolean("m_${i}_a", false), prefs.getBoolean("m_${i}_m", false), prefs.getBoolean("m_${i}_t", false), prefs.getBoolean("m_${i}_h", false), prefs.getBoolean("m_${i}_s", false)))
        }
    }
    var part by remember { mutableStateOf(0) }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("১-১০ দিন", "১১-২০ দিন", "২১-৩০ দিন").forEachIndexed { idx, label ->
                FilterChip(selected = part == idx, onClick = { part = idx }, label = { Text(label, fontSize = 11.sp) }, modifier = Modifier.weight(1f))
            }
        }
        Row(modifier = Modifier.fillMaxWidth().background(HeaderEmerald).padding(vertical = 6.dp)) {
            listOf("তাং", "জামা", "কাজা", "রোজা", "আয়াত", "অর্থ", "তাফ", "হাদি", "আত্ম").forEach {
                Text(it, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }
        val filtered = rows.filter { if (part == 0) it.day in 1..10 else if (part == 1) it.day in 11..20 else it.day in 21..30 }
        LazyColumn(modifier = Modifier.fillMaxSize().border(1.dp, Color.Gray)) {
            items(filtered) { r ->
                val idx = rows.indexOf(r); val d = r.day
                Row(modifier = Modifier.fillMaxWidth().background(cardColor).border(0.5.dp, Color.LightGray), verticalAlignment = Alignment.CenterVertically) {
                    Text("$d", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    SmallCell(r.jamat, Modifier.weight(1f)) { rows[idx] = r.copy(jamat = it); prefs.edit().putBoolean("m_${d}_j", it).apply() }
                    SmallCell(r.qaza, Modifier.weight(1f)) { rows[idx] = r.copy(qaza = it); prefs.edit().putBoolean("m_${d}_q", it).apply() }
                    SmallCell(r.roja, Modifier.weight(1f)) { rows[idx] = r.copy(roja = it); prefs.edit().putBoolean("m_${d}_r", it).apply() }
                    SmallCell(r.quranAyat, Modifier.weight(1f)) { rows[idx] = r.copy(quranAyat = it); prefs.edit().putBoolean("m_${d}_a", it).apply() }
                    SmallCell(r.quranMeaning, Modifier.weight(1f)) { rows[idx] = r.copy(quranMeaning = it); prefs.edit().putBoolean("m_${d}_m", it).apply() }
                    SmallCell(r.quranTafsir, Modifier.weight(1f)) { rows[idx] = r.copy(quranTafsir = it); prefs.edit().putBoolean("m_${d}_t", it).apply() }
                    SmallCell(r.hadith, Modifier.weight(1f)) { rows[idx] = r.copy(hadith = it); prefs.edit().putBoolean("m_${d}_h", it).apply() }
                    SmallCell(r.muhasabah, Modifier.weight(1f)) { rows[idx] = r.copy(muhasabah = it); prefs.edit().putBoolean("m_${d}_s", it).apply() }
                }
            }
        }
    }
}

@Composable
fun SmallCell(checked: Boolean, modifier: Modifier, onToggle: (Boolean) -> Unit) {
    Box(modifier = modifier.border(0.3.dp, Color.LightGray), contentAlignment = Alignment.Center) { Checkbox(checked = checked, onCheckedChange = onToggle, modifier = Modifier.size(30.dp)) }
}
@Composable
fun QuranKhatamSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("IslamicSuperAppPrefs", Context.MODE_PRIVATE) }
    val paras = remember { mutableStateListOf<Boolean>().apply { for (i in 1..30) add(prefs.getBoolean("para_$i", false)) } }
    val doneCount = paras.count { it }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("কুরআন খতম প্রোগ্রেস: $doneCount / ৩০ পারা (${(doneCount * 100) / 30}%)", color = SoftGold, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(progress = doneCount / 30f, color = SoftGold, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                }
            }
        }
        items((1..30).chunked(3)) { rowParas ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                rowParas.forEach { p ->
                    val idx = p - 1
                    Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
                            Checkbox(checked = paras[idx], onCheckedChange = { paras[idx] = it; prefs.edit().putBoolean("para_$p", it).apply() })
                            Text("পারা $p", color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun StudyZoneSection(cardColor: Color, textColor: Color, accentGreen: Color, onStartTimer: (String, Int) -> Unit) {
    val books = remember { mutableStateListOf(CustomBookItem(1, "আল-কুরআন ও তাফসির", 45), CustomBookItem(2, "গণিত / ইংরেজি", 60)) }
    var newBookName by remember { mutableStateOf("") }
    var newBookMins by remember { mutableStateOf("30") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize().padding(10.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("কঠোর ফোন লক (Strict Focus Lock)", color = SoftGold, fontWeight = FontWeight.Bold)
                    Text("নির্ধারিত সময় পর্যন্ত ফোন লক থাকবে (শুধু জরুরি কল চালু থাকবে)", color = Color.White, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = { onStartTimer("২ ঘণ্টা কঠোর ফোকাস", 120) }, colors = ButtonDefaults.buttonColors(containerColor = SoftGold), modifier = Modifier.weight(1f)) { Text("২ ঘণ্টা", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        Button(onClick = { onStartTimer("৫০ মি. পড়া + ১০ মি. বিরতি", 50) }, colors = ButtonDefaults.buttonColors(containerColor = Color.White), modifier = Modifier.weight(1f)) { Text("৫০+১০ মি.", color = HeaderEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        Button(onClick = { onStartTimer("২৫ মি. পড়া + ৫ মি. বিরতি", 25) }, colors = ButtonDefaults.buttonColors(containerColor = Color.White), modifier = Modifier.weight(1f)) { Text("২৫+৫ মি.", color = HeaderEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("নিজের বই ও পড়ার সময় লিখুন (সময় শেষে রিং বাজবে):", color = accentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = newBookName, onValueChange = { newBookName = it }, label = { Text("বইয়ের নাম", fontSize = 11.sp) }, modifier = Modifier.weight(1.5f))
                        OutlinedTextField(value = newBookMins, onValueChange = { newBookMins = it }, label = { Text("মিনিট", fontSize = 11.sp) }, modifier = Modifier.weight(0.8f))
                        Button(onClick = {
                            val m = newBookMins.toIntOrNull() ?: 30
                            if (newBookName.isNotBlank()) { books.add(CustomBookItem(books.size + 1, newBookName, m)); newBookName = "" }
                        }, colors = ButtonDefaults.buttonColors(containerColor = HeaderEmerald)) { Text("যোগ") }
                    }
                }
            }
        }
        item {
            Column(modifier = Modifier.fillMaxWidth().border(1.dp, HeaderEmerald)) {
                Row(modifier = Modifier.fillMaxWidth().background(HeaderEmerald).padding(8.dp)) {
                    Text("বইয়ের নাম", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f))
                    Text("সময়", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                    Text("কাউন্ট", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center)
                    Text("টিক", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f), textAlign = TextAlign.Center)
                }
                books.forEachIndexed { idx, b ->
                    Row(modifier = Modifier.fillMaxWidth().background(cardColor).border(0.5.dp, Color.LightGray), verticalAlignment = Alignment.CenterVertically) {
                        Text(b.bookName, color = textColor, fontSize = 12.sp, modifier = Modifier.weight(1.5f).padding(start = 6.dp))
                        Text("${b.targetMinutes} মি.", color = textColor, fontSize = 11.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                        Button(onClick = { onStartTimer(b.bookName, b.targetMinutes) }, contentPadding = PaddingValues(2.dp), modifier = Modifier.weight(0.9f).height(30.dp)) { Text("Start", fontSize = 10.sp) }
                        Box(modifier = Modifier.weight(0.5f), contentAlignment = Alignment.Center) { Checkbox(checked = b.isDone, onCheckedChange = { books[idx] = b.copy(isDone = it) }) }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("💡 পড়া মনে রাখার কৌশল ও ব্রেইন টিপস:", color = accentGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("১. পড়ার আগে 'রাব্বি যিদনি ইলমা' দোয়া পড়ুন।\n২. ফজরের পর কঠিন বিষয় মুখস্থ করুন।\n৩. যা পড়লেন তা না দেখে খাতায় লিখুন।", color = textColor, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun DuaAndJummahSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    var tasbih by remember { mutableStateOf(0) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("ডিজিটাল তাসবিহ ও রাতে শোবার দোয়া", color = accentGreen, fontWeight = FontWeight.Bold)
                    Text("শোবার দোয়া: بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا (বিসমিকা আল্লাহুম্মা আমুতু ওয়া আহইয়া)", color = textColor, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { tasbih++ }, colors = ButtonDefaults.buttonColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth()) { Text("তাসবিহ গণনা করুন: $tasbih বার") }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("জুম্মার দিনের ৮টি সুন্নাহ (মুসলিম: ৮৪৬)", color = accentGreen, fontWeight = FontWeight.Bold)
                    Text("১. গোসল করা  ২. উত্তম পোশাক  ৩. সুগন্ধি ব্যবহার  ৪. মিসওয়াক করা  ৫. তাড়াতাড়ি মসজিদে যাওয়া  ৬. খুতবা শোনা  ৭. দরুদ পাঠ  ৮. সূরা কাহাফ ও দোয়া।", color = textColor, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun MoodBasedDuaSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    var selectedMood by remember { mutableStateOf("মন খারাপ / দুশ্চিন্তা") }
    val moods = mapOf(
        "মন খারাপ / দুশ্চিন্তা" to "দোয়া: اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ\nঅর্থ: হে আল্লাহ! আমি আপনার কাছে দুশ্চিন্তা ও পেরেশানি থেকে আশ্রয় চাই। (বুখারি)",
        "বিপদ / ভয়" to "দোয়া: لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ\nঅর্থ: আপনি ছাড়া কোনো উপাস্য নেই, আপনি পবিত্র; নিশ্চয়ই আমি জালিমদের অন্তর্ভুক্ত। (সূরা আম্বিয়া: ৮৭)",
        "পরীক্ষার আগে" to "দোয়া: رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي\nঅর্থ: হে আমার রব! আমার বক্ষ প্রশস্ত করে দিন এবং আমার কাজ সহজ করে দিন। (সূরা ত্বহা: ২৫-২৬)",
        "কৃতজ্ঞতা (শুকরিয়া)" to "দোয়া: الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ\nঅর্থ: সকল প্রশংসা জগতসমূহের প্রতিপালক আল্লাহর জন্য।"
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("আপনার বর্তমান মনের অবস্থা সিলেক্ট করুন:", color = accentGreen, fontWeight = FontWeight.Bold)
        moods.keys.forEach { mood -> FilterChip(selected = selectedMood == mood, onClick = { selectedMood = mood }, label = { Text(mood) }, modifier = Modifier.fillMaxWidth()) }
        Card(colors = CardDefaults.cardColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth()) {
            Text(moods[selectedMood] ?: "", color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
fun QiblaCompassSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    val context = LocalContext.current
    var azimuth by remember { mutableStateOf(0f) }
    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) { if (e.sensor.type == Sensor.TYPE_ORIENTATION) azimuth = e.values[0] }
            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        sm.registerListener(listener, sm.getDefaultSensor(Sensor.TYPE_ORIENTATION), SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("লাইভ কিবলা কম্পাস (কাবা শরীফ: ২৭৭°)", color = accentGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.size(150.dp).background(HeaderEmerald, CircleShape).border(4.dp, SoftGold, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Navigation, "Qibla", tint = SoftGold, modifier = Modifier.size(72.dp).rotate(277f - azimuth))
        }
    }
}

@Composable
fun NearbyMosqueFinderSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.LocationOn, "Mosque", tint = HeaderEmerald, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(10.dp))
        Text("আপনার বর্তমান লোকেশনের কাছের মসজিদ খুঁজুন", color = textColor, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(14.dp))
        Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=mosque+near+me"))) }, colors = ButtonDefaults.buttonColors(containerColor = HeaderEmerald)) {
            Text("ম্যাপে কাছের মসজিদ দেখুন")
        }
    }
}

@Composable
fun FastingCalendarSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("মাসিক নফল রোজার ক্যালেন্ডার ও রিমাইন্ডার", color = accentGreen, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("• আইয়ামে বিজের রোজা: প্রতি হিজরি মাসের ১৩, ১৪ ও ১৫ তারিখ।", color = textColor, fontSize = 13.sp)
            Text("• সাপ্তাহিক সুন্নাহ রোজা: প্রতি সোমবার ও বৃহস্পতিবার।", color = textColor, fontSize = 13.sp)
        }
    }
}

@Composable
fun SadaqahTrackerSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("IslamicSuperAppPrefs", Context.MODE_PRIVATE) }
    var amount by remember { mutableStateOf("") }
    var totalSadaqah by remember { mutableStateOf(prefs.getInt("total_sadaqah", 0)) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("এই মাসে মোট সাদাকাহ (দান): ৳ $totalSadaqah টাকা", color = SoftGold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("গোপনে দান করা আল্লাহর ক্রোধ প্রশমিত করে।", color = Color.White, fontSize = 12.sp)
            }
        }
        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("আজ কত টাকা দান করলেন লিখুন (টাকা)") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            val addAmt = amount.toIntOrNull() ?: 0
            if (addAmt > 0) { totalSadaqah += addAmt; prefs.edit().putInt("total_sadaqah", totalSadaqah).apply(); amount = "" }
        }, colors = ButtonDefaults.buttonColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth()) { Text("হিসাবে যোগ করুন") }
    }
}

@Composable
fun ParentsServiceSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("IslamicSuperAppPrefs", Context.MODE_PRIVATE) }
    var duaDone by remember { mutableStateOf(prefs.getBoolean("parents_dua", false)) }
    var serviceDone by remember { mutableStateOf(prefs.getBoolean("parents_service", false)) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("মা-বাবার জন্য কুরআনের দোয়া:", color = SoftGold, fontWeight = FontWeight.Bold)
                Text("رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا", color = Color.White, fontSize = 18.sp)
                Text("উচ্চারণ: রাব্বির হামহুমা কামা রাব্বায়ানি সাগিরা।", color = Color.White, fontSize = 12.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = duaDone, onCheckedChange = { duaDone = it; prefs.edit().putBoolean("parents_dua", it).apply() })
                Text("আজ নামাজের পর মা-বাবার জন্য দোয়া করেছি", color = textColor, fontSize = 13.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = serviceDone, onCheckedChange = { serviceDone = it; prefs.edit().putBoolean("parents_service", it).apply() })
                Text("আজ মা-বাবার খেদমত বা খোঁজখবর নিয়েছি", color = textColor, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun IslamicQuizSection(cardColor: Color, textColor: Color, accentGreen: Color) {
    val quizzes = listOf(
        Triple("১. কুরআন মাজিদে মোট কয়টি সূরা আছে?", "১১৪টি", "১১০টি"),
        Triple("২. দৈনিক সুন্নাতে মুয়াক্কাদাহ নামাজ মোট কত রাকআত?", "১২ রাকআত", "৮ রাকআত"),
        Triple("৩. কোন দিনে সূরা কাহাফ তিলাওয়াত করা বিশেষ সুন্নাহ?", "শুক্রবার", "সোমবার")
    )
    var score by remember { mutableStateOf(0) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("দৈনিক ৩টি ইসলামিক কুইজ (স্কোর: $score / ৩)", color = accentGreen, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        items(quizzes) { (q, correct, wrong) ->
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(q, color = textColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (score < 3) score++ }, modifier = Modifier.weight(1f)) { Text(correct, fontSize = 12.sp) }
                        OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text(wrong, fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarkedHadithsScreen(bookmarks: List<String>, cardColor: Color, textColor: Color, accentGreen: Color) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("আপনার সেভ করা প্রিয় হাদিসসমূহ:", color = accentGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        if (bookmarks.isEmpty()) {
            item { Text("এখনো কোনো হাদিস বুকমার্ক করা হয়নি। হোম স্ক্রিনের ওপরের বুকমার্ক আইকনে চাপ দিয়ে সেভ করুন।", color = Color.Gray, fontSize = 13.sp) }
        } else {
            items(bookmarks) { h ->
                Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                    Text(h, color = textColor, fontSize = 13.sp, modifier = Modifier.padding(14.dp))
                }
            }
        }
    }
}

@Composable
fun NightRevisionAndBackupScreen(userName: String, cardColor: Color, textColor: Color, accentGreen: Color, onLogout: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("IslamicSuperAppPrefs", Context.MODE_PRIVATE) }
    var sinFreeDone by remember { mutableStateOf(prefs.getBoolean("sin_free", false)) }
    var goodDeedNote by remember { mutableStateOf(prefs.getString("good_deed_note", "") ?: "") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = HeaderEmerald), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("রাতের আত্মসমালোচনা ও মাসিক রিপোর্ট ($userName)", color = SoftGold, fontWeight = FontWeight.Bold)
                    Text("• নামাজ ও সুন্নাহ আমলের ধারাবাহিকতা: ৮৮%\n• পড়াশোনার লক্ষ্য পূরণ: ৯২%", color = Color.White, fontSize = 13.sp)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = cardColor), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = sinFreeDone, onCheckedChange = { sinFreeDone = it; prefs.edit().putBoolean("sin_free", it).apply() })
                    Text("আজ আমি মিথ্যা, গীবত ও অযথা সময় নষ্ট করা থেকে বেঁচে ছিলাম", color = textColor, fontSize = 13.sp)
                }
            }
        }
        item {
            OutlinedTextField(
                value = goodDeedNote,
                onValueChange = { goodDeedNote = it; prefs.edit().putString("good_deed_note", it).apply() },
                label = { Text("আজ সারাদিন কী ভালো কাজ করলেন লিখে রাখুন (অটো-সেভ)...") },
                modifier = Modifier.fillMaxWidth().height(110.dp)
            )
        }
        item {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "ইসলামিক ডেইলি রুটিন ব্যাকআপ ($userName):\n$goodDeedNote")
                    }
                    context.startActivity(Intent.createChooser(intent, "ব্যাকআপ সেভ/শেয়ার করুন"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = HeaderEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Backup, "Backup", tint = SoftGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("হোয়াটসঅ্যাপ / গুগল ড্রাইভে ডাটা ব্যাকআপ রাখুন")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("লগআউট করুন", color = Color(0xFFDC2626)) }
        }
    }
}

@Composable
fun StrictFocusLockScreen(label: String, secondsLeft: Int, onEmergencyUnlock: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(DarkMidnight).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Lock, "Locked", tint = SoftGold, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(label, color = SoftGold, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("মনোযোগ দিয়ে পড়াশোনা করুন। সময় শেষ না হওয়া পর্যন্ত ফোন লক থাকবে।", color = Color.Gray, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(24.dp))
        Text(String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60), color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        TextButton(onClick = onEmergencyUnlock) { Text("জরুরি প্রয়োজনে আনলক করুন", color = Color(0xFFEF4444)) }
    }
}

