package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.database.CommunityPost
import com.example.data.database.QuizRecord
import com.example.data.database.StudyTask
import com.example.ui.MainViewModel
import com.example.ui.PaperPYQ
import com.example.ui.TextbookBook
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppView(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val showUpgradeDialog = remember { mutableStateOf(false) }

    // Active Screen Container
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "App Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ScholarHub",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "Maharashtra SSC & HSC Core",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                },
                actions = {
                    // Quick stats indicators
                    profile?.let { p ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Active Streaks",
                                tint = Color(0xFFFF5722),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${p.streak}d",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Stars,
                                contentDescription = "XP points",
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${p.xp}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = { showUpgradeDialog.value = true },
                        modifier = Modifier.testTag("upgrade_button")
                    ) {
                        val isPremium = profile?.isPremium == true
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = "Subscription plan",
                            tint = if (isPremium) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                // Main bottom items setup
                val tabs = listOf(
                    Triple("home", "Home", Icons.Outlined.Home),
                    Triple("study", "Library", Icons.Outlined.MenuBook),
                    Triple("ai_chat", "AI Chat", Icons.Outlined.AutoAwesome),
                    Triple("community", "Forum", Icons.Outlined.Forum),
                    Triple("tools", "Planner", Icons.Outlined.Timelapse)
                )

                tabs.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = currentScreen == route,
                        onClick = { viewModel.navigateTo(route) },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                        modifier = Modifier.testTag("nav_tab_$route")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen router
            when (currentScreen) {
                "home" -> HomeScreen(viewModel, onOpenUpgrade = { showUpgradeDialog.value = true })
                "study" -> StudyScreen(viewModel)
                "ai_chat" -> AIChatScreen(viewModel)
                "community" -> CommunityScreen(viewModel)
                "tools" -> PlannerToolsScreen(viewModel)
                else -> HomeScreen(viewModel, onOpenUpgrade = { showUpgradeDialog.value = true })
            }

            // Upgrade subscription simulation overlay
            if (showUpgradeDialog.value) {
                UpgradePremiumDialog(
                    onDismiss = { showUpgradeDialog.value = false },
                    viewModel = viewModel,
                    isPremium = profile?.isPremium == true
                )
            }
        }
    }
}

// --- 1. HOME SCREEN IMPLEMENTATION ---

@Composable
fun HomeScreen(viewModel: MainViewModel, onOpenUpgrade: () -> Unit) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()

    var showRoleSelector by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Student Profile Widget
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_section"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            val brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.15f), Color.Transparent),
                                center = Offset(size.width * 0.8f, size.height * 0.3f),
                                radius = 250f
                            )
                            drawRect(brush)
                        }
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "Namaskar, ${profile?.name ?: "Student"}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${profile?.board} • ${profile?.grade}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }

                            // Role tag bubble with switcher action
                            Button(
                                onClick = { showRoleSelector = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (profile?.role) {
                                            "Student" -> Icons.Default.School
                                            "Teacher" -> Icons.Default.SupervisedUserCircle
                                            "Parent" -> Icons.Default.FamilyRestroom
                                            else -> Icons.Default.AdminPanelSettings
                                        },
                                        contentDescription = "Active role",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = profile?.role ?: "Student",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Drop role",
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Learning continuous statistics banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.08f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Flame Streak", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f))
                                Text("🔥 ${profile?.streak} Days", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Divider(modifier = Modifier.width(1.dp).height(30.dp).align(Alignment.CenterVertically))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Experience XP", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f))
                                Text("✨ ${profile?.xp} pts", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Divider(modifier = Modifier.width(1.dp).height(30.dp).align(Alignment.CenterVertically))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Account Tier", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f))
                                Text(
                                    text = if (profile?.isPremium == true) "👑 PREMIUM" else "🆓 Standard",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (profile?.isPremium == true) Color(0xFFFFB300) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expanded interactive Role Dashboard according to context
        item {
            Column {
                when (profile?.role) {
                    "Teacher" -> TeacherDashboardView(viewModel)
                    "Parent" -> ParentDashboardView(viewModel)
                    "Admin" -> AdminDashboardView(viewModel)
                    else -> StudentOverviewDashboardView(viewModel, onOpenUpgrade)
                }
            }
        }

        // NOTICE BOARD SECTION
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🚨 Notice Board Updates",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${notices.size} alerts",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        items(notices) { notice ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = if (notice.isImportant) BorderStroke(1.dp, MaterialTheme.colorScheme.error) else null,
                colors = CardDefaults.cardColors(
                    containerColor = if (notice.isImportant) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = notice.category,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        if (notice.isImportant) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PriorityHigh,
                                    contentDescription = "High Priority",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("URGENT", fontSize = 10.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = notice.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Author: ${notice.publisher}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text(notice.dateString, fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }

    // Role switcher dropdown sheet dialog simulation
    if (showRoleSelector) {
        AlertDialog(
            onDismissRequest = { showRoleSelector = false },
            title = { Text("Choose Context Role") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val roles = listOf(
                        Pair("Student", "Access all tutorials, AI chatbots, simulated quizzes, planner tools"),
                        Pair("Teacher", "Create class lectures notes, grade reviews, reply to dudas"),
                        Pair("Parent", "Inspect student logs, quiz scores, schedule reports and timetables"),
                        Pair("Admin", "Track state ranking boards, notice boards, app revenue analytics")
                    )

                    roles.forEach { (role, desc) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.switchRole(role)
                                    showRoleSelector = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (profile?.role == role) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when (role) {
                                        "Student" -> Icons.Default.School
                                        "Teacher" -> Icons.Default.SupervisedUserCircle
                                        "Parent" -> Icons.Default.FamilyRestroom
                                        else -> Icons.Default.AdminPanelSettings
                                    },
                                    contentDescription = role,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(role, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRoleSelector = false }) {
                    Text("Close")
                }
            }
        )
    }
}

// --- STUDENT ROLE OVERVIEW ---

@Composable
fun StudentOverviewDashboardView(viewModel: MainViewModel, onOpenUpgrade: () -> Unit) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Quick Shortcuts Row
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("⚡ Quick Access Shortcuts", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val quickButtons = listOf(
                        Triple("Pyq Section", Icons.Default.HistoryEdu, "study"),
                        Triple("Study Timer", Icons.Default.Timer, "tools"),
                        Triple("AI Doubts", Icons.Default.AutoAwesome, "ai_chat"),
                        Triple("Upgrade Hub", Icons.Default.WorkspacePremium, "upgrade")
                    )

                    quickButtons.forEach { (label, icon, route) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable {
                                    if (route == "upgrade") onOpenUpgrade()
                                    else viewModel.navigateTo(route)
                                }
                                .padding(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // Daily Countdown Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("⏰ Final SSC Board Exams 2027", fontSize = 11.sp, color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("245 Days Left", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        Text(" (Maharashtra Board)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.6f))
                    }
                }
                Icon(
                    imageVector = Icons.Default.HourglassBottom,
                    contentDescription = "Countdown timer icon",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Today's Study Planner Checklist Focus
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🎯 Today's Tasks & Goals", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    TextButton(onClick = { viewModel.navigateTo("tools") }) {
                        Text("Manage All")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (tasks.isEmpty()) {
                    Text("No goals logged for today. Create some in the Planner tab!", color = MaterialTheme.colorScheme.outline, fontSize = 12.sp)
                } else {
                    tasks.take(3).forEach { task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { viewModel.toggleTaskComplete(task) },
                                modifier = Modifier.testTag("task_check_${task.id}")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = task.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                )
                                if (task.description.isNotEmpty()) {
                                    Text(
                                        text = task.description,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TEACHER PANEL VIEW ---

@Composable
fun TeacherDashboardView(viewModel: MainViewModel) {
    var noteTitle by remember { mutableStateOf("") }
    var notePublisher by remember { mutableStateOf("Prof. Patil") }
    var noteSubject by remember { mutableStateOf("Mathematics") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("👨‍🏫 Teacher Management Panel", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Push updates, announce exam papers or upload board summaries here.", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = noteTitle,
                onValueChange = { noteTitle = it },
                label = { Text("Notice Title (e.g. Geometry formula cheat-sheet)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = noteSubject,
                    onValueChange = { noteSubject = it },
                    label = { Text("Subject") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = notePublisher,
                    onValueChange = { notePublisher = it },
                    label = { Text("Author") },
                    modifier = Modifier.weight(1.0f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (noteTitle.isNotEmpty()) {
                        viewModel.createBoardNotice(noteTitle, notePublisher, "School Notices", false)
                        noteTitle = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Publish, contentDescription = "Publish notice")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publish to Student Notice Board")
            }
        }
    }
}

// --- PARENT PERFORMANCE TRACKER SCREEN ---

@Composable
fun ParentDashboardView(viewModel: MainViewModel) {
    val quizHistory by viewModel.quizRecords.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("👪 Parent Tracking Portal", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Real-time telemetry reports of your child's mock performance & active hours.", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)

            Spacer(modifier = Modifier.height(12.dp))

            // Simulated charts Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Active Study Logs", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                        Text("12.5 hrs", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("This Week", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Attendance Score", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                        Text("98 %", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                        Text("Regular Scholar", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Avg Mock Score", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                        Text("85 %", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD81B60))
                        Text("Excellent Prep", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("📝 Child's Quiz Records Tracker", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))

            if (quizHistory.isEmpty()) {
                Text("No quizzes completed yet. Have your child take mock tests under the library tab!", color = MaterialTheme.colorScheme.outline, fontSize = 11.sp)
            } else {
                quizHistory.take(2).forEach { record ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${record.title} (${record.subject})", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("${record.score}/${record.total} marks", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

// --- ADMIN CONTROL VIEW WITH REVENUE GAUGUES ---

@Composable
fun AdminDashboardView(viewModel: MainViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("🛡️ Administrator Control Hub", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Admin platform telemetry showing revenue distributions and community reports.", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)

            Spacer(modifier = Modifier.height(12.dp))

            // Revenue and moderation widgets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Total earnings gauge progress style
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Simulated Monthly Revenue", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                        Text("₹ 4,32,100", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                    Text("Target: 100%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.createBoardNotice("State Board results schedule update released officially.", "Admin Desk", "Board Updates", true) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Trigger State Alert", fontSize = 11.sp)
                    }

                    Button(
                        onClick = { viewModel.createBoardNotice("Scholarship allocations list is now live.", "Govt Portal", "Scholarships", false) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Trigger Govt Alert", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}


// --- 2. STUDY / RESOURCE SCREEN ---

@Composable
fun StudyScreen(viewModel: MainViewModel) {
    var activeSubTab by remember { mutableStateOf("textbooks") } // "textbooks", "pyqs", "quizzes"

    // PDF viewer popup reader overlays
    var activeBookPDF by remember { mutableStateOf<TextbookBook?>(null) }
    var activePaperPDF by remember { mutableStateOf<PaperPYQ?>(null) }

    // Quiz module overlay states
    var activeQuizSubject by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("📚 Learning Resource Library", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        // Subtab controllers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                Pair("textbooks", "Textbooks"),
                Pair("pyqs", "PYQ Papers"),
                Pair("quizzes", "Mock Quiz")
            )
            tabs.forEach { (route, label) ->
                Button(
                    onClick = { activeSubTab = route },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("study_subtab_$route"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubTab == route) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        label,
                        color = if (activeSubTab == route) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Subtab contexts
        Box(modifier = Modifier.weight(1f)) {
            when (activeSubTab) {
                "textbooks" -> TextbooksScroller(
                    books = viewModel.staticTextbooks,
                    viewModel = viewModel,
                    onOpenBook = { activeBookPDF = it }
                )
                "pyqs" -> PYQPapersScroller(
                    papers = viewModel.staticPYQs,
                    viewModel = viewModel,
                    onOpenPaper = { activePaperPDF = it }
                )
                else -> QuizzesPortal(
                    onLaunchQuiz = { activeQuizSubject = it }
                )
            }
        }
    }

    // PDF eReader View Overlayer
    if (activeBookPDF != null) {
        TextbookEReaderOverlay(
            book = activeBookPDF!!,
            onClose = { activeBookPDF = null }
        )
    }

    if (activePaperPDF != null) {
        PaperModelSolutionsOverlay(
            paper = activePaperPDF!!,
            onClose = { activePaperPDF = null }
        )
    }

    if (activeQuizSubject != null) {
        InteractiveQuizPlayer(
            subject = activeQuizSubject!!,
            onClose = { activeQuizSubject = null },
            viewModel = viewModel
        )
    }
}

// Subtab components textbooks list
@Composable
fun TextbooksScroller(
    books: List<TextbookBook>,
    viewModel: MainViewModel,
    onOpenBook: (TextbookBook) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(books) { book ->
            val savedItems by viewModel.savedItems.collectAsStateWithLifecycle()
            val isDownloaded = savedItems.any { it.title == book.title && it.type == "Book" }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenBook(book) }
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = book.imageUrl,
                        contentDescription = book.title,
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(book.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${book.grade} • ${book.subject}", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "rating", tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                            Text(" ${book.rating} Rating", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                    Column {
                        IconButton(
                            onClick = { viewModel.toggleSaveBookmarkedItem(book.title, "Book", book.subject) }
                        ) {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                                contentDescription = "Download Book",
                                tint = if (isDownloaded) Color(0xFF4CAF50) else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }
}

// Subtab components PYQ papers list
@Composable
fun PYQPapersScroller(
    papers: List<PaperPYQ>,
    viewModel: MainViewModel,
    onOpenPaper: (PaperPYQ) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(papers) { paper ->
            val savedItems by viewModel.savedItems.collectAsStateWithLifecycle()
            val isDownloaded = savedItems.any { it.title == paper.title && it.type == "PYQ" }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPaper(paper) }
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.HistoryEdu,
                        contentDescription = "PYQ icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(paper.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${paper.grade} • ${paper.subject}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text("Archive depth: ${paper.group}", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                    }
                    IconButton(
                        onClick = { viewModel.toggleSaveBookmarkedItem(paper.title, "PYQ", paper.subject) }
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Save paper",
                            tint = if (isDownloaded) Color(0xFFFF9800) else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}

// Subtab components Mock Quizzes Selector
@Composable
fun QuizzesPortal(onLaunchQuiz: (String) -> Unit) {
    val quizSubjects = listOf(
        Triple("Mathematics", "Covers quadratic equations, dynamic progression limits, trigonometry values.", Icons.Default.Calculate),
        Triple("General Science", "Covers exothermic reactions, light refraction, lens matrices.", Icons.Default.Colorize),
        Triple("Social Sciences", "Covers historical movements, dynamic geo layers, Constitution outlines.", Icons.Default.Explore)
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("💡 Earn XP via Daily Timed Quizzes", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Attempting mock timed tests yields +15 XP points for each correct answer!", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }

        items(quizSubjects) { subject ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunchQuiz(subject.first) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = subject.third,
                        contentDescription = subject.first,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subject.first, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(subject.second, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start Quiz",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// Textbook PDF eReader simulation overlay page
@Composable
fun TextbookEReaderOverlay(book: TextbookBook, onClose: () -> Unit) {
    var highlightedText by remember { mutableStateOf<String?>(null) }
    var userDraftSummaryNote by remember { mutableStateOf("") }
    val simulatedPages = listOf(
        "Introduction to State Syllabus Class 10 Board guidelines. Ensure rigorous study of board papers and mock charts.",
        "Coordinate Geometry: If point A is (x1, y1) and B is (x2, y2), the distance formula is sqrt( (x2-x1)^2 + (y2-y1)^2 ).",
        "Practice exercises for SSC exams: solve equations of parallel lines and verify intercept equations."
    )
    var currentPage by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(book.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                    IconButton(onClick = onClose) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close reader")
                    }
                }

                Divider()

                // Book content display
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFBF4)) // Warm paper tone
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("PAGE ${currentPage + 1} of 3", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = simulatedPages[currentPage],
                            color = Color.Black,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Trigger text highlighter
                        TextButton(
                            onClick = { highlightedText = simulatedPages[currentPage] }
                        ) {
                            Icon(imageVector = Icons.Default.BorderColor, contentDescription = "Highlight", modifier = Modifier.size(16.dp))
                            Text(" Highlight Passage", fontSize = 11.sp, color = Color.DarkGray)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { if (currentPage > 0) currentPage-- },
                        enabled = currentPage > 0
                    ) {
                        Text("Prev")
                    }

                    Button(
                        onClick = { if (currentPage < 2) currentPage++ },
                        enabled = currentPage < 2
                    ) {
                        Text("Next")
                    }
                }

                highlightedText?.let {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9C3)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Highlight, contentDescription = "Highlight badge", tint = Color(0xFFCA8A04))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Saved to Highlights: \"$it\"", fontSize = 11.sp, color = Color.DarkGray)
                        }
                    }
                }

                OutlinedTextField(
                    value = userDraftSummaryNote,
                    onValueChange = { userDraftSummaryNote = it },
                    label = { Text("Take personal revision notes...") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// Solutions model PDF solutions key scanner list
@Composable
fun PaperModelSolutionsOverlay(paper: PaperPYQ, onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Model Answer Keys: ${paper.title}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    IconButton(onClick = onClose) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close answers")
                    }
                }

                Divider()

                Text("Section A: MCQ Solutions", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Q1: Answer (B) - 60 sq.cm. Ratio matches the proportional side lengths directly.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                Text("Q2: Answer (A) - Lens Focal length equation matches standard focal grids.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)

                Spacer(modifier = Modifier.height(8.dp))

                Text("Section B: Long Answer Step-by-Step", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "Proof for Theorem of Parallel Areas:\n" +
                            "1. Draw perpendicular heights from endpoints relative to baseline segments.\n" +
                            "2. Equate the height parameters since parallel boundaries yield isometric vertical limits.\n" +
                            "3. Apply Area = 0.5 * Base * Height equations accordingly. Q.E.D.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close Panel")
                }
            }
        }
    }
}

// Live interactive Timed Quiz Module screen player overlay
@Composable
fun InteractiveQuizPlayer(
    subject: String,
    onClose: () -> Unit,
    viewModel: MainViewModel
) {
    val qMaths = listOf(
        Triple("If point P is middle of AB with A(2,4) and B(6,8), coordinates are:", listOf("(4,6)", "(3,5)", "(5,7)", "(4,8)"), 0),
        Triple("If sin x = 4/5, then cos x is:", listOf("3/5", "3/4", "1/5", "2/5"), 0),
        Triple("Quadratic formula uses discriminant symbol delta matching code:", listOf("b^2 - 4ac", "b^2 + 4ac", "2a - b", "sqrt(a^2 + b^2)"), 0)
    )

    val qSciences = listOf(
        Triple("What reaction speed accelerates when exothermic temperature outputs cool?", listOf("Endothermic transition", "Combustion release", "Fission bounds", "Neutralization"), 0),
        Triple("Element with atomic number 12 is:", listOf("Magnesium", "Calcium", "Sodium", "Hydrogen"), 0),
        Triple("Velocity is defined as the change of rate of:", listOf("Displacement", "Mass inertia", "Friction", "Acceleration density"), 0)
    )

    val activeList = if (subject == "Mathematics") qMaths else qSciences

    var currentQIndex by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var currentScore by remember { mutableStateOf(0) }
    var quizDone by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!quizDone) {
                    val currentQ = activeList[currentQIndex]

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mock Quiz: $subject", fontWeight = FontWeight.Bold)
                        Text("Q ${currentQIndex + 1}/${activeList.size}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    LinearProgressIndicator(
                        progress = { (currentQIndex + 1) / activeList.size.toFloat() },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(text = currentQ.first, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    currentQ.second.forEachIndexed { optIndex, optionText ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selectedOption == optIndex) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                                .clickable { selectedOption = optIndex }
                                .padding(12.dp)
                                .testTag("option_${optIndex}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedOption == optIndex,
                                onClick = { selectedOption = optIndex }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = optionText, fontSize = 13.sp)
                        }
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedOption != null,
                        onClick = {
                            if (selectedOption == currentQ.third) {
                                currentScore += 1
                            }
                            if (currentQIndex + 1 < activeList.size) {
                                currentQIndex += 1
                                selectedOption = null
                            } else {
                                quizDone = true
                                viewModel.logQuizAttempt(
                                    title = "Daily Practice Test",
                                    score = currentScore,
                                    total = activeList.size,
                                    subject = subject
                                )
                            }
                        }
                    ) {
                        Text(if (currentQIndex + 1 < activeList.size) "Confirm & Continue" else "Finish Test")
                    }
                } else {
                    // Scorecard results
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = "Finished", tint = Color(0xFFFFC107), modifier = Modifier.size(56.dp))
                        Text("Timed Test Complete!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("You scored $currentScore out of ${activeList.size} correct answers.", fontSize = 14.sp)
                        
                        val earnedXp = currentScore * 15
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text("✨ +$earnedXp XP points earned!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                        }

                        Button(
                            onClick = onClose,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Return to Hub")
                        }
                    }
                }
            }
        }
    }
}


// --- 3. AI CHAT & SOLVER SUITE ---

@Composable
fun AIChatScreen(viewModel: MainViewModel) {
    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val isDoubtLoading by viewModel.isDoubtLoading.collectAsStateWithLifecycle()
    val solvedDoubt by viewModel.solvedDoubtAnswer.collectAsStateWithLifecycle()

    var textInput by remember { mutableStateOf("") }
    var doubtSubTab by remember { mutableStateOf("chat") } // "chat", "solver"

    var manualTypingDoubtText by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("Maths") }

    val controller = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("🤖 AI Dedicated Study Center", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        // Subtab toggle selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { doubtSubTab = "chat" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (doubtSubTab == "chat") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text("AI Conversation Tutor", fontSize = 10.sp, color = if (doubtSubTab == "chat") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = { doubtSubTab = "solver" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (doubtSubTab == "solver") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text("OCR Kamera solver", fontSize = 10.sp, color = if (doubtSubTab == "solver") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (doubtSubTab == "chat") {
            // Conversational area
            Box(modifier = Modifier.weight(1f)) {
                if (chatHistory.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Tutor AI", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("ScholarHub AI Chat Mentor", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Select an offline study shortcut prompt to begin:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)

                        Spacer(modifier = Modifier.height(14.dp))

                        val prePrompts = listOf(
                            "Create standard revision plan for SSC Coordinate geometry",
                            "Explain exothermic chemical equations Class 10 Board type",
                            "Give me 3 top expected questions on History Rise of Democracy"
                        )

                        prePrompts.forEach { p ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.sendChatMessage(p) }
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            ) {
                                Text(p, fontSize = 11.sp, modifier = Modifier.padding(12.dp), textAlign = TextAlign.Center)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(chatHistory) { (msg, isUser) ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                            ) {
                                Card(
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isUser) 16.dp else 0.dp,
                                        bottomEnd = if (isUser) 0.dp else 16.dp
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isUser) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth(0.85f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = if (isUser) "You" else "AI Chat Mentor",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = msg,
                                            fontSize = 13.sp,
                                            color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isChatLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("AI is resolving your answer guides...", fontSize = 11.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Ask any career or homework doubt...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        viewModel.sendChatMessage(textInput)
                        textInput = ""
                        controller?.hide()
                    })
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        viewModel.sendChatMessage(textInput)
                        textInput = ""
                        controller?.hide()
                    },
                    modifier = Modifier.testTag("send_chat_msg")
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send")
                }
            }
        } else {
            // Simulated Kamera OCR doubt resolver
            Column(
                modifier = Modifier
                    .weight(1.5f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("📸 OCR Question Solver Simulation", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Capture textbook questions using standard smartphone overlays to query step-by-step Gemini breakdowns.", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)

                        Spacer(modifier = Modifier.height(10.dp))

                        // Capture triggers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.solveInteractiveOCRQuestion("math") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Cam Maths")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Maths Snap", fontSize = 10.sp)
                            }

                            Button(
                                onClick = { viewModel.solveInteractiveOCRQuestion("science") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Cam Science")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Science Snap", fontSize = 10.sp)
                            }
                        }
                    }
                }

                // Normal textual doubt formulation panel
                Card {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("✍️ Or Type Doubt Question Manually", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val subjects = listOf("Maths", "Science", "History")
                            subjects.forEach { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = subj },
                                    label = { Text(subj, fontSize = 10.sp) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = manualTypingDoubtText,
                            onValueChange = { manualTypingDoubtText = it },
                            label = { Text("Enter detailed math equation or formula...") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                viewModel.askDoubtSolver(manualTypingDoubtText, selectedSubject)
                                controller?.hide()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Query AI Doubts Solved")
                        }
                    }
                }

                // AI solver answers block
                if (isDoubtLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                solvedDoubt?.let {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Solution", tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Solver Resolution Step-by-Step", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = it, fontSize = 13.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }
        }
    }
}


// --- 4. STUDENT SOCIAL DISCUSSION FORUM ---

@Composable
fun CommunityScreen(viewModel: MainViewModel) {
    val posts by viewModel.communityPosts.collectAsStateWithLifecycle()
    var postDraft by remember { mutableStateOf("") }
    var selectRoomCategory by remember { mutableStateOf("General") }

    val controller = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("👥 Student & Peer Discussion Forum", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        // Write new post card
        Card {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("💬 Express & Share Doubts to community", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val filterCats = listOf("General", "Maths", "Science", "Board Exams")
                    filterCats.forEach { cat ->
                        FilterChip(
                            selected = selectRoomCategory == cat,
                            onClick = { selectRoomCategory = cat },
                            label = { Text(cat, fontSize = 9.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = postDraft,
                    onValueChange = { postDraft = it },
                    placeholder = { Text("What is on your mind? Study tips, board queries...") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        viewModel.publishCommunityPost(postDraft, selectRoomCategory)
                        postDraft = ""
                        controller?.hide()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Publish Thread")
                }
            }
        }

        // List community posts
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(posts) { post ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = post.author.first().toString(), fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Row {
                                        Text(post.author, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                        ) {
                                            Text(post.authorRole, fontSize = 8.sp, modifier = Modifier.padding(horizontal = 4.dp), color = MaterialTheme.colorScheme.onSecondaryContainer)
                                        }
                                    }
                                    Text(
                                        text = "Sub: ${post.subject}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(post.content, fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = SimpleDateFormat("h:mm a, d MMM", Locale.getDefault()).format(Date(post.timestamp)),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline
                            )

                            Button(
                                onClick = { viewModel.upvotePost(post.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(30.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.ThumbUp, contentDescription = "upvote", modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${post.likes} Upvotes", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- 5. POMODORO TIMERS & WORK planners ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlannerToolsScreen(viewModel: MainViewModel) {
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val isRunning by viewModel.isPomodoroRunning.collectAsStateWithLifecycle()
    val timeLeft by viewModel.pomodoroTimeLeftSeconds.collectAsStateWithLifecycle()

    var taskTitleText by remember { mutableStateOf("") }
    var selectedTaskCat by remember { mutableStateOf("Homework") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("⏱️ Pomodoro Ticks & Study Planners", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // Circular countdown progress indicator timer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("🍅 Focus Pomodoro Tracker", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    // Circle timer countdown
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(160.dp)
                            .drawBehind {
                                val radiusFraction = timeLeft / 1500f
                                drawCircle(
                                    color = Color.LightGray.copy(alpha = 0.3f),
                                    style = Stroke(width = 10.dp.toPx())
                                )
                                drawArc(
                                    color = Color(0xFFFF5252),
                                    startAngle = -90f,
                                    sweepAngle = 360f * radiusFraction,
                                    useCenter = false,
                                    style = Stroke(width = 10.dp.toPx())
                                )
                            }
                    ) {
                        val mins = timeLeft / 60
                        val secs = timeLeft % 60
                        val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
                        Text(
                            text = formattedTime,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.togglePomodoro() },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) Color(0xFFFF8A80) else Color(0xFFFF5252)),
                            modifier = Modifier.testTag("toggle_pomodoro_button")
                        ) {
                            Icon(imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "pomodoro toggle")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isRunning) "Pause" else "Focus 25 Min")
                        }

                        OutlinedButton(onClick = { viewModel.resetPomodoro() }) {
                            Text("Reset")
                        }
                    }

                    // Simulated ambient sound
                    if (isRunning) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.MusicNote, contentDescription = "Ambient sound option", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Playing Ambient Zen Sound loop...", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Study scheduler details
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("📝 Add Scheduler Study Plan", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val categories = listOf("Homework", "Prep", "Goal")
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedTaskCat == cat,
                                onClick = { selectedTaskCat = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = taskTitleText,
                            onValueChange = { taskTitleText = it },
                            placeholder = { Text("E.g. Read Physics refraction notes") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                if (taskTitleText.isNotEmpty()) {
                                    viewModel.addNewStudyTask(taskTitleText, "", selectedTaskCat)
                                    taskTitleText = ""
                                }
                            },
                            modifier = Modifier.testTag("add_task_button")
                        ) {
                            Text("Add")
                        }
                    }
                }
            }
        }

        // Active List of all planner tasks
        items(tasks) { task ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = { viewModel.toggleTaskComplete(task) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = task.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = task.category,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    IconButton(onClick = { viewModel.deleteTask(task.id) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete task", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}


// --- SUBSCRIPTION PREM UPGRADE WINDOW MODAL ---

@Composable
fun UpgradePremiumDialog(
    onDismiss: () -> Unit,
    viewModel: MainViewModel,
    isPremium: Boolean
) {
    var couponText by remember { mutableStateOf("") }
    var couponMsg by remember { mutableStateOf<String?>(null) }
    var razorpayStep by remember { mutableStateOf("none") } // "none", "processing", "success"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.WorkspacePremium, contentDescription = "VIP", tint = Color(0xFFFFB300))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ScholarHub Premium VIP")
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                if (isPremium) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("🎉 All VIP premium privileges unlocked!", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            Text("Unlimited AI Chat Tutor answers, OCR doubt scanners, and direct premium textbook downloads.", fontSize = 11.sp, color = Color.DarkGray)
                        }
                    }
                } else {
                    Text("Unlock premium student privileges tailored to CBSE, ICSE, HSC, and Maharashtra Board SSC Exams core syllabus:")
                    Text("• 🌟 Unlimited step-by-step AI Doubt Tutor solvers")
                    Text("• 📘 Offline eReader premium class Textbook downloads")
                    Text("• 💯 Timed Mock full length tests answer keys")
                    Text("• 💰 Pricing: ₹199 / month relative standard plan")

                    OutlinedTextField(
                        value = couponText,
                        onValueChange = { couponText = it },
                        label = { Text("Enter Promo Coupon Code (Try: SCHOLAR50)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    couponMsg?.let {
                        Text(it, color = Color(0xFF4CAF50), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    if (razorpayStep == "processing") {
                        CircularProgressIndicator()
                        Text("Simulating Razorpay payment gateway handshake...", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        },
        confirmButton = {
            if (!isPremium) {
                val scope = rememberCoroutineScope()
                Button(
                    onClick = {
                        scope.launch {
                            razorpayStep = "processing"
                            delay(1200) // Gate simulated wait
                            viewModel.verifyPremiumUpgrade(couponText)
                            razorpayStep = "success"
                            couponMsg = "Coupon applied successfully. Premium Activated!"
                        }
                    },
                    modifier = Modifier.testTag("apply_coupon_button")
                ) {
                    Text("Activate Premium Hub")
                }
            } else {
                Button(onClick = onDismiss) {
                    Text("Done")
                }
            }
        },
        dismissButton = {
            if (!isPremium) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
