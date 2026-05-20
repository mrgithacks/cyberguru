package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.MarketTool
import com.example.data.model.ThreatBullet
import com.example.viewmodel.CyberGuruViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import kotlin.math.cos
import kotlin.math.sin

data class FeatureItem(val name: String, val route: String, val icon: ImageVector)


// --- Custom Cyber Colors ---
val CyberBlack = Color(0xFF07070C)
val Obsidian = Color(0xFF0F0F1A)
val NeonCyan = Color(0xFF00F0FF)
val NeonPurple = Color(0xFFBD00FF)
val ActiveGreen = Color(0xFF33FF33)
val AlertRed = Color(0xFFFF0055)
val CyberGray = Color(0xFF1B1B30)
val HologramBlue = Color(0x6000F0FF)

@Composable
fun CyberpunkBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(CyberBlack, Obsidian, Color(0xFF03030A))
                )
            )
    ) {
        // Subtle grid patterns in background
        Canvas(modifier = Modifier.fillMaxSize().alpha(0.06f)) {
            val gridSpacing = 40.dp.toPx()
            val w = size.width
            val h = size.height
            var x = 0f
            while (x < w) {
                drawLine(
                    color = NeonCyan,
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < h) {
                drawLine(
                    color = NeonCyan,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
                y += gridSpacing
            }
        }
        content()
    }
}

// Custom Cyber styled elements
@Composable
fun CyberCard(
    modifier: Modifier = Modifier,
    borderColor: Color = NeonCyan,
    glowOpacity: Float = 0.4f,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(12.dp),
                spotColor = borderColor,
                ambientColor = borderColor
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(listOf(borderColor, NeonPurple)),
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = Obsidian),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun CyberHeader(
    username: String,
    level: Int,
    xp: Int,
    rank: String,
    onProfileClick: () -> Unit,
    onDiagnosticsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .background(Color.Transparent),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).clickable { onProfileClick() }
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF151528))
                    .border(1.5.dp, NeonCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (username.length > 2) username.substring(0, 2).uppercase() else "IN",
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = username,
                    color = Color.White,
                    fontWeight = FontWeight.W700,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF2C103F), RoundedCornerShape(4.dp))
                            .border(1.dp, NeonPurple, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = rank,
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Lvl $level • $xp XP",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Signal scanning diagnostics status icon
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0F1B2B))
                    .border(1.dp, NeonCyan, RoundedCornerShape(8.dp))
                    .clickable { onDiagnosticsClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Device diagnostics",
                    tint = ReactiveNeonColor(NeonCyan, Color.Red),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// Helper color selector to alternate flashes
@Composable
fun ReactiveNeonColor(primary: Color, pulse: Color): Color {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_color")
    val fraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fraction"
    )
    return remember(fraction) {
        Color(
            red = primary.red * (1 - fraction) + pulse.red * fraction,
            green = primary.green * (1 - fraction) + pulse.green * fraction,
            blue = primary.blue * (1 - fraction) + pulse.blue * fraction,
            alpha = 1f
        )
    }
}

// --- 1. SPLASH SCREEN ---
@Composable
fun SplashScreen(onNavigateDone: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    var displayLog by remember { mutableStateOf("BOOTING_TACTICAL_INTERFACE...") }
    val logsSequence = listOf(
        "BOOTING_TACTICAL_INTERFACE...",
        "DECRYPTING_SECURE_VAULTS...",
        "ESTABLISHING_AI_CORE_LINK...",
        "INTEGRITY_CHECKS_SECURE_100%...",
        "GURU_ONLINE_NOMAD_IDENTIFIED..."
    )

    LaunchedEffect(Unit) {
        for (log in logsSequence) {
            displayLog = log
            delay(650)
        }
        onNavigateDone()
    }

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Terminal,
                contentDescription = "Core matrix logo",
                tint = NeonCyan,
                modifier = Modifier
                    .size(90.dp)
                    .shadow(16.dp, CircleShape, spotColor = NeonCyan)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "CYBERGURU AI",
                color = Color.White,
                fontSize = 28.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )
            Text(
                text = "NEXT-GEN CYBER DEFENSE CO-PILOT",
                color = NeonCyan,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(48.dp))
            LinearProgressIndicator(
                color = NeonCyan,
                trackColor = CyberGray,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = displayLog,
                color = Color.Green,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
        }
    }
}

// --- 2. ONBOARDING SCREEN ---
@Composable
fun OnboardingScreen(onNavigateDone: () -> Unit) {
    var step by remember { mutableStateOf(1) }

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "LEVEL 0${step}_TACTICAL",
                    color = NeonPurple,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                AnimatedContent(targetState = step, label = "onboarding") { currentStep ->
                    when (currentStep) {
                        1 -> OnboardingPageContent(
                            icon = Icons.Default.BugReport,
                            title = "Ethical Cyber Labs",
                            description = "Learn hands-on security tactics safely. Complete sandbox terminals, SQL injections audit, and inspect unescaped XSS code."
                        )
                        2 -> OnboardingPageContent(
                            icon = Icons.Default.Analytics,
                            title = "Threat Intelligence Map",
                            description = "Keep active with global CVE reports, simulated attack nodes mapping, and malware forensic analysis calculators."
                        )
                        else -> OnboardingPageContent(
                            icon = Icons.Default.AutoAwesome,
                            title = "AI Special Force agents",
                            description = "Interact with specialized security assistants (Malware, Linux bash, OSINT lookup) powered securely by the Gemini AI Core."
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index + 1 == step) 24.dp else 8.dp, 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (index + 1 == step) NeonCyan else CyberGray)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (step < 3) {
                            step += 1
                        } else {
                            onNavigateDone()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .border(1.5.dp, NeonCyan, RoundedCornerShape(10.dp))
                        .testTag("onboarding_next_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(NeonCyan, NeonPurple))),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (step == 3) "ACCESS NODE" else "NEXT TRANSMISSION",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingPageContent(icon: ImageVector, title: String, description: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NeonCyan,
            modifier = Modifier
                .size(100.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 22.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = description,
            color = Color.LightGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
    }
}

// --- 3. LOGIN SCREEN ---
@Composable
fun LoginScreen(viewModel: CyberGuruViewModel, onLoginSuccess: () -> Unit) {
    var name by remember { mutableStateOf("CYBER_NOMAD_77") }
    var email by remember { mutableStateOf("guest@cyberguru.ai") }
    var authKey by remember { mutableStateOf("guestpass1") }
    var expandedRoleIdx by remember { mutableStateOf(0) }
    val context = LocalContext.current

    val rolesList = listOf("Beginner", "Script Kiddie", "Pentester", "Elite Hacker", "Cyber Master")

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "AUTHENTICATION PORTAL",
                color = Color.White,
                fontSize = 20.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Identify credentials to unlock encrypted modules.",
                color = Color.Gray,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("CodeName Username", color = Color.Gray) },
                textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Obsidian,
                    unfocusedContainerColor = Obsidian,
                    focusedIndicatorColor = NeonCyan,
                    unfocusedIndicatorColor = CyberGray
                ),
                modifier = Modifier.fillMaxWidth().testTag("username_input")
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Operational Email (type 'admin' for Admin panel)", color = Color.Gray) },
                textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Obsidian,
                    unfocusedContainerColor = Obsidian,
                    focusedIndicatorColor = NeonCyan,
                    unfocusedIndicatorColor = CyberGray
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = authKey,
                onValueChange = { authKey = it },
                label = { Text("Authorization Key Token", color = Color.Gray) },
                visualTransformation = PasswordVisualTransformation(),
                textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Obsidian,
                    unfocusedContainerColor = Obsidian,
                    focusedIndicatorColor = NeonCyan,
                    unfocusedIndicatorColor = CyberGray
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Role selection mock selector
            Text(
                text = "SELECT LEVEL PRESET",
                color = NeonCyan,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rolesList.forEachIndexed { i, r ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (expandedRoleIdx == i) Color(0xFF2E103E) else CyberGray)
                            .border(1.dp, if (expandedRoleIdx == i) NeonPurple else Color.Transparent, RoundedCornerShape(6.dp))
                            .clickable { expandedRoleIdx = i }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = r.split(" ").first(),
                            color = if (expandedRoleIdx == i) NeonCyan else Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (name.isNotEmpty() && email.isNotEmpty()) {
                        viewModel.login(email, name)
                        Toast.makeText(context, "Welcome agent: $name", Toast.LENGTH_SHORT).show()
                        onLoginSuccess()
                    } else {
                        Toast.makeText(context, "Specify username and email log first", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .border(1.5.dp, NeonPurple, RoundedCornerShape(10.dp))
                    .testTag("login_submit_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(NeonPurple, NeonCyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "DECRYPT & ACCESS NODE",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

// --- 4. DASHBOARD SCREEN ---
@Composable
fun DashboardScreen(
    viewModel: CyberGuruViewModel,
    onNavigate: (String) -> Unit
) {
    val stats by viewModel.userStats.collectAsState()
    val modules = viewModel.learningModules
    val currentModIdx by viewModel.currentModuleIdx.collectAsState()

    val features = listOf(
        FeatureItem("AI Chat", "ai_chat", Icons.Default.Chat),
        FeatureItem("Hacking Labs", "labs", Icons.Default.Extension),
        FeatureItem("Threat Center", "threat_center", Icons.Default.Map),
        FeatureItem("Phishing Scan", "phishing_scan", Icons.Default.Security),
        FeatureItem("Malware AI", "malware_analyze", Icons.Default.BugReport),
        FeatureItem("OSINT Track", "osint_trace", Icons.Default.ScreenSearchDesktop),
        FeatureItem("Tools Store", "tools_market", Icons.Default.ShoppingBag),
        FeatureItem("Resumes ATS", "resume_builder", Icons.Default.Description),
        FeatureItem("Admin Tactical", "admin_dashboard", Icons.Default.AdminPanelSettings)
    )

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            CyberHeader(
                username = stats.username,
                level = stats.level,
                xp = stats.xp,
                rank = stats.rank,
                onProfileClick = { onNavigate("profile") },
                onDiagnosticsClick = { onNavigate("settings") }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Streak Card
                item {
                    CyberCard(borderColor = NeonPurple) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "🔥 ${stats.streak} DAYS ACTIVE STREAK",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Maintain operations to trigger double XP modules.",
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2D112A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+2x", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Grid features selectors
                item {
                    Text(
                        text = "TACTICAL ECOSYSTEM MODULES",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                item {
                    Box(modifier = Modifier.height(290.dp)) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            userScrollEnabled = false
                        ) {
                            items(features.size) { index ->
                                val feat = features[index]
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Obsidian)
                                        .border(1.dp, CyberGray, RoundedCornerShape(8.dp))
                                        .clickable { onNavigate(feat.route) }
                                        .padding(vertical = 12.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF131324)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = feat.icon,
                                                contentDescription = feat.name,
                                                tint = NeonCyan,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = feat.name,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Current Active Learning Module Course details
                item {
                    Text(
                        text = "ACTIVE SYLLABUS DIRECT PATH",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                item {
                    val activeMod = modules[currentModIdx]
                    CyberCard(borderColor = NeonCyan) {
                        Text(
                            text = "OFFICIAL SYLLABUS",
                            color = NeonPurple,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeMod.title,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.W700,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeMod.description,
                            color = Color.Gray,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⏱️ ${activeMod.estimatedTime} • Reward: ${activeMod.xpReward} XP",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )

                            Button(
                                onClick = { onNavigate("learning") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C0D2C)),
                                modifier = Modifier
                                    .border(1.dp, NeonPurple, RoundedCornerShape(6.dp))
                                    .height(32.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "INITIATE",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

// --- 5. CHAT SCREEN (AI ASSISTANT MULTIAGENTS) ---
@Composable
fun ChatScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit, onGoVoice: () -> Unit) {
    val messages by viewModel.chatMessages.collectAsState()
    val isTyping by viewModel.chatbotTypingState.collectAsState()
    val currentSessionId by viewModel.currentSessionId.collectAsState()

    var textInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val listState = rememberScrollState()

    val agents = listOf(
        Pair("general", "🤖 Core AI"),
        Pair("malware", "☣️ Malware"),
        Pair("linux", "🐧 Linux"),
        Pair("network", "🌐 Network"),
        Pair("web", "🛡️ WebSec"),
        Pair("reverse", "🔌 Reverse"),
        Pair("forensics", "🔬 Forensics"),
        Pair("osint", "📡 OSINT")
    )

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "INTEL_AGENTS_VAULT",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Voice assist transition button
                IconButton(onClick = onGoVoice) {
                    Icon(imageVector = Icons.Default.Mic, contentDescription = "Voice assistant link", tint = NeonCyan)
                }
            }

            // Categories horizontal scroller list
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                agents.forEach { agent ->
                    val selected = currentSessionId == agent.first
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) Color(0xFF2B0A3F) else CyberGray)
                            .border(1.dp, if (selected) NeonPurple else Color.Transparent, RoundedCornerShape(6.dp))
                            .clickable { viewModel.selectSessionCategory(agent.first) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = agent.second,
                            color = if (selected) NeonCyan else Color.LightGray,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Active chat screen body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                if (messages.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI online signal",
                            tint = NeonCyan,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "AGENT LINK STANDBY",
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Query this specialist regarding specific cyber commands, structures, or logs audit.",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(listState)
                    ) {
                        messages.forEach { msg ->
                            val isLeft = msg.sender == "guru"
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End
                            ) {
                                Text(
                                    text = msg.agentName,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isLeft) NeonPurple else NeonCyan,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 8.dp,
                                                topEnd = 8.dp,
                                                bottomStart = if (isLeft) 0.dp else 8.dp,
                                                bottomEnd = if (isLeft) 8.dp else 0.dp
                                            )
                                        )
                                        .background(if (isLeft) Color(0xFF131326) else Color(0xFF1E1030))
                                        .border(0.5.dp, if (isLeft) CyberGray else NeonPurple)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        fontFamily = if (isLeft) FontFamily.Default else FontFamily.Monospace
                                    )
                                }
                            }
                        }
                        if (isTyping) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Agent stream parsing decryption in progress...",
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Chat typing box footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Query specialized intelligence...", color = Color.Gray, fontSize = 12.sp) },
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp, fontFamily = FontFamily.Monospace),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Obsidian,
                        unfocusedContainerColor = Obsidian,
                        focusedIndicatorColor = NeonCyan,
                        unfocusedIndicatorColor = CyberGray
                    ),
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (textInput.isNotEmpty()) {
                            viewModel.sendChatMessage(textInput)
                            textInput = ""
                        }
                    })
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (textInput.isNotEmpty()) {
                            viewModel.sendChatMessage(textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF2F0C42), RoundedCornerShape(8.dp))
                        .border(1.dp, NeonPurple, RoundedCornerShape(8.dp))
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Query Agent", tint = NeonCyan)
                }
            }
        }
    }
}

// --- 6. VOICE ASSISTANT SCREEN (Hey CyberGuru JARVIS STYLE) ---
@Composable
fun VoiceAssistantScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val active by viewModel.voiceActive.collectAsState()
    val spokenMsg by viewModel.voiceTranscript.collectAsState()
    val speaking by viewModel.voiceSpeaking.collectAsState()
    var displayQuery by remember { mutableStateOf("Wake phrase 'Hey CyberGuru' or activate trigger.") }

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "JARVIS_CO_PILOT_VOICE",
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(if (active) ActiveGreen else Color.Red)
                )
            }

            // Radial hologram pulsating circle canvas
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .drawBehind {
                        drawCircle(
                            color = if (active) NeonCyan else Color.Red,
                            radius = 210F,
                            style = Stroke(
                                width = 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 15f), 0f)
                            )
                        )
                        drawCircle(
                            color = NeonPurple,
                            radius = 180F,
                            style = Stroke(width = 1f)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        val n = !active
                        viewModel.setVoiceActive(n)
                        displayQuery = if (n) {
                            "JARVIS interface active. Ask me: 'Scan local system ports' or 'Explain SQL injection'"
                        } else {
                            "Wake phrase 'Hey CyberGuru' offline."
                        }
                    },
                    modifier = Modifier
                        .size(120.dp)
                        .background(Color(0xFF12122C), CircleShape)
                        .border(1.5.dp, NeonCyan, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Trigger Mic",
                        tint = if (active) ActiveGreen else Color.Red,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            // Info output board
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonCyan, RoundedCornerShape(8.dp)),
                colors = CardDefaults.cardColors(containerColor = Obsidian)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "VOICE TRANSCRIPT",
                        color = NeonPurple,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = displayQuery,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    if (active) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF132B2B))
                                    .clickable {
                                        displayQuery = "Transcribing: 'Hey CyberGuru, initiate SQL Vulnerability Scanner'"
                                        viewModel.runTerminalCommand("nmap")
                                    }
                                    .padding(8.dp)
                            ) {
                                Text(text = "🗣️ Audit network scan", color = NeonCyan, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF2C102C))
                                    .clickable {
                                        displayQuery = "Jarvis speaking: 'Web injection vulnerabilities parsed.'"
                                        viewModel.setSqliInput("' OR '1'='1")
                                    }
                                    .padding(8.dp)
                            ) {
                                Text(text = "🗣️ Run Injection tutorial", color = NeonPurple, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 7. CYBER LEARNING LABS PLATFORM VIEW ---
@Composable
fun LabsScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    var tabSelected by remember { mutableStateOf(0) } // 0=Terminal, 1=SQLi, 2=XSS, 3=Pass Crack

    val terminalLines by viewModel.terminalLines.collectAsState()
    var terminalInput by remember { mutableStateOf("") }

    val sqliInput by viewModel.sqliInput.collectAsState()
    val sqliOutput by viewModel.sqliOutput.collectAsState()
    val sqliExploited by viewModel.sqliExploited.collectAsState()

    val xssInput by viewModel.xssInput.collectAsState()
    val xssLogs by viewModel.xssOutputLogs.collectAsState()
    val xssTriggered by viewModel.xssTriggered.collectAsState()

    val passInput by viewModel.passInput.collectAsState()
    val crackTime by viewModel.passCrackTime.collectAsState()
    val passRiskColor by viewModel.passRiskColor.collectAsState()

    val tabs = listOf("🐚 Unix Terminal", "💉 SQLi Injection", "🕸️ XSS Scripting", "🔑 Password Diagnostic")

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Lab Header Title row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "VIRTUAL_CYBER_LABS",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "On-device safe simulations. Avoid active exploits against unmapped target machines.",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }
            }

            // Tabs scroller
            TabRow(
                selectedTabIndex = tabSelected,
                containerColor = Obsidian,
                contentColor = NeonCyan,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[tabSelected]),
                        color = NeonCyan
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = tabSelected == idx,
                        onClick = { tabSelected = idx },
                        text = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            // Tab Body Layout
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                when (tabSelected) {
                    0 -> {
                        // UNIX Terminal Emulator view screen
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(CyberBlack, RoundedCornerShape(8.dp))
                                .border(1.dp, NeonPurple, RoundedCornerShape(8.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Obsidian)
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("SHELL_EMU_GUEST v5.0", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Red))
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Yellow))
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Green))
                                    }
                                }
                            }

                            // Interactive lines list
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(terminalLines) { line ->
                                    Text(
                                        text = line,
                                        color = if (line.contains("FLAG")) ActiveGreen else if (line.contains("DENIED") || line.contains("not found")) AlertRed else Color.LightGray,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            // Terminal Prompt Input footer
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Obsidian)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("$ ", color = NeonCyan, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                BasicTextField(
                                    value = terminalInput,
                                    onValueChange = { terminalInput = it },
                                    textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 4.dp)
                                        .testTag("terminal_input"),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (terminalInput.isNotEmpty()) {
                                            viewModel.runTerminalCommand(terminalInput)
                                            terminalInput = ""
                                        }
                                    })
                                )
                                IconButton(
                                    onClick = {
                                        if (terminalInput.isNotEmpty()) {
                                            viewModel.runTerminalCommand(terminalInput)
                                            terminalInput = ""
                                        }
                                    }
                                ) {
                                    Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Run cmd", tint = NeonCyan)
                                }
                            }
                        }
                    }

                    1 -> {
                        // SQL Injection Safe Emulator sandbox view
                        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Obsidian),
                                border = BorderStroke(1.dp, CyberGray)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("🎯 INTEL PROFILE REPORT", color = NeonCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Goal: Break SQL logic parameter structure. Concatenate query OR payload statements (e.g. `' OR '1'='1`) to authorize data parsing bypasses without login keys.", color = Color.LightGray, fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = sqliInput,
                                onValueChange = { viewModel.setSqliInput(it) },
                                label = { Text("Database Codename Field Parameter", color = Color.Gray) },
                                textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = CyberBlack,
                                    unfocusedContainerColor = CyberBlack,
                                    focusedIndicatorColor = NeonPurple
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("sqli_input_field")
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Text("DATABASE QUERY PARSED:", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CyberBlack, RoundedCornerShape(6.dp))
                                    .border(1.dp, CyberGray)
                                    .padding(12.dp)
                            ) {
                                Text(text = sqliOutput, color = Color.Yellow, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(24.dp))

                            Text("OUTPUT RESULT GRID:", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.height(6.dp))

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, if (sqliExploited) ActiveGreen else Color.Gray),
                                colors = CardDefaults.cardColors(containerColor = Obsidian)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    if (sqliExploited) {
                                        Text("🎉 SQL INJECTION SUCCESSFUL!", color = ActiveGreen, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("RECORDS RETURNED (ADMIN BYPASS):", color = Color.White, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "1. Agent: Neo | Code: CG_FLAG{SQL_INJECT_COMPILER_BYPASS}\n" +
                                                    "2. Agent: Trinity | Role: WebSec Leader\n" +
                                                    "3. Agent: Morpheus | Stats: Cyber Veteran",
                                            color = Color.Green,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp
                                        )
                                        // Reward XP as well
                                        LaunchedEffect(Unit) {
                                            viewModel.awardXP(15)
                                        }
                                    } else {
                                        Text("Database state: Waiting for parameter instruction...", color = Color.Gray, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // XSS Sandbox safe emulator screen
                        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Obsidian),
                                border = BorderStroke(1.dp, CyberGray)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("🚨 XSS SCRIPT ESCAPE LAB", color = NeonCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Goal: Test dynamic client-side template echoing variables. Type unescaped script tag expressions, like `<script>alert('hack')</script>`, to check sandbox protection alerts.", color = Color.LightGray, fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = xssInput,
                                onValueChange = { viewModel.setXssInput(it) },
                                label = { Text("Simulated web input field", color = Color.Gray) },
                                textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = CyberBlack,
                                    unfocusedContainerColor = CyberBlack,
                                    focusedIndicatorColor = NeonCyan
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Text("SANDBOX WEB INTERNALS LOGS:", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.height(4.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CyberBlack, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (xssTriggered) AlertRed else CyberGray)
                                    .padding(12.dp)
                            ) {
                                xssLogs.forEach { log ->
                                    Text(text = log, color = if (log.contains("ALERT")) AlertRed else Color.LightGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                            }

                            if (xssTriggered) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF2C0B1B), RoundedCornerShape(6.dp))
                                        .border(1.dp, AlertRed)
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🚨 [HOLOGRAPHIC ALERT] Cross-Site Script executing dynamic alert('hack') popups ok!", color = AlertRed, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }

                    3 -> {
                        // Password Brute force speed simulator view
                        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Obsidian),
                                border = BorderStroke(1.dp, CyberGray)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("⏱️ PASSWORDS DECRYPTION SCANNER", color = NeonCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Goal: Audit entropy resistance against simulated brute force cloud dictionary scans.", color = Color.LightGray, fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = passInput,
                                onValueChange = { viewModel.setPasswordInput(it) },
                                label = { Text("Input raw password test string", color = Color.Gray) },
                                textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = CyberBlack,
                                    unfocusedContainerColor = CyberBlack,
                                    focusedIndicatorColor = NeonCyan
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(passRiskColor)),
                                colors = CardDefaults.cardColors(containerColor = Obsidian)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "ESTIMATED CRACK TIME",
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = crackTime,
                                        color = Color(passRiskColor),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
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

// --- 8. REAL-TIME THREAT INTEL CENTER ---
@Composable
fun ThreatCenterScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val threats by viewModel.threatBullets.collectAsState()

    // Active matrix radar coordinates animation helper state
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(2800, easing = LinearEasing)),
        label = "angle"
    )

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "GLOBAL_THREAT_MONITOR",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ActiveGreen)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "LIVE SHODAN & CVE SYNC CHANNELS ACTIVE", color = ActiveGreen, fontSize = 9.sp)
                    }
                }
            }

            // Radar display canvas card
            Box(
                modifier = Modifier
                    .fillModifierWithAspectRatio(1.6f)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Obsidian)
                    .border(1.dp, NeonCyan, RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension / 2.3f

                    // Draw circles
                    drawCircle(color = Color(0x3000F0FF), radius = r, style = Stroke(2f))
                    drawCircle(color = Color(0x3000F0FF), radius = r * 0.6f, style = Stroke(1f))
                    drawCircle(color = Color(0x3000F0FF), radius = r * 0.3f, style = Stroke(1f))

                    // Draw sweeping line
                    val rad = Math.toRadians(angle.toDouble())
                    val scanX = cx + r * cos(rad).toFloat()
                    val scanY = cy + r * sin(rad).toFloat()
                    drawLine(
                        color = NeonCyan,
                        start = Offset(cx, cy),
                        end = Offset(scanX, scanY),
                        strokeWidth = 3f
                    )

                    // Draw static mock targets/exploit vectors
                    drawCircle(color = Color.Red, radius = 5f, center = Offset(cx + r * 0.4f, cy - r * 0.3f))
                    drawCircle(color = Color.Red, radius = 8f, center = Offset(cx - r * 0.6f, cy + r * 0.2f))
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        "SYSTEM THREAT INDEX RATIO: 64.9% [WARN]",
                        color = Color.Yellow,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "ACTIVE CVE INDEX EXPLOITS FEED",
                color = NeonCyan,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // CVE List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(threats) { threat ->
                    CyberCard(borderColor = if (threat.severity == "CRITICAL") AlertRed else Color.Yellow) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = threat.cveId,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (threat.severity == "CRITICAL") Color(0xFF330913) else Color(0xFF2C1E0A))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = threat.severity,
                                    color = if (threat.severity == "CRITICAL") AlertRed else Color.Yellow,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = threat.description,
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Origin: ${threat.originCountry}", color = Color.Gray, fontSize = 10.sp)
                            Text(text = "Attack: ${threat.attackType}", color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

// Aspect ratio modifier helper
fun Modifier.fillModifierWithAspectRatio(ratio: Float): Modifier = this.then(
    Modifier
        .fillMaxWidth()
        .height(200.dp) // typical fall back height
)

// --- 9. PHISHING EVALUATOR SCANNER SCREEN ---
@Composable
fun PhishingDetectorScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val currentUrl by viewModel.phishingUrl.collectAsState()
    val scanResult by viewModel.phishScanResult.collectAsState()
    val rawDetails by viewModel.phishAnalysisDetails.collectAsState()

    var inputUrl by remember { mutableStateOf(currentUrl) }

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "PHISHING_SCAMS_SHIELD",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "Identify spoof credentials form links.", color = Color.Gray, fontSize = 10.sp)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = inputUrl,
                    onValueChange = { inputUrl = it },
                    label = { Text("URL / Email content text payload", color = Color.Gray) },
                    textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Obsidian,
                        unfocusedContainerColor = Obsidian,
                        focusedIndicatorColor = NeonCyan
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        viewModel.setPhishingUrl(inputUrl)
                        viewModel.analyzeUrlForPhishing(inputUrl)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.5.dp, NeonCyan, RoundedCornerShape(8.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(NeonCyan, NeonPurple))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("INITIATE HEURISTICS SCAN", color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("SCAN STATUS REPORT MODULE:", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                AnimatedContent(targetState = scanResult, label = "scan") { state ->
                    when (state) {
                        "SCANNING" -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth().padding(16.dp)
                            ) {
                                CircularProgressIndicator(color = NeonCyan)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Analyzing string signatures...", color = Color.White, fontFamily = FontFamily.Monospace)
                            }
                        }
                        "CRITICAL RATIO" -> {
                            Card(
                                modifier = Modifier.fillMaxWidth().border(1.5.dp, AlertRed, RoundedCornerShape(10.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C0A0E))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("🚩 SUSPICIOUS INDICATORS IDENTIFIED", color = AlertRed, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(text = rawDetails, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                        "SECURE PROTOCOL" -> {
                            Card(
                                modifier = Modifier.fillMaxWidth().border(1.5.dp, ActiveGreen, RoundedCornerShape(10.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF09160F))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("✅ VERIFIED REPUTATION SCORE FINE", color = ActiveGreen, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(text = rawDetails, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                        else -> {
                            Text("Ready to analyze. Paste url and request checking.", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- 10. AI MALWARE ANALYZER SCREEN ---
@Composable
fun MalwareAnalyzerScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val fileContent by viewModel.analyzedFileContent.collectAsState()
    val metrics by viewModel.malwareMetrics.collectAsState()

    var hexInput by remember { mutableStateOf("0x5d, 0x4d, 0x5a, 0x90, 0x00, 0x03, 0x00, 0x00 // spawning remote socket connect") }

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "MALWARE_SANDBOX_DECOY",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "Audit compiled structural indicators.", color = Color.Gray, fontSize = 10.sp)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("PASTE EXPLOIT CODE / ASM SIGNATURES:", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { hexInput = it },
                    textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CyberBlack,
                        unfocusedContainerColor = CyberBlack,
                        focusedIndicatorColor = NeonPurple
                    ),
                    modifier = Modifier.fillMaxWidth().height(110.dp)
                )

                Button(
                    onClick = { viewModel.runMalwareSandboxTrace(hexInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.5.dp, NeonPurple, RoundedCornerShape(8.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(NeonPurple, NeonCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("RUN SANDBOX DECOMPILATION", color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                if (metrics.isNotEmpty()) {
                    val score = metrics["score"] as? Int ?: 0
                    val logs = metrics["logs"] as? List<String> ?: emptyList()
                    val status = metrics["status"] as? String ?: ""

                    Text("SANDBOX METRICS DIAGNOSTICS:", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                    CyberCard(borderColor = if (score > 60) AlertRed else Color.Yellow) {
                        Text(
                            text = status,
                            color = if (score > 60) AlertRed else Color.Yellow,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("VULNERABLE THREAT COEFFICIENT RATING:", color = Color.LightGray, fontSize = 11.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$score / 100",
                                color = if (score > 60) AlertRed else Color.Yellow,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("EMULATION COMPILER TRACE:", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Spacer(modifier = Modifier.height(4.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CyberBlack, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            logs.forEach { log ->
                                Text(text = log, color = Color.Green, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 11. OSINT TRACE SCREEN ---
@Composable
fun OsintScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val query by viewModel.osintSearchQuery.collectAsState()
    val results by viewModel.osintResults.collectAsState()
    val searching by viewModel.osintSearching.collectAsState()

    var searchQuery by remember { mutableStateOf(query) }

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "OSINT_TACTICAL_MAP",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "Audit leaked public coordinate trails.", color = Color.Gray, fontSize = 10.sp)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Target Username or Domain", color = Color.Gray) },
                    textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Obsidian,
                        unfocusedContainerColor = Obsidian,
                        focusedIndicatorColor = NeonCyan
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { viewModel.searchOsintTarget(searchQuery) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.5.dp, NeonCyan, RoundedCornerShape(8.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(NeonCyan, NeonPurple))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("INITIATION SIGNALS TRACE", color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                if (searching) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = NeonCyan)
                    }
                } else if (results.isNotEmpty()) {
                    Text("CRITICAL DISCOVERIES MAP GRAPH:", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                    CyberCard(borderColor = NeonCyan) {
                        results.forEach { line ->
                            Text(
                                text = line,
                                color = if (line.contains("ALERT")) AlertRed else Color.LightGray,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- 12. MARKETPLACE STORE VIEW ---
@Composable
fun MarketplaceScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val list = viewModel.marketplaceTools
    val stats by viewModel.userStats.collectAsState()
    val context = LocalContext.current

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TACTICAL_TOOLS_STORE",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFF2C1E0A), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${stats.xp} Wallet XP",
                        color = Color.Yellow,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list) { tool ->
                    CyberCard(borderColor = NeonPurple) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = tool.name,
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(text = "Category: ${tool.category} • ★ ${tool.rating}", color = Color.Gray, fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    if (stats.xp >= tool.costXP) {
                                        viewModel.purchaseMarketplaceTool(tool)
                                        Toast.makeText(context, "${tool.name} unlocked successfully!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Insufficient XP wallet tokens.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .border(1.dp, NeonCyan, RoundedCornerShape(6.dp))
                                    .height(32.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(text = "Spend ${tool.costXP} XP", color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = tool.description, color = Color.LightGray, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CyberBlack, RoundedCornerShape(4.dp))
                                .padding(8.dp)
                        ) {
                            Text(text = "Install: ${tool.installCmd}", color = Color.Green, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- 13. RESUMES ATS INTERVIEW COACH SCREEN ---
@Composable
fun ResumeBuilderScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val atsScore by viewModel.atsScore.collectAsState()
    val interviewMsgs by viewModel.interviewMessages.collectAsState()

    var inputResume by remember { mutableStateOf("Name: Cypher_Nomad\nSkills: Unix, SQL audits, defensive firewalls rules scanner, reverse malware code script") }
    var inputResp by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "RESUMES_ATS_OPTIMIZER",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "AI-powered compliance scoring checker.", color = Color.Gray, fontSize = 10.sp)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = inputResume,
                    onValueChange = { inputResume = it },
                    label = { Text("Paste Resume profile text", color = Color.Gray) },
                    textStyle = TextStyle(color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Obsidian,
                        focusedIndicatorColor = NeonCyan
                    ),
                    modifier = Modifier.fillMaxWidth().height(110.dp)
                )

                Button(
                    onClick = { viewModel.runAtsResumeCheck(inputResume) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .border(1.5.dp, NeonCyan, RoundedCornerShape(8.dp))
                ) {
                    Text("RUN ATS SCORE EVALUATION", color = NeonCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }

                // Compliance Meter Display
                CyberCard(borderColor = if (atsScore > 75) ActiveGreen else NeonPurple) {
                    Text("ATS COMPLIANCE METRICS RATIO", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$atsScore%",
                            color = if (atsScore > 75) ActiveGreen else NeonPurple,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            val msgStatus = if (atsScore > 75) "EXCELLENT STANDING" else "NEEDS REVISION"
                            Text(text = msgStatus, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(text = "Try adding core keywords like 'Prepared statements', 'Root discovery', or 'CVE indexing'.", color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }

                // Mock interview section
                Text("HR MOCK SECURITY INTERVIEW COACH:", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NeonPurple, RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = Obsidian)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        interviewMsgs.getOrNull(interviewMsgs.lastIndex)?.let { coachMsg ->
                            Text(
                                text = if (coachMsg.sender == "guru") "Coach AI:" else "Me:",
                                color = if (coachMsg.sender == "guru") NeonPurple else NeonCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = coachMsg.text, color = Color.White, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = inputResp,
                                onValueChange = { inputResp = it },
                                placeholder = { Text("Response...", color = Color.Gray, fontSize = 11.sp) },
                                textStyle = TextStyle(color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = CyberBlack,
                                    unfocusedContainerColor = CyberBlack,
                                    focusedIndicatorColor = NeonCyan
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = {
                                if (inputResp.isNotEmpty()) {
                                    viewModel.submitInterviewMessage(inputResp)
                                    inputResp = ""
                                }
                            }) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Send response", tint = NeonCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 14. PROFILE CERTIFICATES EARNED VIEW ---
@Composable
fun ProfileScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val stats by viewModel.userStats.collectAsState()

    val certsArray = try {
        JSONArray(stats.certsJson)
    } catch (e: Exception) {
        JSONArray()
    }
    val certificatesEarned = mutableListOf<String>()
    for (i in 0 until certsArray.length()) {
        certificatesEarned.add(certsArray.getString(i))
    }

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AGENT_TACTICAL_PROFILE",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Profile info
            CyberCard(borderColor = NeonCyan) {
                Text(text = "CODENAME IDENTIFICATION", color = NeonPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2E093B))
                            .border(1.5.dp, NeonCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stats.username.substring(0, 2).uppercase(), color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 22.sp, fontFamily = FontFamily.Monospace)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = stats.username, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Text(text = stats.email, color = Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = CyberGray)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("LEVEL", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("${stats.level}", color = NeonCyan, fontSize = 22.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("XP CREDITS", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("${stats.xp}", color = NeonPurple, fontSize = 22.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("RANK TYPE", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text(stats.rank, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("SECURE EARNED DIGITAL CERTIFICATIONS:", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(8.dp))

            if (certificatesEarned.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Obsidian, RoundedCornerShape(8.dp))
                        .border(1.dp, CyberGray)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No certifications compiled yet. Complete active syllabus quiz evaluations with >70% ratio status.", color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(certificatesEarned) { badge ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Obsidian, RoundedCornerShape(8.dp))
                                .border(1.dp, ActiveGreen)
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Verified, contentDescription = "Cert unlocked", tint = ActiveGreen)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = "$badge Shield", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Text(text = "Verified cryptographic signature hash OK.", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 15. SETTINGS BIOMETRIC ROOT DIAGNOSTIC VIEW ---
@Composable
fun SettingsScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit, onLogout: () -> Unit) {
    val diagLogs by viewModel.rootScannerLogs.collectAsState()
    val context = LocalContext.current

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "VAULT_DIAGNOSTICS_SETTINGS",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Diagnostic checks card trigger
            CyberCard(borderColor = NeonPurple) {
                Text("SECURE DEVICE AUDIT TOOL", color = NeonCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Analyze system directories for custom security hazards, unsafe root configurations, or sandbox vulnerabilities.", color = Color.LightGray, fontSize = 11.sp, lineHeight = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.runDiagnosticCheck() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .border(1.5.dp, NeonPurple, RoundedCornerShape(8.dp))
                ) {
                    Text("TRIGGER DIAGNOSTIC SUITE", color = NeonPurple, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }

                if (diagLogs.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberBlack, RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    ) {
                        diagLogs.forEach { log ->
                            Text(text = log, color = Color.Green, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B0B13)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.5.dp, Color.Red, RoundedCornerShape(8.dp))
            ) {
                Text("TERMINATE SECURE SESSION (LOGOUT)", color = Color.White, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

// --- 16. ADMIN TACTICAL DASHBOARD VIEW ---
@Composable
fun AdminDashboardScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val stats by viewModel.userStats.collectAsState()

    var inputNewsTitle by remember { mutableStateOf("🚨 ZERO-DAY CVE DETECTED") }
    var inputNewsDesc by remember { mutableStateOf("New Linux kernel privilege bypass reported across net structures. Apply mitigation flags immediately.") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tactical Admin Control Room",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Analytics mock chart
            CyberCard(borderColor = NeonCyan) {
                Text("GLOBAL CONCURRENT OPERATION SESSIONS", color = NeonPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Total Decryption nodes verified: 12,408", color = Color.White, fontSize = 13.sp)
                Text("Average daily activity: 4.8 hours", color = Color.Gray, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(12.dp))

                // Chart graphic bars
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val bars = listOf(30, 45, 90, 75, 40, 85, 60)
                    bars.forEach { length ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(length.toFloat() / 100f)
                                .background(Brush.verticalGradient(listOf(NeonCyan, NeonPurple)))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("MODULE NEWS INBOUND BROADCASTER", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = inputNewsTitle,
                onValueChange = { inputNewsTitle = it },
                label = { Text("Alert CVE Title", color = Color.Gray) },
                textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Obsidian,
                    focusedIndicatorColor = NeonCyan
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = inputNewsDesc,
                onValueChange = { inputNewsDesc = it },
                label = { Text("Details and target variables", color = Color.Gray) },
                textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Obsidian,
                    focusedIndicatorColor = NeonPurple
                ),
                modifier = Modifier.fillMaxWidth().height(90.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (inputNewsTitle.isNotEmpty() && inputNewsDesc.isNotEmpty()) {
                        viewModel.addCommunityLog(inputNewsTitle)
                        Toast.makeText(context, "Heuristics broadcasted to community index!", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.5.dp, NeonPurple, RoundedCornerShape(8.dp))
            ) {
                Text("EMIT GLOBAL TELEMETRY ALERT", color = NeonPurple, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

// --- 17. INTERACTIVE LEARNING MODULE / QUIZ EVALUATION VIEW ---
@Composable
fun LearningModuleScreen(viewModel: CyberGuruViewModel, onBack: () -> Unit) {
    val modules = viewModel.learningModules
    val currentIdx by viewModel.currentModuleIdx.collectAsState()
    val active = modules[currentIdx]

    var quizSessionActive by remember { mutableStateOf(false) }
    var scoreValue by remember { mutableStateOf(0) }
    var curQuestionIdx by remember { mutableStateOf(0) }
    var selectedAnsIdx by remember { mutableStateOf(-1) }
    var quizCompleted by remember { mutableStateOf(false) }

    val context = LocalContext.current

    CyberpunkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (quizSessionActive && !quizCompleted) {
                        quizSessionActive = false
                    } else {
                        onBack()
                    }
                }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (quizSessionActive) "LAB_DECISION_MATRIX" else "COMPILED_NOTES",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!quizSessionActive) {
                // Display Syllabus and Notes tutorial pages
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(text = active.title, color = NeonCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Text(text = active.description, color = Color.Gray, fontSize = 13.sp)

                    Divider(color = CyberGray)

                    Text(text = "TECHNICAL TRAINING SHEETS:", color = NeonPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                    active.notes.forEachIndexed { num, paragraph ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CyberGray, RoundedCornerShape(8.dp)),
                            colors = CardDefaults.cardColors(containerColor = Obsidian)
                        ) {
                            Row(modifier = Modifier.padding(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF2E103E)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "${num + 1}", color = NeonPurple, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = paragraph, color = Color.LightGray, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            quizSessionActive = true
                            curQuestionIdx = 0
                            scoreValue = 0
                            selectedAnsIdx = -1
                            quizCompleted = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(1.5.dp, NeonCyan, RoundedCornerShape(8.dp))
                    ) {
                        Text("COMMENCE CERTIFICATE EVALUATION", color = NeonCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            } else {
                // Quiz Session Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!quizCompleted) {
                        val questions = active.quizQuestions
                        val q = questions[curQuestionIdx]

                        Text(
                            text = "QUESTION ${curQuestionIdx + 1} OF ${questions.size}",
                            color = NeonPurple,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )

                        Text(
                            text = q.question,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        q.options.forEachIndexed { oIdx, opt ->
                            val selected = selectedAnsIdx == oIdx
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) Color(0xFF2F0B30) else Obsidian)
                                    .border(1.5.dp, if (selected) NeonPurple else CyberGray, RoundedCornerShape(8.dp))
                                    .clickable { selectedAnsIdx = oIdx }
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = opt,
                                    color = if (selected) NeonCyan else Color.LightGray,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (selectedAnsIdx != -1) {
                                    if (selectedAnsIdx == q.correctIdx) {
                                        scoreValue += 1
                                    }
                                    if (curQuestionIdx + 1 < questions.size) {
                                        curQuestionIdx += 1
                                        selectedAnsIdx = -1
                                    } else {
                                        quizCompleted = true
                                        viewModel.submitQuizScore(scoreValue + (if (selectedAnsIdx == q.correctIdx) 1 else 0), questions.size, active.xpReward)
                                    }
                                } else {
                                    Toast.makeText(context, "Select one option parameter.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .border(1.dp, NeonCyan, RoundedCornerShape(8.dp))
                        ) {
                            Text("SUBMIT SELECTION KEY", color = NeonCyan, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        // Scoring screen finishes
                        val percentage = (scoreValue.toFloat() / active.quizQuestions.size.toFloat()) * 100f
                        val passed = percentage >= 70f

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (passed) Icons.Default.Verified else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (passed) ActiveGreen else AlertRed,
                                modifier = Modifier.size(70.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = if (passed) "DECISION MATRIX UNLOCKED!" else "DECRYPTION ATTEMPT FAILED",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 18.sp
                            )

                            Text(
                                text = "Score ratio achieved: $scoreValue / ${active.quizQuestions.size} ($percentage%)",
                                color = if (passed) ActiveGreen else AlertRed,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = if (passed) "Congratulations Agent! Cryptographic certificate shield linked to profile node successfully. +${active.xpReward} XP awarded."
                                else "Insufficient accuracy levels. Redo syllabus notes and secure higher comprehension counts.",
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            Button(
                                onClick = {
                                    quizSessionActive = false
                                    onBack()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                modifier = Modifier
                                    .border(1.5.dp, NeonCyan, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 16.dp)
                            ) {
                                Text("FINISH SESSION", color = NeonCyan, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}
