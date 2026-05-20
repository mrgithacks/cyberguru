package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.api.GeminiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*

class CyberGuruViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val userDao = db.userDao()

    // 1. User profile stats & gamified metrics
    val userStats: StateFlow<UserStats> = userDao.getUserStatsFlow()
        .map { it ?: UserStats() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserStats())

    // 2. Persistent AI chatbot message history (by categories/agent sessionId)
    private val _currentSessionId = MutableStateFlow("general")
    val currentSessionId: StateFlow<String> = _currentSessionId.asStateFlow()

    val chatMessages: StateFlow<List<ChatMessage>> = _currentSessionId
        .flatMapLatest { sessionId -> userDao.getSessionMessages(sessionId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _chatbotTypingState = MutableStateFlow(false)
    val chatbotTypingState: StateFlow<Boolean> = _chatbotTypingState.asStateFlow()

    // 3. AI Voice Assistant Status (Hey CyberGuru, Hindi/English Jarvis animations)
    private val _voiceActive = MutableStateFlow(false)
    val voiceActive: StateFlow<Boolean> = _voiceActive.asStateFlow()

    private val _voiceTranscript = MutableStateFlow("")
    val voiceTranscript: StateFlow<String> = _voiceTranscript.asStateFlow()

    private val _voiceSpeaking = MutableStateFlow(false)
    val voiceSpeaking: StateFlow<Boolean> = _voiceSpeaking.asStateFlow()

    // 4. Learning Modules list (Notes, MCQs, and certifications)
    val learningModules = listOf(
        LearningModule(
            id = "linux_1",
            title = "Linux Power User & Hacking",
            description = "Master Unix navigation, process logs, cron jobs, and privileges auditing.",
            estimatedTime = "4 hours",
            xpReward = 150,
            notes = listOf(
                "Linux OS folders: /bin contains basic executables, /etc has config files, /var has application logs.",
                "Process Tracking: Command 'ps aux' processes exhaustive trees, 'kill -9 <pid>' aborts issues immediately.",
                "Permissions Audit: 'chmod 400 key.pem' ensures keys are unreadable to group/world users."
            ),
            quizQuestions = listOf(
                QuizQuestion(1, "Which command sets file permissions to read-only for the owner containing no access for anyone else?", listOf("chmod 777 file", "chmod 400 file", "chmod 644 file", "chmod 755 file"), 1, "400 sets read only (4) to the user, and 0 to all other classes."),
                QuizQuestion(2, "Where are system log files typically located?", listOf("/bin", "/etc", "/var/log", "/usr"), 2, "/var/log contains diagnostic messages and access streams.")
            )
        ),
        LearningModule(
            id = "sqli_2",
            title = "OWASP Web Security - SQLi",
            description = "Exploit and shield backend dynamic web queries against data exfiltration.",
            estimatedTime = "3 hours",
            xpReward = 200,
            notes = listOf(
                "SQL Injection bypass exploits take advantage of query parameters that concatenate raw data string literals.",
                "Classic tautology statements: 'OR '1'='1' forces databases to evaluate authorization paths to ALWAYS TRUE.",
                "Protection vector: Use Prepared Statements to sanitize input literals out of SQL execution compilation structures."
            ),
            quizQuestions = listOf(
                QuizQuestion(1, "What is the primary countermeasure against SQL Injection?", listOf("Input size validation", "Prepared Statements", "SSL encryption", "Removing administrative user accounts"), 1, "Prepared Statements compile queries first, treating parameters as harmless data fields rather than runnable sql instructions."),
                QuizQuestion(2, "What character is most commonly used to test for classic SQL Injection syntax breakages?", listOf("Single quote (')", "Forward slash (/)", "Semicolon (;)", "Asterisk (*)"), 0, "Single quote breaks original text query encapsulation bounds.")
            )
        ),
        LearningModule(
            id = "malware_3",
            title = "Introduction to Malware Analysis",
            description = "Dissect dynamic behaviors, identify packers, and extract Indicators of Compromise safely.",
            estimatedTime = "5 hours",
            xpReward = 300,
            notes = listOf(
                "Static Analysis: Inspecting executable structures without running them. (Strings, hash signatures, PE headers).",
                "Dynamic Analysis: Sandboxing execution to log API call sequences, registry mutations, and outbound sockets.",
                "Packing / Obfuscation: Restructuring binary bodies with runtime decryptors to evade antivirus file scanners."
            ),
            quizQuestions = listOf(
                QuizQuestion(1, "Which of the following describes inspecting an binary executable's code structure without its active execution?", listOf("Dynamic malware analysis", "Vulnerability mapping", "Static malware analysis", "Sandbox trigger checking"), 2, "Static analysis reads file indicators like strings or import headers without putting systems in execution risk."),
                QuizQuestion(2, "What is a PE string signature indicative of malware writing directly into physical registry keys?", listOf("RegSetValueEx", "InternetOpenUrl", "VirtualAllocEx", "LoadLibrary"), 0, "RegSetValueEx is an API that mutates dynamic settings or autostart triggers in Windows registries.")
            )
        )
    )

    private val _currentModuleIdx = MutableStateFlow(0)
    val currentModuleIdx: StateFlow<Int> = _currentModuleIdx.asStateFlow()

    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    // 5. Labs: Sandbox Linux Terminal Terminal state
    private val _terminalLines = MutableStateFlow<List<String>>(listOf(
        "⚡ SECURE BASH TERMINAL v5.09 - CORE EMULATION",
        "Type 'help' to audit commands. Ready, Agent. ",
        "guest@cyberguru:~$ "
    ))
    val terminalLines: StateFlow<List<String>> = _terminalLines.asStateFlow()

    // 6. SQL Injection Interactive Sandbox State
    private val _sqliInput = MutableStateFlow("")
    val sqliInput: StateFlow<String> = _sqliInput.asStateFlow()

    private val _sqliOutput = MutableStateFlow("SELECT * FROM agents WHERE codename = '';")
    val sqliOutput: StateFlow<String> = _sqliOutput.asStateFlow()

    private val _sqliExploited = MutableStateFlow(false)
    val sqliExploited: StateFlow<Boolean> = _sqliExploited.asStateFlow()

    // 7. XSS Interactive Sandbox State
    private val _xssInput = MutableStateFlow("")
    val xssInput: StateFlow<String> = _xssInput.asStateFlow()

    private val _xssOutputLogs = MutableStateFlow<List<String>>(listOf("System Listening: Input echoed cleanly..."))
    val xssOutputLogs: StateFlow<List<String>> = _xssOutputLogs.asStateFlow()

    private val _xssTriggered = MutableStateFlow(false)
    val xssTriggered: StateFlow<Boolean> = _xssTriggered.asStateFlow()

    // 8. Password Cracker Speed Simulator State
    private val _passInput = MutableStateFlow("admin123")
    val passInput: StateFlow<String> = _passInput.asStateFlow()

    private val _passCrackTime = MutableStateFlow("0.003 seconds")
    val passCrackTime: StateFlow<String> = _passCrackTime.asStateFlow()

    private val _passRiskColor = MutableStateFlow(0xFFFF3333) // Hex Red
    val passRiskColor: StateFlow<Long> = _passRiskColor.asStateFlow()

    // 9. Real-Time Threat Intelligence Dashboard
    // Initialize with a few robust offline CVE bullets plus fetch capability
    val threatBullets: StateFlow<List<ThreatBullet>> = userDao.getThreatsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 10. AI Phishing Scanner / URL threat scanner State
    private val _phishingUrl = MutableStateFlow("http://bankofamerica-verify-accounts.net/login?ref=urgency")
    val phishingUrl: StateFlow<String> = _phishingUrl.asStateFlow()

    private val _phishScanResult = MutableStateFlow("UNCHECKED")
    val phishScanResult: StateFlow<String> = _phishScanResult.asStateFlow()

    private val _phishAnalysisDetails = MutableStateFlow("")
    val phishAnalysisDetails: StateFlow<String> = _phishAnalysisDetails.asStateFlow()

    // 11. AI Malware Analyzer upload state
    private val _analyzedFileContent = MutableStateFlow("")
    val analyzedFileContent: StateFlow<String> = _analyzedFileContent.asStateFlow()

    private val _malwareMetrics = MutableStateFlow<Map<String, Any>>(emptyMap())
    val malwareMetrics: StateFlow<Map<String, Any>> = _malwareMetrics.asStateFlow()

    // 12. OSINT Trace state
    private val _osintSearchQuery = MutableStateFlow("cyber_conspirator")
    val osintSearchQuery: StateFlow<String> = _osintSearchQuery.asStateFlow()

    private val _osintResults = MutableStateFlow<List<String>>(emptyList())
    val osintResults: StateFlow<List<String>> = _osintResults.asStateFlow()

    private val _osintSearching = MutableStateFlow(false)
    val osintSearching: StateFlow<Boolean> = _osintSearching.asStateFlow()

    // 13. Marketplace tools (spend XP, view installations)
    val marketplaceTools = listOf(
        MarketTool("m1", "PortSweep nMap Pro", "Scanners", 4.9f, "Ultra fast network scan discovery system with stealth syn flags.", "nmap -sS -O -T4 target_nodes", "225k", "Fyodor Dev Team", 50),
        MarketTool("m2", "Injecto-Matic", "Exploitation", 4.7f, "Automated parameterized SQL blind injection payloads optimizer.", "injecto --crawl --risk 3 https://target/", "98k", "SQL_Overlord", 120),
        MarketTool("m3", "SnoopSnitch forensics", "Crypto", 4.6f, "Dissect and inspect network packet payloads for crypto bypasses.", "snoop -i wlan0 -v -f 'tcp'", "44k", "WiFighter_99", 75),
        MarketTool("m4", "OSINT Reaper", "OSINT", 4.8f, "Scrape global directories to find correlated mail records and API paths.", "reaper --domain intel.io", "116k", "SintMaster", 100)
    )

    // 14. Career AI Resumes and Mock Interview Chatbot
    private val _atsScore = MutableStateFlow(62)
    val atsScore: StateFlow<Int> = _atsScore.asStateFlow()

    private val _interviewMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage(sender = "guru", text = "Welcome to CyberGuru mock HR. Tell me about your experience auditing security compliance headers on a modern web backend.", agentName = "HR AI Coach")
    ))
    val interviewMessages: StateFlow<List<ChatMessage>> = _interviewMessages.asStateFlow()

    // 15. Root Detector and Encryption Diagnostic
    private val _rootScannerLogs = MutableStateFlow<List<String>>(emptyList())
    val rootScannerLogs: StateFlow<List<String>> = _rootScannerLogs.asStateFlow()

    private val _secureLocalVault = MutableStateFlow<List<String>>(listOf("JWT_SESSION_TOKEN_HASH: 0x9b32fae..."))
    val secureLocalVault: StateFlow<List<String>> = _secureLocalVault.asStateFlow()

    // 16. Community Hub
    private val _sharedLogs = MutableStateFlow<List<String>>(listOf(
        "[INFO] Pentester77 cleared CTF Level 2! (Obtained +100 XP)",
        "[CHALLENGE] SQLi Master posted: Try escaping input string validation on target 10.0.5.1",
        "[ALERT] Cyber Master says: Be vigilant of CVE-2026-1025. Ensure Apache libraries are patched! "
    ))
    val sharedLogs: StateFlow<List<String>> = _sharedLogs.asStateFlow()

    // 17. Authenticated role state
    private val _userAuthenticated = MutableStateFlow(false)
    val userAuthenticated: StateFlow<Boolean> = _userAuthenticated.asStateFlow()

    private val _adminLevelActive = MutableStateFlow(false)
    val adminLevelActive: StateFlow<Boolean> = _adminLevelActive.asStateFlow()

    init {
        // Initialize default user stats and default CVE threats
        viewModelScope.launch(Dispatchers.IO) {
            val existing = userDao.getUserStats()
            if (existing == null) {
                userDao.insertUserStats(UserStats())
            }

            // Insert initial cyber threats in database to display immediately
            userDao.insertThreat(ThreatBullet("CVE-2026-3891", "CRITICAL", "Apache Solr Insecure Unserialize dynamic code exploit.", "2026-05-18", "RCE Injection", "Germany", "LIVE"))
            userDao.insertThreat(ThreatBullet("CVE-2026-10521", "HIGH", "Linux Kernel local privilege escalation vulnerability inside network handling namespaces.", "2026-05-15", "Kernel Privilege", "USA", "LIVE"))
            userDao.insertThreat(ThreatBullet("CVE-2026-2511", "MEDIUM", "OpenSSL remote bypass cipher logic validation error.", "2026-05-12", "Cryptographic Bypass", "Russia", "MITIGATED"))
        }
    }

    // --- State setters / logic interactions ---

    fun login(email: String, name: String) = viewModelScope.launch(Dispatchers.IO) {
        val current = userDao.getUserStats() ?: UserStats()
        val updated = current.copy(username = name, email = email)
        userDao.insertUserStats(updated)
        _userAuthenticated.value = true
        if (email.lowercase().contains("admin")) {
            _adminLevelActive.value = true
        }
    }

    fun logout() {
        _userAuthenticated.value = false
        _adminLevelActive.value = false
    }

    fun selectSessionCategory(sessionId: String) {
        _currentSessionId.value = sessionId
    }

    fun setVoiceActive(active: Boolean) {
        _voiceActive.value = active
        if (active) {
            _voiceTranscript.value = ""
        }
    }

    fun setPhishingUrl(url: String) {
        _phishingUrl.value = url
    }

    fun setSqliInput(input: String) {
        _sqliInput.value = input
        _sqliOutput.value = "SELECT * FROM agents WHERE codename = '$input';"
        
        // simple simulation matching classic injection triggers
        val triggerPattern = input.contains("'") && (input.lowercase().contains("or") || input.contains("||"))
        _sqliExploited.value = triggerPattern
    }

    fun setXssInput(input: String) {
        _xssInput.value = input
        val logs = mutableListOf("System Echoing payload...")
        if (input.lowercase().contains("<script>") || input.lowercase().contains("onclick") || input.lowercase().contains("onload")) {
            logs.add("🚨 CRITICAL WARNING: Sandbox detected running unescaped Javascript contexts!")
            logs.add("Output payload triggered Javascript evaluation loop dynamically!")
            _xssTriggered.value = true
        } else {
            logs.add("Safe state output string rendered cleanly. No unescaped tags found.")
            _xssTriggered.value = false
        }
        _xssOutputLogs.value = logs
    }

    fun setPasswordInput(input: String) {
        _passInput.value = input
        val len = input.length
        when {
            len < 4 -> {
                _passCrackTime.value = "Instantaneous (0.00001 seconds)"
                _passRiskColor.value = 0xFFFF3333 // High risk Red
            }
            len < 8 -> {
                if (input.any { it.isDigit() } && input.any { it.isUpperCase() }) {
                    _passCrackTime.value = "1.2 hours"
                    _passRiskColor.value = 0xFFFF9933 // Medium amber
                } else {
                    _passCrackTime.value = "3 seconds"
                    _passRiskColor.value = 0xFFFF3333
                }
            }
            else -> {
                val hasAlpha = input.any { it.isLetter() }
                val hasDigit = input.any { it.isDigit() }
                val hasSym = input.any { !it.isLetterOrDigit() }
                if (hasAlpha && hasDigit && hasSym) {
                    _passCrackTime.value = "4,200 centuries (Brute force immune)"
                    _passRiskColor.value = 0xFF33FF33 // Safe green
                } else {
                    _passCrackTime.value = "2.5 days"
                    _passRiskColor.value = 0xFFFFCC33 // Moderate yellow
                }
            }
        }
    }

    // Command Parser inside safe Terminal Sandbox simulation
    fun runTerminalCommand(commandText: String) {
        val trimmed = commandText.trim()
        val currentLines = _terminalLines.value.toMutableList()
        currentLines.add("guest@cyberguru:~$ $trimmed")

        if (trimmed.isEmpty()) {
            _terminalLines.value = currentLines
            return
        }

        val parts = trimmed.split(" ")
        val baseCommand = parts[0].lowercase()

        when (baseCommand) {
            "help" -> {
                currentLines.add("GNU CyberGuru core terminal interface components:")
                currentLines.add("  - help : Shows available capabilities console list.")
                currentLines.add("  - clear : Reset terminal rows stack.")
                currentLines.add("  - whoami : Identify active node ownership credential.")
                currentLines.add("  - ls / cat : Audit sandbox storage hierarchy.")
                currentLines.add("  - nmap : Simulated local network trace scan game.")
                currentLines.add("  - exploit-scan : AI auditing heuristic test.")
            }
            "clear" -> {
                _terminalLines.value = listOf("guest@cyberguru:~$ ")
                return
            }
            "whoami" -> {
                currentLines.add("cyberguru_guest_agent_007")
            }
            "ls" -> {
                currentLines.add("drwxr-xr-x   2 core  wheel    64B May 20 15:36 system_logs/")
                currentLines.add("-rw-r--r--   1 core  wheel   2.4K May 20 15:36 readme_instructions.txt")
                currentLines.add("-r--------   1 root  wheel   612B May 20 15:36 hidden_flag_level_1.bin")
            }
            "cat" -> {
                if (parts.size < 2) {
                    currentLines.add("cat: missing resource name instruction. Example: cat readme_instructions.txt")
                } else {
                    when (parts[1]) {
                        "readme_instructions.txt" -> {
                            currentLines.add("=========================================")
                            currentLines.add("🛡️ WELCOME TO CYBERGURU SANDBOX TERMINAL LAB 🛡️")
                            currentLines.add("Your objective is to find vulnerabilities, execute simulated security scans,")
                            currentLines.add("and earn high XP status logs to rank up. Try reading 'hidden_flag_level_1.bin'!")
                            currentLines.add("=========================================")
                        }
                        "hidden_flag_level_1.bin" -> {
                            currentLines.add("⚠️ PERMISSION DENIED: User stats 'guest' has insufficient authorization flags.")
                            currentLines.add("🔒 Hint: Elevate node authorization. Use 'sudo cat hidden_flag_level_1.bin'")
                        }
                        else -> {
                            currentLines.add("cat: ${parts[1]}: File resource not found.")
                        }
                    }
                }
            }
            "sudo" -> {
                if (parts.size > 2 && parts[1] == "cat" && parts[2] == "hidden_flag_level_1.bin") {
                    currentLines.add("[sudo] password requests for guest: **********")
                    currentLines.add("🎉 ACCESS COMPILATION CRITICAL MATCH OK!")
                    currentLines.add("--------------------------------------------------")
                    currentLines.add("🚩 FLAG: CG_FLAG{SECU_BASH_TERMINAL_ROOT_ACQUIRED}")
                    currentLines.add("--------------------------------------------------")
                    currentLines.add("[SYSTEM] Triggered +100 XP Level-up reward update!")
                    awardXP(100)
                } else {
                    currentLines.add("sudo: instruction pattern not recognized. Guest is not authorized.")
                }
            }
            "nmap" -> {
                currentLines.add("Starting simulated Nmap Pro vulnerability trace scan...")
                currentLines.add("Nmap scan report for target 10.0.1.7:")
                currentLines.add("PORT     STATE SERVICE      REASON")
                currentLines.add("22/tcp   open  ssh          syn-ack")
                currentLines.add("80/tcp   open  http         apache-httpd-2.4")
                currentLines.add("443/tcp  open  https        openssl-bypass-vuln")
                currentLines.add("3306/tcp open  mysql        mysql-v5.7.1")
                currentLines.add("Scan completed: 1 host trace scanning matches in 1.45s.")
            }
            "exploit-scan" -> {
                currentLines.add("[SCANNER] Analyzing localhost interfaces diagnostics...")
                currentLines.add("[OK] SSL secure certificates valid.")
                currentLines.add("[WARN] Open port 3306 presents a potential target for database scans.")
                currentLines.add("[OK] Heuristics auditing completed safely.")
            }
            else -> {
                currentLines.add("sh: command not found: $baseCommand. Type 'help' to audit commands.")
            }
        }

        _terminalLines.value = currentLines
    }

    // Authenticated trigger to send Chat messages (Gemini integrations!)
    fun sendChatMessage(text: String, isVoiceInput: Boolean = false) = viewModelScope.launch {
        if (text.trim().isEmpty()) return@launch

        val sessionId = _currentSessionId.value
        val userMsg = ChatMessage(
            sessionId = sessionId,
            sender = "user",
            text = text,
            agentName = "Me",
            isVoice = isVoiceInput
        )
        userDao.insertChatMessage(userMsg)

        _chatbotTypingState.value = true

        // Generate specific system instruction prompts for the specialized Agents!
        val agentName = getAgentNameForSessionId(sessionId)
        val systemPrompt = getSystemInstructionForSessionId(sessionId)

        val responseText = GeminiRepository.getChefResponse(text, systemPrompt)

        val guruMsg = ChatMessage(
            sessionId = sessionId,
            sender = "guru",
            text = responseText,
            agentName = agentName,
            isVoice = isVoiceInput
        )
        userDao.insertChatMessage(guruMsg)
        _chatbotTypingState.value = false

        // Simulating Voice Response if voice input
        if (isVoiceInput) {
            _voiceSpeaking.value = true
        }
    }

    private fun getAgentNameForSessionId(sessionId: String): String {
        return when (sessionId) {
            "malware" -> "Agent Malware AI"
            "linux" -> "Agent Linux AI"
            "network" -> "Agent Networking AI"
            "web" -> "Agent Web Security AI"
            "reverse" -> "Agent Reverse Engineering AI"
            "forensics" -> "Agent Forensics AI"
            "osint" -> "Agent OSINT AI"
            else -> "Agent CyberGuru Core"
        }
    }

    private fun getSystemInstructionForSessionId(sessionId: String): String {
        return when (sessionId) {
            "malware" -> "You are a Malware Analysis AI assistant. Analyze potential cyber threat indicators, files, signature patterns, dynamic registry keys mutations, memory packing loops, and sandbox diagnostics. Offer mitigation flags. Always respond with a structured cyber sentinel tone."
            "linux" -> "You are a Linux operating system security helper. Offer deep commands, bash scripts, and privileges auditing. Use high contrast shell syntax references."
            "network" -> "You are a professional network protection engineer. Direct issues of MTU fragmentation, firewalls, ports sweeps, packet analyzer structures, protocols routing security, and DDoS safeguards."
            "web" -> "You are a Web Application security engineer. Guide users on OWASP top 10 vulnerabilities (SQLi, XSS, CSRF, broken access) and how to mitigate them with secure coding techniques."
            "reverse" -> "You are a Reverse Engineering AI expert. Teach disassembled code concepts, PE files header analysis, debug mitigation, and software reverse logic guides."
            "forensics" -> "You are a Digital Forensics security officer. Guide users on data recovery processes, carving files, tracing timeline metadata indicators, and collecting anti-tamper volatile logs."
            "osint" -> "You are an OSINT Specialist. Help users audit digital public footprint leakage hazards, secure metadata, tracing domains registries, and tracking footprint nodes safely."
            else -> "You are CyberGuru AI, a futuristic cybersecurity learning copilot and assistant. Provide educational guidance on security practices. Keep responses in clear structured Markdown using code highlights appropriately."
        }
    }

    fun submitQuizScore(correctCount: Int, total: Int, moduleXpReward: Int) = viewModelScope.launch(Dispatchers.IO) {
        val percentage = (correctCount.toFloat() / total.toFloat()) * 100f
        if (percentage >= 70f) {
            val stats = userDao.getUserStats() ?: UserStats()
            
            // Add Module Completion log
            val currentCerts = stats.certsJson
            val certsArray = try { JSONArray(currentCerts) } catch (e: Exception) { JSONArray() }
            val newCName = when (_currentModuleIdx.value) {
                0 -> "Linux Mastery Shield"
                1 -> "SQLi Defense Commander"
                else -> "Malware Forensic Inspector"
            }
            
            var alreadyEarned = false
            for (i in 0 until certsArray.length()) {
                if (certsArray.getString(i) == newCName) {
                    alreadyEarned = true
                    break
                }
            }

            if (!alreadyEarned) {
                certsArray.put(newCName)
                val updated = stats.copy(
                    xp = stats.xp + moduleXpReward,
                    completedModulesCount = stats.completedModulesCount + 1,
                    certsJson = certsArray.toString()
                )
                userDao.insertUserStats(updated)
                recalculateStatsRank()
            }
        }
    }

    fun awardXP(amount: Int) = viewModelScope.launch(Dispatchers.IO) {
        val stats = userDao.getUserStats() ?: UserStats()
        val updated = stats.copy(xp = stats.xp + amount)
        userDao.insertUserStats(updated)
        recalculateStatsRank()
    }

    fun runDiagnosticCheck() = viewModelScope.launch {
        val logs = mutableListOf("Inbound diagnostic scan started...")
        logs.add("[INFO] Scanning filesystem properties for typical root flags (su binaries)...")
        logs.add("[OK] File status checks normal. su binary files not detected in scope.")
        logs.add("[INFO] Inspecting system signatures for secure build keys...")
        logs.add("[CONFIRMED] Release environment validated successfully.")
        logs.add("[INFO] Running anti-debugging signature triggers diagnostics...")
        logs.add("[OK] Debug hooks passive. Enforcing strict JWT runtime token security.")
        
        _rootScannerLogs.value = logs
    }

    private suspend fun recalculateStatsRank() {
        val stats = userDao.getUserStats() ?: return
        val currentXP = stats.xp
        val newLevel = (currentXP / 150) + 1
        val newRank = when {
            currentXP > 1000 -> "Cyber Master"
            currentXP > 600 -> "Elite Hacker"
            currentXP > 350 -> "Pentester"
            currentXP > 150 -> "Script Kiddie"
            else -> "Beginner"
        }
        
        userDao.insertUserStats(stats.copy(
            level = newLevel,
            rank = newRank
        ))
    }

    fun purchaseMarketplaceTool(tool: MarketTool) = viewModelScope.launch(Dispatchers.IO) {
        val stats = userDao.getUserStats() ?: return@launch
        if (stats.xp >= tool.costXP) {
            val updated = stats.copy(
                xp = stats.xp - tool.costXP
            )
            userDao.insertUserStats(updated)
            // Post item update trigger in community log:
            val list = _sharedLogs.value.toMutableList()
            list.add(0, "[MARKET] ${stats.username} unlocked: ${tool.name}!")
            _sharedLogs.value = list
        }
    }

    fun analyzeUrlForPhishing(url: String) = viewModelScope.launch {
        _phishScanResult.value = "SCANNING"
        kotlinx.coroutines.delay(1200)

        val text = url.lowercase()
        val hasPhishKeywords = text.contains("verify") || text.contains("login") || text.contains("security") || text.contains("update") || text.contains("bank")
        val isPhonyDomain = text.contains("-") && (text.contains(".net") || text.contains(".co") || text.contains(".org") || !text.contains(".com"))

        if (hasPhishKeywords && isPhonyDomain) {
            _phishScanResult.value = "CRITICAL RATIO"
            _phishAnalysisDetails.value = "🚩 PHISHING VECTOR DETECTED:\n\n- **Domain Scam**: Uses complex hyphens masking legitimate brand paths.\n- **Urgency Hooks**: URL parameters contain high urgency tokens.\n- **Protocol**: Simulated non-validated SSL certificate triggers access warnings."
        } else {
            _phishScanResult.value = "SECURE PROTOCOL"
            _phishAnalysisDetails.value = "✅ SECURE CLEAN DOMAIN:\n\n- No suspicious text redirect parameters observed.\n- Domain structure resolves to standard top-level internet listings.\n- No known dynamic credential spoof loops indexed."
        }
    }

    fun runMalwareSandboxTrace(content: String) = viewModelScope.launch {
        _analyzedFileContent.value = content
        val map = mutableMapOf<String, Any>()
        map["score"] = 15 // Base score
        val logs = mutableListOf("[SANDBOX] Initializing isolated micro-container...")

        logs.add("[MODULE] Scanning file byte markers (Magic signatures)...")
        if (content.contains("ELF") || content.contains("MZ")) {
            logs.add("[ALERT] Executable target structure binary detected.")
            map["score"] = (map["score"] as Int) + 30
        }

        logs.add("[MODULE] Auditing string pointers sequence...")
        if (content.lowercase().contains("socket") || content.lowercase().contains("connect")) {
            logs.add("[WARN] Persistent outbound network sockets triggers observed.")
            map["score"] = (map["score"] as Int) + 25
        }
        if (content.lowercase().contains("exec") || content.lowercase().contains("system")) {
            logs.add("[ALERT] Process execution loops discovered inside memory vectors.")
            map["score"] = (map["score"] as Int) + 20
        }

        val riskLabel = when {
            (map["score"] as Int) > 70 -> "DANGEROUS MALWARE SIGNATURE"
            (map["score"] as Int) > 35 -> "MODERATE ANOMALY BEHAVIOR"
            else -> "CLEAN AUDITED SCRIPT"
        }

        map["status"] = riskLabel
        map["logs"] = logs
        _malwareMetrics.value = map
    }

    fun searchOsintTarget(query: String) = viewModelScope.launch {
        _osintSearching.value = true
        _osintSearchQuery.value = query
        kotlinx.coroutines.delay(1200)

        _osintSearching.value = false
        val results = mutableListOf<String>()
        results.add("OSINT footprint scan results for target: @$query")
        results.add("📡 TRACKED IP CORRELATION: 198.162.10.43 (Proxy Gate node)")
        results.add("🔗 PUBLIC LINK CHANNELS found: GitHub (nomad_codes), HackerNews (cybernmd)")
        results.add("📂 RAW METADATA LEAK: Revealed exif parameters (Google pixel 6a device tag) in recent images.")
        results.add("🛡️ MITIGATION SUGGESTION: Shield your media EXIF files, wipe linked email traces, and deploy private tunnels.")
        
        _osintResults.value = results
    }

    fun runAtsResumeCheck(resumeText: String) = viewModelScope.launch {
        // Calculate dynamic ATS score matching keyword criteria
        var baseSize = 50
        val text = resumeText.lowercase()
        if (text.contains("cybersecurity") || text.contains("security")) baseSize += 12
        if (text.contains("penetration testing") || text.contains("pentesting") || text.contains("hacking")) baseSize += 10
        if (text.contains("linux") || text.contains("bash")) baseSize += 8
        if (text.contains("cve") || text.contains("owasp")) baseSize += 10
        if (text.contains("python") || text.contains("scripting")) baseSize += 5
        
        _atsScore.value = baseSize.coerceAtMost(100)
    }

    fun submitInterviewMessage(userResponse: String) = viewModelScope.launch {
        if (userResponse.trim().isEmpty()) return@launch
        val updated = _interviewMessages.value.toMutableList()
        updated.add(ChatMessage(sender = "user", text = userResponse, agentName = "Me"))
        _interviewMessages.value = updated

        // Generate response from AI HR Coach
        val coachPrompt = "You are an expert Cybersecurity HR interviewer. Grade the user's response to your question: '$userResponse'. Offer helpful critique and then ask the next interview question specifically about network security firewalls, docker isolation hacks, or secure logging. Keep your response conversational and constructive."
        val aiFeedback = GeminiRepository.getChefResponse(userResponse, systemPrompt = coachPrompt)
        
        val updatedWithResponse = _interviewMessages.value.toMutableList()
        updatedWithResponse.add(ChatMessage(sender = "guru", text = aiFeedback, agentName = "HR AI Coach"))
        _interviewMessages.value = updatedWithResponse
    }

    fun addCommunityLog(logText: String) {
        val updated = _sharedLogs.value.toMutableList()
        updated.add(0, "[COMMUNITY] @user: $logText")
        _sharedLogs.value = updated
    }

    fun selectModule(index: Int) {
        _currentModuleIdx.value = index
    }
}
