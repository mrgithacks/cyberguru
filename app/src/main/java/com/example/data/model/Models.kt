package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val userId: String = "local_user",
    val username: String = "CYBER_NOMAD_77",
    val email: String = "nomad@cyberguru.ai",
    val xp: Int = 120, // starts with some XP
    val level: Int = 1,
    val rank: String = "Beginner", // Beginner, Script Kiddie, Pentester, Elite Hacker, Cyber Master
    val streak: Int = 5,
    val completedModulesCount: Int = 0,
    val certsJson: String = "[]", // Serialized JSON array of earned certificate names
    val forensicXP: Int = 0,
    val webSecXP: Int = 0,
    val malwareXP: Int = 0,
    val linuxXP: Int = 0,
    val networkXP: Int = 0,
    val weakTopicsJson: String = "[\"Reverse Engineering\"]" // default weaknesses to track
)

@Entity(tableName = "chat_message")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String = "general", // "general", "malware", "linux", "network", "web", "reverse", "forensics", "osint"
    val sender: String, // "user", "guru" (AI)
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val agentName: String = "CyberGuru Core",
    val isVoice: Boolean = false
)

@Entity(tableName = "threat_bullet")
data class ThreatBullet(
    @PrimaryKey val cveId: String,
    val severity: String, // "CRITICAL", "HIGH", "MEDIUM"
    val description: String,
    val dateObserved: String,
    val attackType: String,
    val originCountry: String,
    val status: String // "LIVE", "MITIGATED"
)

data class CyberLab(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val xpReward: Int,
    val difficulty: String // "EASY", "MEDIUM", "HARD"
)

data class MarketTool(
    val id: String,
    val name: String,
    val category: String, // "Scanners", "Exploitation", "Forensics", "OSINT"
    val rating: Float,
    val description: String,
    val installCmd: String,
    val downloadCount: String,
    val author: String,
    val costXP: Int = 0
)

data class LearningModule(
    val id: String,
    val title: String,
    val description: String,
    val estimatedTime: String,
    val xpReward: Int,
    val notes: List<String>,
    val quizQuestions: List<QuizQuestion>
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIdx: Int,
    val explanation: String
)
