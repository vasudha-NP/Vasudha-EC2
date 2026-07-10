package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val passwordHash: String,
    val fullName: String,
    val role: String, // "STUDENT" or "ADMIN"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "files")
data class FileItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val username: String,
    val name: String,
    val fileType: String, // "PDF", "DOCX", "PPTX", "TXT", "JPG", "PNG", "ZIP"
    val fileSizeKb: Long,
    val storageType: String, // "EBS" or "S3"
    val uploadDate: Long = System.currentTimeMillis(),
    val simulatedContent: String = "",
    val isPreloaded: Boolean = false
)

@Entity(tableName = "quiz_scores")
data class QuizScore(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val username: String,
    val score: Int,
    val totalQuestions: Int = 20,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val username: String,
    val action: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
