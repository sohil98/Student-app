package com.example.pbl

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pbl.data.*
import com.example.pbl.ui.theme.PblTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Clean White & SkyBlue Theme Colors
val SkyBlue = Color(0xFF00BFFF)
val DeepOcean = Color(0xFF005073)
val LightSkyBlue = Color(0xFFE0F7FA)

data class TimetableItem(val day: String, val time: String, val subject: String, val teacher: String, val section: String)
data class ERPFeature(val name: String, val icon: ImageVector, val route: String)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PblTheme {
                var isAuthenticated by remember { mutableStateOf(false) }
                var isTeacher by remember { mutableStateOf(false) }
                var loggedInUserId by remember { mutableStateOf("") }
                var loggedInUserName by remember { mutableStateOf("") }
                var teacherSubject by remember { mutableStateOf("") }
                var assignedSection by remember { mutableStateOf("") }

                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(LightSkyBlue, Color.White)))) {
                    if (!isAuthenticated) {
                        LoginScreen(onAuthSuccess = { teacherMode, id, name, subject, section ->
                            isTeacher = teacherMode
                            loggedInUserId = id
                            loggedInUserName = name
                            teacherSubject = subject
                            assignedSection = section
                            isAuthenticated = true
                        })
                    } else {
                        val navController = rememberNavController()
                        NavHost(navController = navController, startDestination = "dashboard") {
                            composable("dashboard") { 
                                DashboardScreen(navController, loggedInUserName, onLogout = { isAuthenticated = false }) 
                            }
                            composable("attendance") { 
                                AttendanceScreen(navController, isTeacher, loggedInUserId, loggedInUserName, teacherSubject, assignedSection) 
                            }
                            composable("timetable") { TimetableScreen(navController, isTeacher, assignedSection, loggedInUserName) }
                            composable("fees") { FeesScreen(navController, isTeacher, loggedInUserId, loggedInUserName) }
                            composable("assignment") { AssignmentScreen(navController, isTeacher, loggedInUserId, loggedInUserName, teacherSubject, assignedSection) }
                            composable("exams") { ExamScreen(navController, isTeacher, loggedInUserId, teacherSubject, assignedSection) }
                            composable("results") { ResultScreen(navController, isTeacher, loggedInUserId, loggedInUserName) }
                            composable("library") { LibraryScreen(navController) }
                            composable("events") { EventScreen(navController) }
                            composable("syllabus") { SyllabusScreen(navController) }
                            composable("faculty") { FacultyScreen(navController) }
                            composable("notices") { NoticeScreen(navController) }
                            composable("transport") { TransportScreen(navController) }
                            composable("hostel") { HostelScreen(navController) }
                            composable("feedback") { FeedbackScreen(navController, isTeacher, loggedInUserId, loggedInUserName, teacherSubject) }
                            composable("profile") { ProfileScreen(navController, isTeacher, loggedInUserName, loggedInUserId, assignedSection, teacherSubject) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(onAuthSuccess: (Boolean, String, String, String, String) -> Unit) {
    var isTeacherMode by remember { mutableStateOf(false) }
    var userId by remember { mutableStateOf("") }
    var passwordValue by remember { mutableStateOf("") }
    
    val context = LocalContext.current

    val teachers = mapOf(
        "TCH001" to (Triple("teacher1", "Dr. Rajesh Kumar", "Mobile App Dev, Cloud Computing, Networks, Linux Admin") to "Section A"),
        "TCH002" to (Triple("teacher2", "Prof. Smita Patil", "Machine Learning, AI, Optimization, Computer Vision") to "Section B"),
        "TCH003" to (Triple("teacher3", "Dr. Amit Sharma", "Cyber Security, Data Structures, DLD, Ethical Hacking") to "Section A"),
        "TCH004" to (Triple("teacher4", "Ms. Neha Gupta", "Soft Engineering, Graphics, UI/UX, HCI") to "Section B"),
        "TCH005" to (Triple("teacher5", "Mr. Vikram Singh", "Big Data Analysis, IoT, Blockchain, 5G") to "Section A"),
        "TCH006" to (Triple("teacher6", "Dr. Sunita Kapoor", "Robotics, Compiler Design, OS, Real Time Systems") to "Section B"),
        "TCH007" to (Triple("teacher7", "Prof. Anil Mehta", "Discrete Maths, Python, C++, Algorithms") to "Section A"),
        "TCH008" to (Triple("teacher8", "Ms. Pooja Rani", "DBMS, Web Tech, Software Testing, Data Mining") to "Section B"),
        "TCH009" to (Triple("teacher9", "Dr. Ravi Shastri", "Embedded Systems, Microprocessors, VLSI, Stats") to "Section A"),
        "TCH010" to (Triple("teacher10", "Ms. Kavita Jain", "Soft Skills, Ethics, Psychology, OB") to "Section B")
    )
    val students = mapOf(
        "STU001" to (("pass001" to "Aarav Sharma") to "Section A"),
        "STU002" to (("pass002" to "Ishani Gupta") to "Section B"),
        "STU003" to (("pass003" to "Rohan Mehta") to "Section A"),
        "STU004" to (("pass004" to "Sanya Malhotra") to "Section B"),
        "STU005" to (("pass005" to "Kabir Singh") to "Section A"),
        "STU006" to (("pass006" to "Ananya Pandey") to "Section B"),
        "STU007" to (("pass007" to "Vikram Rathore") to "Section A"),
        "STU008" to (("pass008" to "Meera Desukh") to "Section B"),
        "STU009" to (("pass009" to "Arjun Reddy") to "Section A"),
        "STU010" to (("pass010" to "Priya Verma") to "Section B")
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "")
        val glowScale by infiniteTransition.animateFloat(
            initialValue = 1f, targetValue = 1.1f,
            animationSpec = infiniteRepeatable(animation = tween(2000), repeatMode = RepeatMode.Reverse), label = ""
        )
        
        Icon(
            Icons.Default.School, contentDescription = null, 
            tint = SkyBlue, 
            modifier = Modifier.size(100.dp).graphicsLayer { scaleX = glowScale; scaleY = glowScale }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "MANAV RACHNA INTERNATIONAL INSTITUTE OF RESEARCH AND STUDIES", 
            color = DeepOcean, 
            fontSize = 18.sp, 
            fontWeight = FontWeight.ExtraBold, 
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))
        
        Row(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Color.Black.copy(alpha = 0.05f)).padding(4.dp)) {
            Text("STUDENT", modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(if (!isTeacherMode) SkyBlue else Color.Transparent).clickable { isTeacherMode = false }.padding(horizontal = 24.dp, vertical = 10.dp), color = if (!isTeacherMode) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
            Text("TEACHER", modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(if (isTeacherMode) SkyBlue else Color.Transparent).clickable { isTeacherMode = true }.padding(horizontal = 24.dp, vertical = 10.dp), color = if (isTeacherMode) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = userId, 
            onValueChange = { userId = it.uppercase() }, 
            label = { Text("ID") }, 
            modifier = Modifier.fillMaxWidth(), 
            textStyle = TextStyle(color = Color.Black),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SkyBlue), 
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = passwordValue, 
            onValueChange = { passwordValue = it }, 
            label = { Text("Password") }, 
            visualTransformation = PasswordVisualTransformation(), 
            modifier = Modifier.fillMaxWidth(), 
            textStyle = TextStyle(color = Color.Black),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SkyBlue), 
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = {
            val trimmedId = userId.trim()
            if (isTeacherMode) {
                val teacher = teachers[trimmedId]
                if (teacher != null && teacher.first.first == passwordValue) onAuthSuccess(true, trimmedId, teacher.first.second, teacher.first.third, teacher.second)
                else Toast.makeText(context, "Invalid Teacher Credentials", Toast.LENGTH_SHORT).show()
            } else {
                val student = students[trimmedId]
                if (student != null && student.first.first == passwordValue) onAuthSuccess(false, trimmedId, student.first.second, "", student.second)
                else Toast.makeText(context, "Invalid Student Credentials", Toast.LENGTH_SHORT).show()
            }
        }, modifier = Modifier.fillMaxWidth().height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = SkyBlue), shape = RoundedCornerShape(30.dp)) { Text("ENTER SYSTEM", fontWeight = FontWeight.Black) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, userName: String, onLogout: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val allFeatures = listOf(
        ERPFeature("Attendance", Icons.Default.CheckCircle, "attendance"),
        ERPFeature("Timetable", Icons.Default.DateRange, "timetable"),
        ERPFeature("Fees", Icons.Default.AccountBalanceWallet, "fees"),
        ERPFeature("Exams", Icons.Default.Edit, "exams"),
        ERPFeature("Results", Icons.Default.Star, "results"),
        ERPFeature("Library", Icons.Default.Book, "library"),
        ERPFeature("Events", Icons.Default.Notifications, "events"),
        ERPFeature("Syllabus", Icons.Default.Menu, "syllabus"),
        ERPFeature("Faculty", Icons.Default.Person, "faculty"),
        ERPFeature("Notices", Icons.Default.Info, "notices"),
        ERPFeature("Assignments", Icons.AutoMirrored.Filled.Assignment, "assignment"),
        ERPFeature("Transport", Icons.Default.LocationOn, "transport"),
        ERPFeature("Hostel", Icons.Default.Home, "hostel"),
        ERPFeature("Feedback", Icons.Default.Email, "feedback"),
        ERPFeature("Profile", Icons.Default.AccountCircle, "profile")
    )
    val filteredFeatures = allFeatures.filter { it.name.contains(searchQuery, ignoreCase = true) }

    val greeting = remember {
        val calendar = Calendar.getInstance()
        when (calendar.get(Calendar.HOUR_OF_DAY)) {
            in 0..11 -> "Good Morning"
            in 12..15 -> "Good Afternoon"
            in 16..20 -> "Good Evening"
            else -> "Good Night"
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("COLLEGE ERP", fontWeight = FontWeight.ExtraBold, color = SkyBlue, letterSpacing = 2.sp)
                        Text("$greeting, $userName", fontSize = 12.sp, color = DeepOcean.copy(alpha = 0.7f))
                    }
                },
                actions = { IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = SkyBlue) } },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search Modules...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SkyBlue) },
                shape = RoundedCornerShape(24.dp),
                textStyle = TextStyle(color = Color.Black),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SkyBlue, unfocusedBorderColor = SkyBlue.copy(alpha = 0.3f))
            )
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                itemsIndexed(filteredFeatures) { index, feature ->
                    Animated3DCard(index, feature) { navController.navigate(feature.route) }
                }
            }
        }
    }
}

@Composable
fun Animated3DCard(index: Int, feature: ERPFeature, onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val rotationX by animateFloatAsState(targetValue = if (isPressed) 15f else 0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "")
    val rotationY by animateFloatAsState(targetValue = if (isPressed) -15f else 0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "")
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.9f else 1f, label = "")
    val visibleState = remember { MutableTransitionState(false) }.apply { targetState = true }
    AnimatedVisibility(visibleState = visibleState, enter = fadeIn(tween(1000, delayMillis = index * 80)) + slideInVertically(tween(1000, delayMillis = index * 80)) { it / 2 }) {
        Card(modifier = Modifier.fillMaxWidth().height(140.dp).graphicsLayer { this.rotationX = rotationX; this.rotationY = rotationY; this.scaleX = scale; this.scaleY = scale; this.cameraDistance = 12f * density }.clickable { isPressed = !isPressed; onClick() }.border(1.dp, SkyBlue.copy(alpha = 0.2f), RoundedCornerShape(24.dp)), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 6.dp), shape = RoundedCornerShape(24.dp)) {
            Box(modifier = Modifier.fillMaxSize().drawBehind { drawRect(Brush.radialGradient(listOf(LightSkyBlue, Color.Transparent), center = Offset(size.width, 0f), radius = size.maxDimension)) }) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { Icon(feature.icon, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(42.dp)); Spacer(modifier = Modifier.height(14.dp)); Text(feature.name.uppercase(), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DeepOcean, letterSpacing = 2.sp) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseUniqueScreen(title: String, navController: NavController, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(title, color = SkyBlue, fontWeight = FontWeight.Black, letterSpacing = 3.sp) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent), navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = SkyBlue) } }) }, containerColor = Color.Transparent) { padding -> Box(modifier = Modifier.fillMaxSize().padding(padding)) { Column(modifier = Modifier.fillMaxSize().padding(24.dp)) { content() } } }
}

@Composable
fun AttendanceScreen(navController: NavController, isTeacher: Boolean, userId: String, userName: String, teacherSubject: String, assignedSection: String, viewModel: ERPViewModel = viewModel()) {
    val records by if (isTeacher) viewModel.allAttendance.collectAsState(initial = emptyList()) else viewModel.getRecordsForStudent(userId).collectAsState(initial = emptyList())
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val allStudents = listOf(
        "Aarav Sharma" to "STU001" to "Section A", "Ishani Gupta" to "STU002" to "Section B",
        "Rohan Mehta" to "STU003" to "Section A", "Sanya Malhotra" to "STU004" to "Section B",
        "Kabir Singh" to "STU005" to "Section A", "Ananya Pandey" to "STU006" to "Section B",
        "Vikram Rathore" to "STU007" to "Section A", "Meera Desukh" to "STU008" to "Section B",
        "Arjun Reddy" to "STU009" to "Section A", "Priya Verma" to "STU010" to "Section B",
        "Vihaan Singh" to "STU021" to "Section A", "Kriti Sanon" to "STU022" to "Section B",
        "Varun Dhawan" to "STU023" to "Section A", "Alia Bhatt" to "STU024" to "Section B",
        "Ranbir Kapoor" to "STU025" to "Section A", "Deepika P." to "STU026" to "Section B",
        "Ranveer Singh" to "STU027" to "Section A", "Kiara Advani" to "STU028" to "Section B",
        "Sid Malhotra" to "STU029" to "Section A", "Kartik Aaryan" to "STU030" to "Section B",
        "Ayushmann K." to "STU031" to "Section A", "Bhumi P." to "STU032" to "Section B",
        "Vicky Kaushal" to "STU033" to "Section A", "Katrina Kaif" to "STU034" to "Section B",
        "Tiger Shroff" to "STU035" to "Section A", "Disha Patani" to "STU036" to "Section B",
        "Rajkummar Rao" to "STU037" to "Section A", "Shraddha K." to "STU038" to "Section B",
        "Varun Sharma" to "STU039" to "Section A", "Pankaj T." to "STU040" to "Section B"
    )
    val studentsInSection = allStudents.filter { it.second == assignedSection }
    val teacherSubjectsList = teacherSubject.split(",").map { it.trim() }
    
    val timeSlots = listOf("09:00-10:00 AM", "10:00-11:00 AM", "11:00-12:00 PM", "12:00-01:00 PM", "02:00-03:00 PM", "03:00-04:00 PM")
    
    val lectures = listOf("Mobile App Dev", "Machine Learning", "Cyber Security", "Soft Engineering", "Big Data Analysis", "Cloud Computing", "AI", "IoT", "Data Structures", "Networks", "Blockchain", "Graphics", "Optimization", "Compiler Design", "DLD")
    val selectedStudents = remember { mutableStateListOf<String>() }
    var selectedLectureFilter by remember { mutableStateOf("All") }

    BaseUniqueScreen("ATTENDANCE", navController) {
        if (isTeacher) {
            var selectedSubjectByTeacher by remember { mutableStateOf(teacherSubjectsList.firstOrNull() ?: "") }
            var selectedTimeSlot by remember { mutableStateOf(timeSlots.first()) }
            var isAlreadyMarked by remember { mutableStateOf(false) }

            LaunchedEffect(selectedSubjectByTeacher) {
                isAlreadyMarked = viewModel.isAttendanceAlreadyMarkedForSubject(selectedSubjectByTeacher, assignedSection)
            }

            Text("TEACHER: $userName", color = DeepOcean, fontWeight = FontWeight.Bold)
            Text("SECTION: $assignedSection", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("SELECT SUBJECT", fontWeight = FontWeight.Bold, color = DeepOcean, fontSize = 12.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                items(teacherSubjectsList) { sub ->
                    FilterChip(selected = selectedSubjectByTeacher == sub, onClick = { selectedSubjectByTeacher = sub }, label = { Text(sub) })
                }
            }
            
            Text("SELECT TIME SLOT", fontWeight = FontWeight.Bold, color = DeepOcean, fontSize = 12.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                items(timeSlots) { slot ->
                    FilterChip(selected = selectedTimeSlot == slot, onClick = { selectedTimeSlot = slot }, label = { Text(slot) })
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            if (isAlreadyMarked) {
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f))) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Attendance already marked for $selectedSubjectByTeacher today.", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text("MARK ATTENDANCE FOR $selectedSubjectByTeacher ($selectedTimeSlot)", fontWeight = FontWeight.Bold, color = DeepOcean)
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(studentsInSection) { studentData ->
                    val (nameAndId, _) = studentData
                    val (name, id) = nameAndId
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.5f)).padding(8.dp)) {
                        Checkbox(checked = selectedStudents.contains(id), onCheckedChange = { if (it) selectedStudents.add(id) else selectedStudents.remove(id) }, colors = CheckboxDefaults.colors(checkedColor = SkyBlue), enabled = !isAlreadyMarked)
                        Column {
                            Text(name, fontWeight = FontWeight.Bold, color = DeepOcean)
                            Text(id, fontSize = 11.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(if (selectedStudents.contains(id)) "Present" else "Absent", color = if (selectedStudents.contains(id)) Color(0xFF2E7D32) else Color.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
            
            Button(
                onClick = { 
                    if (isAlreadyMarked) {
                        Toast.makeText(context, "Cannot submit: Attendance already marked today.", Toast.LENGTH_SHORT).show()
                    } else {
                        studentsInSection.forEach { studentData ->
                            val (nameAndId, _) = studentData
                            val (name, id) = nameAndId
                            val status = if (selectedStudents.contains(id)) "Present" else "Absent"
                            viewModel.markAttendance(name, id, assignedSection, "$selectedSubjectByTeacher ($selectedTimeSlot)", status)
                        }
                        Toast.makeText(context, "Attendance Submitted for $selectedSubjectByTeacher", Toast.LENGTH_SHORT).show()
                        scope.launch { isAlreadyMarked = true }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (isAlreadyMarked) Color.Gray else SkyBlue),
                shape = RoundedCornerShape(12.dp),
                enabled = !isAlreadyMarked
            ) { Text("SUBMIT ATTENDANCE", fontWeight = FontWeight.Bold) }
        } else {
            // Student View
            val overallTotal = records.size
            val overallPresent = records.count { it.status == "Present" }
            val overallPercent = if (overallTotal > 0) (overallPresent * 100 / overallTotal) else 0

            val calendar = Calendar.getInstance()
            val currentWeek = calendar.get(Calendar.WEEK_OF_YEAR)
            val currentMonth = calendar.get(Calendar.MONTH)
            // Use consistent format: yyyy-MM-dd HH:mm
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            
            val weeklyRecords = records.filter {
                try {
                    val date = sdf.parse(it.date)
                    val cal = Calendar.getInstance().apply { time = date!! }
                    cal.get(Calendar.WEEK_OF_YEAR) == currentWeek
                } catch (e: Exception) { false }
            }
            val monthlyRecords = records.filter {
                try {
                    val date = sdf.parse(it.date)
                    val cal = Calendar.getInstance().apply { time = date!! }
                    cal.get(Calendar.MONTH) == currentMonth
                } catch (e: Exception) { false }
            }
            
            val weeklyPercent = if (weeklyRecords.isNotEmpty()) (weeklyRecords.count { it.status == "Present" } * 100 / weeklyRecords.size) else 0
            val monthlyPercent = if (monthlyRecords.isNotEmpty()) (monthlyRecords.count { it.status == "Present" } * 100 / monthlyRecords.size) else 0

            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = SkyBlue.copy(alpha = 0.1f)), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("OVERALL ATTENDANCE", fontWeight = FontWeight.Black, fontSize = 12.sp, color = DeepOcean)
                            Text("$overallPercent%", fontSize = 36.sp, fontWeight = FontWeight.Black, color = DeepOcean)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("TOTAL CLASSES", color = Color.Gray, fontSize = 12.sp)
                            Text("$overallTotal", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = DeepOcean)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("WEEKLY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DeepOcean.copy(alpha = 0.6f))
                            Text("$weeklyPercent%", fontWeight = FontWeight.Bold, color = DeepOcean)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("MONTHLY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DeepOcean.copy(alpha = 0.6f))
                            Text("$monthlyPercent%", fontWeight = FontWeight.Bold, color = DeepOcean)
                        }
                    }
                }
            }

            Text("SUBJECT WISE SUMMARY", fontWeight = FontWeight.Bold, color = DeepOcean)
            LazyRow(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = selectedLectureFilter == "All", onClick = { selectedLectureFilter = "All" }, label = { Text("All") }) }
                items(lectures) { lecture -> FilterChip(selected = selectedLectureFilter == lecture, onClick = { selectedLectureFilter = lecture }, label = { Text(lecture) }) }
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                if (selectedLectureFilter == "All") {
                    items(lectures) { lecture ->
                        val subjectRecords = records.filter { it.lecture.contains(lecture) }
                        val subTotal = subjectRecords.size
                        val subPresent = subjectRecords.count { it.status == "Present" }
                        val subPercent = if (subTotal > 0) (subPresent * 100 / subTotal) else 0
                        
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, LightSkyBlue)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lecture, fontWeight = FontWeight.Bold, color = DeepOcean)
                                    Text("$subPresent / $subTotal classes", fontSize = 12.sp, color = Color.Gray)
                                }
                                Box(modifier = Modifier.size(40.dp).background(if (subPercent >= 75) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), CircleShape), contentAlignment = Alignment.Center) {
                                     Text("$subPercent%", fontWeight = FontWeight.Black, color = if (subPercent >= 75) Color(0xFF2E7D32) else Color.Red, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else {
                    items(records.filter { it.lecture.contains(selectedLectureFilter) }) { record ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(record.lecture, fontWeight = FontWeight.Bold, color = DeepOcean)
                                    Text(record.date, fontSize = 12.sp, color = Color.Gray)
                                }
                                Box(modifier = Modifier.size(45.dp).background(if (record.status == "Present") Color(0xFF2E7D32) else Color.Red, CircleShape), contentAlignment = Alignment.Center) {
                                    Text(if (record.status == "Present") "P" else "A", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimetableScreen(navController: NavController, isTeacher: Boolean, section: String, teacherName: String) {
    var selectedDay by remember { mutableStateOf("Monday") }
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
    
    val timetableData = listOf(
        // Section A (Teachers: Rajesh, Amit, Vikram, Anil, Ravi)
        TimetableItem("Monday", "09:00 AM", "Mobile App Dev", "Dr. Rajesh Kumar", "Section A"),
        TimetableItem("Monday", "10:30 AM", "Cyber Security", "Dr. Amit Sharma", "Section A"),
        TimetableItem("Monday", "12:00 PM", "Big Data Analysis", "Mr. Vikram Singh", "Section A"),
        TimetableItem("Monday", "01:30 PM", "Discrete Maths", "Prof. Anil Mehta", "Section A"),
        TimetableItem("Monday", "03:00 PM", "Embedded Systems", "Dr. Ravi Shastri", "Section A"),

        TimetableItem("Tuesday", "09:00 AM", "Cloud Computing", "Dr. Rajesh Kumar", "Section A"),
        TimetableItem("Tuesday", "10:30 AM", "Data Structures", "Dr. Amit Sharma", "Section A"),
        TimetableItem("Tuesday", "12:00 PM", "IoT", "Mr. Vikram Singh", "Section A"),
        TimetableItem("Tuesday", "01:30 PM", "Python", "Prof. Anil Mehta", "Section A"),
        TimetableItem("Tuesday", "03:00 PM", "Microprocessors", "Dr. Ravi Shastri", "Section A"),

        TimetableItem("Wednesday", "09:00 AM", "Networks", "Dr. Rajesh Kumar", "Section A"),
        TimetableItem("Wednesday", "10:30 AM", "DLD", "Dr. Amit Sharma", "Section A"),
        TimetableItem("Wednesday", "12:00 PM", "Blockchain", "Mr. Vikram Singh", "Section A"),
        TimetableItem("Wednesday", "01:30 PM", "C++", "Prof. Anil Mehta", "Section A"),
        TimetableItem("Wednesday", "03:00 PM", "VLSI", "Dr. Ravi Shastri", "Section A"),

        TimetableItem("Thursday", "09:00 AM", "Linux Admin", "Dr. Rajesh Kumar", "Section A"),
        TimetableItem("Thursday", "10:30 AM", "Ethical Hacking", "Dr. Amit Sharma", "Section A"),
        TimetableItem("Thursday", "12:00 PM", "5G Networks", "Mr. Vikram Singh", "Section A"),
        TimetableItem("Thursday", "01:30 PM", "Algorithms", "Prof. Anil Mehta", "Section A"),
        TimetableItem("Thursday", "03:00 PM", "Statistics", "Dr. Ravi Shastri", "Section A"),

        TimetableItem("Friday", "09:00 AM", "Mobile App Dev", "Dr. Rajesh Kumar", "Section A"),
        TimetableItem("Friday", "10:30 AM", "Cyber Security", "Dr. Amit Sharma", "Section A"),
        TimetableItem("Friday", "12:00 PM", "Big Data Analysis", "Mr. Vikram Singh", "Section A"),
        TimetableItem("Friday", "01:30 PM", "Discrete Maths", "Prof. Anil Mehta", "Section A"),
        TimetableItem("Friday", "03:00 PM", "Embedded Systems", "Dr. Ravi Shastri", "Section A"),

        // Section B (Teachers: Smita, Neha, Sunita, Pooja, Kavita)
        TimetableItem("Monday", "09:00 AM", "Machine Learning", "Prof. Smita Patil", "Section B"),
        TimetableItem("Monday", "10:30 AM", "Soft Engineering", "Ms. Neha Gupta", "Section B"),
        TimetableItem("Monday", "12:00 PM", "Robotics", "Dr. Sunita Kapoor", "Section B"),
        TimetableItem("Monday", "01:30 PM", "DBMS", "Ms. Pooja Rani", "Section B"),
        TimetableItem("Monday", "03:00 PM", "Soft Skills", "Ms. Kavita Jain", "Section B"),

        TimetableItem("Tuesday", "09:00 AM", "AI", "Prof. Smita Patil", "Section B"),
        TimetableItem("Tuesday", "10:30 AM", "Graphics", "Ms. Neha Gupta", "Section B"),
        TimetableItem("Tuesday", "12:00 PM", "Compiler Design", "Dr. Sunita Kapoor", "Section B"),
        TimetableItem("Tuesday", "01:30 PM", "Web Tech", "Ms. Pooja Rani", "Section B"),
        TimetableItem("Tuesday", "03:00 PM", "Ethics", "Ms. Kavita Jain", "Section B"),

        TimetableItem("Wednesday", "09:00 AM", "Optimization", "Prof. Smita Patil", "Section B"),
        TimetableItem("Wednesday", "10:30 AM", "UI/UX", "Ms. Neha Gupta", "Section B"),
        TimetableItem("Wednesday", "12:00 PM", "OS", "Dr. Sunita Kapoor", "Section B"),
        TimetableItem("Wednesday", "01:30 PM", "Software Testing", "Ms. Pooja Rani", "Section B"),
        TimetableItem("Wednesday", "03:00 PM", "Psychology", "Ms. Kavita Jain", "Section B"),

        TimetableItem("Thursday", "09:00 AM", "Computer Vision", "Prof. Smita Patil", "Section B"),
        TimetableItem("Thursday", "10:30 AM", "HCI", "Ms. Neha Gupta", "Section B"),
        TimetableItem("Thursday", "12:00 PM", "Real Time Systems", "Dr. Sunita Kapoor", "Section B"),
        TimetableItem("Thursday", "01:30 PM", "Data Mining", "Ms. Pooja Rani", "Section B"),
        TimetableItem("Thursday", "03:00 PM", "Organizational Behavior", "Ms. Kavita Jain", "Section B"),

        TimetableItem("Friday", "09:00 AM", "Machine Learning", "Prof. Smita Patil", "Section B"),
        TimetableItem("Friday", "10:30 AM", "Soft Engineering", "Ms. Neha Gupta", "Section B"),
        TimetableItem("Friday", "12:00 PM", "Robotics", "Dr. Sunita Kapoor", "Section B"),
        TimetableItem("Friday", "01:30 PM", "DBMS", "Ms. Pooja Rani", "Section B"),
        TimetableItem("Friday", "03:00 PM", "Soft Skills", "Ms. Kavita Jain", "Section B")
    )
    val displayData = (if (isTeacher) timetableData.filter { it.teacher == teacherName } else timetableData.filter { it.section == section })
        .filter { it.day == selectedDay }

    BaseUniqueScreen("TIMETABLE", navController) {
        LazyRow(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(days) { day ->
                FilterChip(selected = selectedDay == day, onClick = { selectedDay = day }, label = { Text(day) })
            }
        }
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (displayData.isEmpty()) {
                item { Text("No classes scheduled for $selectedDay", color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
            }
            items(displayData) { item ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.2f)), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(item.time, fontWeight = FontWeight.Black, color = SkyBlue, modifier = Modifier.width(80.dp))
                        Column { Text(item.subject, fontWeight = FontWeight.ExtraBold, color = DeepOcean); Text(if (isTeacher) "Section: ${item.section}" else "Prof: ${item.teacher}", fontSize = 12.sp, color = Color.Gray) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeesScreen(navController: NavController, isTeacher: Boolean, userId: String, userName: String, viewModel: ERPViewModel = viewModel()) {
    val feeRecord by viewModel.getFeeRecordForStudent(userId).collectAsState(initial = null)
    val allFeeRecords by viewModel.allFeeRecords.collectAsState(initial = emptyList())
    var selectedMethod by remember { mutableStateOf("UPI / GPay") }
    var paymentDetailInput by remember { mutableStateOf("") }
    val paymentMethods = listOf("UPI / GPay", "Credit/Debit Card", "Net Banking", "Wallet", "EMI Option")
    val context = LocalContext.current

    BaseUniqueScreen("FEES & PAYMENTS", navController) {
        if (isTeacher) {
            Text("ALL STUDENT PAYMENTS", color = Color.Gray, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn {
                items(allFeeRecords) { record ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(record.studentName, fontWeight = FontWeight.Bold)
                                Text(if (record.isPaid) "PAID" else "PENDING", color = if (record.isPaid) Color(0xFF2E7D32) else Color.Red, fontWeight = FontWeight.Black)
                            }
                            Text("ID: ${record.studentId} • ₹${record.totalAmount}", color = Color.Gray, fontSize = 12.sp)
                            if (record.isPaid) {
                                Text("Method: ${record.paymentMethod}", fontSize = 11.sp, color = SkyBlue)
                                Text("Details: ${record.paymentDetails}", fontSize = 11.sp, color = Color.Gray)
                                Text("Date: ${record.paymentDate}", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        } else {
            if (feeRecord?.isPaid == true) {
                Card(modifier = Modifier.fillMaxWidth().height(220.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)), shape = RoundedCornerShape(28.dp)) {
                    Column(modifier = Modifier.fillMaxSize().padding(30.dp), verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        Text("FEES FULLY PAID", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("Method: ${feeRecord!!.paymentMethod}", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                        Text("Details: ${feeRecord!!.paymentDetails}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        Text("Paid on: ${feeRecord!!.paymentDate}", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth().height(120.dp), colors = CardDefaults.cardColors(containerColor = SkyBlue), shape = RoundedCornerShape(28.dp)) {
                    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                        Text("TOTAL DUES", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.Black)
                        Text("₹ 25,000.00", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("SELECT PAYMENT METHOD", color = Color.Gray, fontSize = 12.sp)
                LazyColumn(modifier = Modifier.height(180.dp)) {
                    items(paymentMethods) { method ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(RoundedCornerShape(12.dp)).background(if (selectedMethod == method) LightSkyBlue else Color.Transparent).clickable { selectedMethod = method }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedMethod == method, onClick = { selectedMethod = method })
                            Text(method, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                val hint = when(selectedMethod) {
                    "UPI / GPay" -> "Enter UPI ID (e.g. name@okaxis)"
                    "Credit/Debit Card" -> "Enter Card Number (16 digits)"
                    "Net Banking" -> "Enter Bank Name"
                    else -> "Enter account details"
                }
                OutlinedTextField(
                    value = paymentDetailInput,
                    onValueChange = { paymentDetailInput = it },
                    label = { Text(hint) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(color = Color.Black),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SkyBlue)
                )

                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { 
                        if (paymentDetailInput.isNotEmpty()) {
                            viewModel.payFees(userId, userName, selectedMethod, paymentDetailInput)
                            Toast.makeText(context, "Payment Successful", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please enter payment details", Toast.LENGTH_SHORT).show()
                        }
                    }, 
                    modifier = Modifier.fillMaxWidth().height(60.dp), 
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue), 
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("PAY NOW", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentScreen(navController: NavController, isTeacher: Boolean, userId: String, userName: String, teacherSubject: String, assignedSection: String, viewModel: ERPViewModel = viewModel()) {
    val assignments by viewModel.allAssignments.collectAsState(initial = emptyList())
    var subject by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var fileName by remember { mutableStateOf("") }
    val context = LocalContext.current
    
    val teacherSubjectsList = teacherSubject.split(",").map { it.trim() }
    var selectedSubjectByTeacher by remember { mutableStateOf(teacherSubjectsList.firstOrNull() ?: "") }

    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri ->
        selectedFileUri = uri
        fileName = uri?.path?.split("/")?.last() ?: "Selected File"
    }

    BaseUniqueScreen("ASSIGNMENTS", navController) {
        if (isTeacher) {
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = LightSkyBlue.copy(alpha = 0.5f))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ASSIGN NEW TASK TO $assignedSection", color = SkyBlue, fontWeight = FontWeight.Bold)
                    
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        items(teacherSubjectsList) { sub ->
                            FilterChip(selected = selectedSubjectByTeacher == sub, onClick = { selectedSubjectByTeacher = sub }, label = { Text(sub) })
                        }
                    }

                    OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Deadline (e.g. 25th Nov)") }, modifier = Modifier.fillMaxWidth(), textStyle = TextStyle(color = Color.Black))
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { launcher.launch(arrayOf("*/*")) }, colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)) {
                        Icon(Icons.Default.AttachFile, null)
                        Text(" ATTACH REFERENCE (OPTIONAL)")
                    }
                    if (fileName.isNotEmpty()) Text("File: $fileName", fontSize = 12.sp, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { 
                        if (selectedSubjectByTeacher.isNotEmpty() && deadline.isNotEmpty()) {
                            viewModel.assignAssignment(userName, selectedSubjectByTeacher, if(fileName.isEmpty()) "Instruction Note" else fileName, selectedFileUri?.toString() ?: "", deadline, assignedSection)
                            Toast.makeText(context, "Assignment Assigned to Students", Toast.LENGTH_SHORT).show()
                            deadline = ""; fileName = ""; selectedFileUri = null
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("ASSIGN TO SECTION") }
                }
            }
        } else {
            // Student Upload View
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = LightSkyBlue.copy(alpha = 0.3f))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("UPLOAD COMPLETED ASSIGNMENT", color = DeepOcean, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject Name") }, modifier = Modifier.fillMaxWidth(), textStyle = TextStyle(color = Color.Black))
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { launcher.launch(arrayOf("*/*")) }, colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)) {
                        Icon(Icons.Default.CloudUpload, null)
                        Text("  SELECT SOFTCOPY")
                    }
                    if (fileName.isNotEmpty()) Text("File: $fileName", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { 
                        if (subject.isNotEmpty() && selectedFileUri != null) {
                            viewModel.uploadAssignment(userName, userId, subject, selectedFileUri!!, fileName, assignedSection)
                            Toast.makeText(context, "Assignment Submitted", Toast.LENGTH_SHORT).show()
                            subject = ""; selectedFileUri = null; fileName = ""
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("SUBMIT") }
                }
            }
        }

        val filteredAssignments = assignments.filter { 
            if (isTeacher) true // Teacher sees all (assigned by them + submitted to them)
            else it.section == assignedSection || it.studentId == userId // Student sees tasks for their section or their own submissions
        }

        Text(if(isTeacher) "RECENT SUBMISSIONS & TASKS" else "MY TASKS & SUBMISSIONS", fontWeight = FontWeight.Bold, color = DeepOcean)
        LazyColumn {
            items(filteredAssignments) { assignment ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = if(assignment.isTeacherAssigned) SkyBlue.copy(alpha = 0.1f) else Color.White), border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if(assignment.isTeacherAssigned) Icons.Default.Task else Icons.Default.Description, contentDescription = null, tint = if(assignment.isTeacherAssigned) DeepOcean else SkyBlue, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(assignment.subject, fontWeight = FontWeight.Bold)
                            Text(if(assignment.isTeacherAssigned) "Assigned By: ${assignment.studentName}" else "Submitted By: ${assignment.studentName} (${assignment.studentId})", fontSize = 12.sp, color = Color.Gray)
                            if (assignment.deadline != null) Text("Deadline: ${assignment.deadline}", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                            Text("File: ${assignment.fileName}", fontSize = 11.sp, color = SkyBlue)
                        }
                        if (assignment.isTeacherAssigned) {
                            Badge(containerColor = DeepOcean, contentColor = Color.White) { Text("NEW TASK", modifier = Modifier.padding(4.dp), fontSize = 10.sp) }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScreen(navController: NavController, isTeacher: Boolean, userId: String, teacherSubject: String, assignedSection: String, viewModel: ERPViewModel = viewModel()) {
    val examRecords by if (isTeacher) viewModel.allExamRecords.collectAsState(initial = emptyList()) else viewModel.getExamRecordsForStudent(userId).collectAsState(initial = emptyList())
    val context = LocalContext.current
    var studentIdInput by remember { mutableStateOf("") }
    var studentNameInput by remember { mutableStateOf("") }
    var examNameInput by remember { mutableStateOf("Mid-Term") }
    var marksInput by remember { mutableStateOf("") }
    var totalInput by remember { mutableStateOf("100") }

    BaseUniqueScreen("EXAMS & GRADES", navController) {
        if (isTeacher) {
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = LightSkyBlue.copy(alpha = 0.5f))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val teacherSubjectsList = teacherSubject.split(",").map { it.trim() }
                    var selectedSubjectByTeacher by remember { mutableStateOf(teacherSubjectsList.firstOrNull() ?: "") }
                    
                    Text("ADD MARKS", color = SkyBlue, fontWeight = FontWeight.Bold)
                    
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        items(teacherSubjectsList) { sub ->
                            FilterChip(selected = selectedSubjectByTeacher == sub, onClick = { selectedSubjectByTeacher = sub }, label = { Text(sub) })
                        }
                    }

                    OutlinedTextField(value = studentIdInput, onValueChange = { studentIdInput = it }, label = { Text("Student ID") }, modifier = Modifier.fillMaxWidth(), textStyle = TextStyle(color = Color.Black))
                    OutlinedTextField(value = studentNameInput, onValueChange = { studentNameInput = it }, label = { Text("Student Name") }, modifier = Modifier.fillMaxWidth(), textStyle = TextStyle(color = Color.Black))
                    
                    Row {
                         OutlinedTextField(value = marksInput, onValueChange = { marksInput = it }, label = { Text("Marks") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), textStyle = TextStyle(color = Color.Black))
                         Spacer(modifier = Modifier.width(8.dp))
                         OutlinedTextField(value = totalInput, onValueChange = { totalInput = it }, label = { Text("Total") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), textStyle = TextStyle(color = Color.Black))
                    }
                    Button(onClick = { 
                        if (studentIdInput.isNotEmpty() && marksInput.isNotEmpty()) {
                            val m = marksInput.toIntOrNull() ?: 0
                            val t = totalInput.toIntOrNull() ?: 100
                            val g = if (m >= 90) "A+" else if (m >= 75) "A" else "B"
                            viewModel.addExamRecord(studentIdInput, studentNameInput, selectedSubjectByTeacher, examNameInput, m, t, g)
                            Toast.makeText(context, "Mark Added for $studentNameInput", Toast.LENGTH_SHORT).show()
                            studentIdInput = ""; studentNameInput = ""; marksInput = ""
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("SAVE RECORD") }
                }
            }
        }
        Text("EXAM HISTORY", fontWeight = FontWeight.Bold, color = DeepOcean)
        LazyColumn {
            items(examRecords) { record ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column { 
                            Text(record.subject, fontWeight = FontWeight.Bold)
                            if (isTeacher) Text("Student: ${record.studentName} (${record.studentId})", fontSize = 12.sp, color = DeepOcean)
                            Text("${record.examName} • ${record.date}", fontSize = 12.sp, color = Color.Gray) 
                        }
                        Column(horizontalAlignment = Alignment.End) { 
                            Text("${record.marksObtained}/${record.totalMarks}", fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Text("Grade: ${record.grade}", color = SkyBlue, fontWeight = FontWeight.Bold) 
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(navController: NavController, isTeacher: Boolean, userId: String, userName: String, viewModel: ERPViewModel = viewModel()) {
    val examRecords by if (isTeacher) viewModel.allExamRecords.collectAsState(initial = emptyList()) else viewModel.getExamRecordsForStudent(userId).collectAsState(initial = emptyList())

    BaseUniqueScreen("RESULTS", navController) {
        if (isTeacher) {
            Text("STUDENT PERFORMANCE OVERVIEW", fontWeight = FontWeight.Black, color = DeepOcean, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(16.dp))
            
            if (examRecords.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No results published yet.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(examRecords) { record ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(record.studentName, fontWeight = FontWeight.ExtraBold, color = DeepOcean)
                                    Text("ID: ${record.studentId} | ${record.subject}", fontSize = 12.sp, color = Color.Gray)
                                    Text("${record.examName} - ${record.date}", fontSize = 11.sp, color = SkyBlue)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${record.marksObtained}/${record.totalMarks}", fontWeight = FontWeight.Black, fontSize = 20.sp, color = DeepOcean)
                                    Badge(containerColor = if (record.marksObtained >= (record.totalMarks * 0.4)) Color(0xFF2E7D32) else Color.Red) {
                                        Text(record.grade, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column {
                Text("MY ACADEMIC PERFORMANCE", fontWeight = FontWeight.Black, color = DeepOcean, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(16.dp))
                
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SkyBlue.copy(alpha = 0.1f)), shape = RoundedCornerShape(20.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("OVERALL CGPA", fontWeight = FontWeight.Bold, color = DeepOcean, fontSize = 12.sp)
                        Text("8.82", fontWeight = FontWeight.Black, fontSize = 42.sp, color = SkyBlue)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SkyBlue.copy(alpha = 0.2f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Credits Earned: 124", fontSize = 12.sp, color = Color.Gray)
                            Text("Rank: 5th in Section", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Text("SEMESTER WISE BREAKDOWN", fontWeight = FontWeight.Bold, color = DeepOcean)
                Spacer(modifier = Modifier.height(8.dp))
                
                val semesters = listOf(
                    "Semester 1" to "8.5", "Semester 2" to "8.2", "Semester 3" to "8.9",
                    "Semester 4" to "8.7", "Semester 5" to "9.1", "Semester 6" to "8.8"
                )
                
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(semesters) { (sem, gpa) ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, LightSkyBlue)) {
                            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(sem, fontWeight = FontWeight.Bold, color = DeepOcean)
                                Text(gpa, fontWeight = FontWeight.Black, color = SkyBlue, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable fun LibraryScreen(navController: NavController) { BaseUniqueScreen("LIBRARY", navController) { LazyColumn { items(listOf("Clean Code - Robert C. Martin", "The Pragmatic Programmer", "Introduction to Algorithms", "Kotlin Programming: The Big Nerd Ranch Guide", "UI Design Principles", "Cracking the Coding Interview", "Design Patterns: Elements of Reusable Object-Oriented Software", "Head First Java", "Computer Networking: A Top-Down Approach", "Operating System Concepts", "Artificial Intelligence: A Modern Approach", "Deep Learning with Python", "Database System Concepts", "Discrete Mathematics and its Applications", "The C++ Programming Language", "Effective Java", "Python Crash Course", "Automate the Boring Stuff with Python", "Java: The Complete Reference", "Refactoring: Improving the Design of Existing Code")) { book -> Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Row(modifier = Modifier.padding(16.dp)) { Icon(Icons.Default.Book, null); Spacer(Modifier.width(16.dp)); Text(book) } } } } } }

@Composable fun EventScreen(navController: NavController) {
    val context = LocalContext.current
    BaseUniqueScreen("EVENTS", navController) {
        Column {
            Text("CAMPUS EVENTS", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            val events = dummyEvents()
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(events) { event ->
                    Card(modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, LightSkyBlue)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(event.first, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DeepOcean)
                            Text("Date: ${event.second}", fontSize = 14.sp, color = Color.Gray)
                            Text("Location: ${event.third}", fontSize = 14.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { Toast.makeText(context, "Registered for ${event.first}", Toast.LENGTH_SHORT).show() },
                                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("REGISTER NOW", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

fun dummyEvents() = listOf(
    Triple("Tech Fest 2024", "15th Nov - 17th Nov", "Main Auditiorium"),
    Triple("Annual Sports Day", "20th Dec", "Sports Ground"),
    Triple("Cultural Night", "5th Jan 2025", "Open Theater"),
    Triple("Hackathon 2.0", "12th Feb 2025", "IT Block Lab 5"),
    Triple("Placement Seminar", "18th Feb 2025", "Speaker: Google HR"),
    Triple("Yoga Workshop", "21st June", "Morning 6 AM")
)

@Composable fun SyllabusScreen(navController: NavController) { BaseUniqueScreen("SYLLABUS", navController) { Column { Text("B.TECH COMPUTER SCIENCE 2024-25", fontWeight = FontWeight.Bold); Spacer(modifier = Modifier.height(16.dp)); Text("Year 1: Applied Maths, Physics, C Programming, Graphics"); HorizontalDivider(); Text("Year 2: Data Structures, OOPs, DLD, Discrete Maths"); HorizontalDivider(); Text("Year 3: OS, DBMS, Software Engineering, Networks"); HorizontalDivider(); Text("Year 4: AI, Cloud Computing, Big Data, Major Project") } } }
@Composable fun FacultyScreen(navController: NavController) { BaseUniqueScreen("FACULTY", navController) { LazyColumn { items(listOf("Dr. Rajesh Kumar - HOD CS", "Prof. Smita Patil - Machine Learning", "Dr. Amit Sharma - Cyber Security", "Ms. Neha Gupta - Software Engineering", "Mr. Vikram Singh - Big Data", "Dr. Sunita Kapoor - AI Specialist", "Prof. Anil Mehta - Networks Expert", "Ms. Pooja Rani - Database Admin", "Dr. Ravi Shastri - Mathematics", "Ms. Kavita Jain - Soft Skills")) { faculty -> Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Row(modifier = Modifier.padding(16.dp)) { Icon(Icons.Default.Person, null); Spacer(Modifier.width(16.dp)); Text(faculty) } } } } } }
@Composable fun NoticeScreen(navController: NavController) { BaseUniqueScreen("NOTICES", navController) { Column { Text("IMPORTANT NOTICES", fontWeight = FontWeight.Bold); Spacer(Modifier.height(16.dp)); Text("1. Holiday on 1st Nov (Diwali)", color = Color.Red); HorizontalDivider(); Text("2. Exam Schedule Released for Mid-Term (Check Notice Board)"); HorizontalDivider(); Text("3. Fee Submission Deadline extended to 10th Nov"); HorizontalDivider(); Text("4. Placement Drive by Google on 20th Nov - Registration open"); HorizontalDivider(); Text("5. Library remains open till 8 PM during exams"); HorizontalDivider(); Text("6. Workshop on Android Dev using Jetpack Compose on 15th Dec"); HorizontalDivider(); Text("7. Winter Vacations from 25th Dec to 5th Jan"); HorizontalDivider(); Text("8. ID Card mandatory for entry from next week") } } }
@Composable fun TransportScreen(navController: NavController) { BaseUniqueScreen("TRANSPORT", navController) { Column { Text("BUS ROUTES & SCHEDULE", fontWeight = FontWeight.Bold); Spacer(Modifier.height(8.dp)); Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Column(Modifier.padding(16.dp)) { Text("Route 1: Delhi (CP, Sarita Vihar) - Faridabad", fontWeight = FontWeight.Bold); Text("Departure: 7:30 AM | Arrival: 8:45 AM") } }; Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Column(Modifier.padding(16.dp)) { Text("Route 2: Gurgaon (MG Road, Huda City) - Faridabad", fontWeight = FontWeight.Bold); Text("Departure: 7:15 AM | Arrival: 8:50 AM") } }; Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Column(Modifier.padding(16.dp)) { Text("Route 3: Noida (Sec 18, 37, 62) - Faridabad", fontWeight = FontWeight.Bold); Text("Departure: 7:00 AM | Arrival: 8:40 AM") } }; Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Column(Modifier.padding(16.dp)) { Text("Route 4: Faridabad Local (Old, Ballabgarh, Nit)", fontWeight = FontWeight.Bold); Text("Departure: 8:00 AM | Arrival: 8:30 AM") } }; Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Column(Modifier.padding(16.dp)) { Text("Route 5: Palwal - Faridabad", fontWeight = FontWeight.Bold); Text("Departure: 6:45 AM | Arrival: 8:30 AM") } } } } }
@Composable fun HostelScreen(navController: NavController) { BaseUniqueScreen("HOSTEL INFORMATION", navController) { Column { Text("HOSTEL ACCOMMODATION", fontWeight = FontWeight.Bold); Spacer(Modifier.height(8.dp)); Text("Block A: Boys Hostel (Single/Double sharing AC/Non-AC)"); HorizontalDivider(); Text("Block B: Boys Hostel (Triple sharing Non-AC)"); HorizontalDivider(); Text("Block C: Girls Hostel (Single/Double sharing AC)"); HorizontalDivider(); Text("Block D: Staff Quarters"); HorizontalDivider(); Text("Mess Menu updated for November - Pure Veg"); HorizontalDivider(); Text("Laundry Services available: Mon, Wed, Fri"); HorizontalDivider(); Text("Hostel Warden Contact: 9876543210"); HorizontalDivider(); Text("Gym Timing: 5 PM to 9 PM") } } }
@Composable fun ProfileScreen(navController: NavController, isTeacher: Boolean, userName: String, userId: String, section: String, teacherSubject: String) { 
    BaseUniqueScreen("MY PROFILE", navController) { 
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) { 
            Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(100.dp), tint = SkyBlue)
            Text(userName, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = DeepOcean)
            Text(if (isTeacher) "Employee ID: $userId" else "Student ID: $userId | $section", fontSize = 16.sp, color = Color.Gray); Spacer(Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, LightSkyBlue)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Email: ${userName.lowercase().replace(" ",".")}@manavrachna.edu.in", fontWeight = FontWeight.Medium)
                    if (isTeacher) {
                        Text("Department: Computer Science & Engineering", fontWeight = FontWeight.Medium)
                        Text("Designation: Senior Professor", fontWeight = FontWeight.Medium)
                        Text("Specialization: $teacherSubject", fontWeight = FontWeight.Medium, color = SkyBlue)
                        Text("Assigned Section: $section", fontWeight = FontWeight.Medium)
                    } else {
                        Text("Course: B.Tech Computer Science", fontWeight = FontWeight.Medium)
                        Text("Admission Year: 2022", fontWeight = FontWeight.Medium)
                        Text("Blood Group: O+", fontWeight = FontWeight.Medium)
                    }
                }
            }
        } 
    } 
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(navController: NavController, isTeacher: Boolean, userId: String, userName: String, teacherSubject: String, viewModel: ERPViewModel = viewModel()) {
    var comment by remember { mutableStateOf("") }
    val context = LocalContext.current
    BaseUniqueScreen("FEEDBACK", navController) {
        if (!isTeacher) {
            OutlinedTextField(value = comment, onValueChange = { comment = it }, label = { Text("Your Feedback") }, modifier = Modifier.fillMaxWidth().height(150.dp), textStyle = TextStyle(color = Color.Black))
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { viewModel.submitFeedback(userName, userId, teacherSubject, 5, comment); comment = ""; Toast.makeText(context, "Submitted", Toast.LENGTH_SHORT).show() }, modifier = Modifier.fillMaxWidth()) { Text("SUBMIT") }
        } else {
            val feedbacks by viewModel.allFeedback.collectAsState(initial = emptyList())
            LazyColumn { items(feedbacks) { f -> Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Column(modifier = Modifier.padding(16.dp)) { Text(f.studentName, fontWeight = FontWeight.Bold); Text(f.comment) } } } }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, navController: NavController) {
    BaseUniqueScreen(title, navController) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("$title Feature Content", color = Color.Gray)
        }
    }
}
