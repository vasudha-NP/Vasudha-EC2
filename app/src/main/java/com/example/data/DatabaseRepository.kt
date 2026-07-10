package com.example.data

import java.security.MessageDigest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseRepository(private val db: AppDatabase) {
    val userDao = db.userDao()
    val fileDao = db.fileDao()
    val quizDao = db.quizDao()
    val logDao = db.logDao()

    // --- Authentication ---
    fun hashPassword(password: String): String {
        return try {
            val bytes = password.toByteArray()
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(bytes)
            digest.fold("") { str, it -> str + "%02x".format(it) }
        } catch (e: Exception) {
            password // Fallback in case of hash failure
        }
    }

    suspend fun registerUser(username: String, passwordRaw: String, fullName: String, role: String): User? = withContext(Dispatchers.IO) {
        val existing = userDao.getUserByUsername(username)
        if (existing != null) return@withContext null

        val passwordHash = hashPassword(passwordRaw)
        val user = User(
            username = username,
            passwordHash = passwordHash,
            fullName = fullName,
            role = role
        )
        val id = userDao.insertUser(user)
        if (id > 0) {
            val registeredUser = user.copy(id = id.toInt())
            // Preload sample files for this student so they have active lab data
            preloadFilesForUser(registeredUser)
            logActivity(registeredUser.id, registeredUser.username, "Registration", "User registered as $role")
            registeredUser
        } else {
            null
        }
    }

    suspend fun authenticateUser(username: String, passwordRaw: String): User? = withContext(Dispatchers.IO) {
        val user = userDao.getUserByUsername(username) ?: return@withContext null
        val hash = hashPassword(passwordRaw)
        if (user.passwordHash == hash) {
            logActivity(user.id, user.username, "Login", "Successfully logged into the platform")
            user
        } else {
            logActivity(user.id, user.username, "Login Failed", "Failed login attempt with password")
            null
        }
    }

    // --- Files Management ---
    fun getFilesForUser(userId: Int, role: String): Flow<List<FileItem>> {
        return if (role == "ADMIN") {
            fileDao.getAllFiles()
        } else {
            fileDao.getFilesByUser(userId)
        }
    }

    suspend fun addFile(
        userId: Int,
        username: String,
        name: String,
        fileType: String,
        fileSizeKb: Long,
        storageType: String,
        content: String = ""
    ): Boolean = withContext(Dispatchers.IO) {
        val file = FileItem(
            userId = userId,
            username = username,
            name = name,
            fileType = fileType.uppercase(),
            fileSizeKb = fileSizeKb,
            storageType = storageType,
            simulatedContent = content
        )
        val id = fileDao.insertFile(file)
        if (id > 0) {
            logActivity(userId, username, "Upload File", "Uploaded $name ($fileType) to simulated $storageType")
            true
        } else {
            false
        }
    }

    suspend fun renameFile(fileId: Int, newName: String, userId: Int, username: String): Boolean = withContext(Dispatchers.IO) {
        val file = fileDao.getFileById(fileId) ?: return@withContext false
        val updatedFile = file.copy(name = newName)
        fileDao.updateFile(updatedFile)
        logActivity(userId, username, "Rename File", "Renamed file ${file.name} to $newName")
        true
    }

    suspend fun deleteFile(fileId: Int, userId: Int, username: String): Boolean = withContext(Dispatchers.IO) {
        val file = fileDao.getFileById(fileId) ?: return@withContext false
        fileDao.deleteFileById(fileId)
        logActivity(userId, username, "Delete File", "Deleted file ${file.name} from simulated ${file.storageType}")
        true
    }

    // --- Preloading Files ---
    private suspend fun preloadFilesForUser(user: User) {
        val sampleFiles = listOf(
            FileItem(
                userId = user.id,
                username = user.username,
                name = "aws_storage_guide.pdf",
                fileType = "PDF",
                fileSizeKb = 2450,
                storageType = "S3",
                simulatedContent = "AWS S3 vs EBS Guide. Key differences: S3 is a global object storage system with unlimited capacity, ideal for static content, files, and backups. EBS is block storage attached as a virtual drive to an EC2 instance, limited by size, ideal for databases and OS files.",
                isPreloaded = true
            ),
            FileItem(
                userId = user.id,
                username = user.username,
                name = "index.html",
                fileType = "TXT",
                fileSizeKb = 4,
                storageType = "EBS",
                simulatedContent = "<html>\n<head>\n  <title>EC2 Nginx Server</title>\n</head>\n<body>\n  <h1>Welcome to Cloud Storage Learning Platform!</h1>\n  <p>This page is served from your virtual Ubuntu EC2 instance.</p>\n</body>\n</html>",
                isPreloaded = true
            ),
            FileItem(
                userId = user.id,
                username = user.username,
                name = "nginx_config.conf",
                fileType = "TXT",
                fileSizeKb = 12,
                storageType = "EBS",
                simulatedContent = "server {\n    listen 80;\n    server_name localhost;\n\n    location / {\n        root /var/www/html;\n        index index.html;\n    }\n}",
                isPreloaded = true
            ),
            FileItem(
                userId = user.id,
                username = user.username,
                name = "cloud_architecture.png",
                fileType = "PNG",
                fileSizeKb = 1420,
                storageType = "S3",
                simulatedContent = "[Simulated Architecture Diagram representing an EC2 Instance with mounted EBS storage connected to Amazon S3 Bucket via IAM Role Policy]",
                isPreloaded = true
            )
        )
        for (file in sampleFiles) {
            fileDao.insertFile(file)
        }
    }

    // --- Quiz Scores ---
    fun getScores(userId: Int, role: String): Flow<List<QuizScore>> {
        return if (role == "ADMIN") {
            quizDao.getAllScores()
        } else {
            quizDao.getScoresByUser(userId)
        }
    }

    suspend fun saveQuizScore(userId: Int, username: String, score: Int, totalQuestions: Int = 20): Boolean = withContext(Dispatchers.IO) {
        val scoreRecord = QuizScore(
            userId = userId,
            username = username,
            score = score,
            totalQuestions = totalQuestions
        )
        val id = quizDao.insertScore(scoreRecord)
        if (id > 0) {
            logActivity(userId, username, "Submit Quiz", "Completed cloud quiz with score: $score/$totalQuestions")
            true
        } else {
            false
        }
    }

    // --- Activity Logging ---
    fun getLogs(userId: Int, role: String): Flow<List<ActivityLog>> {
        return if (role == "ADMIN") {
            logDao.getAllLogs()
        } else {
            logDao.getLogsByUser(userId)
        }
    }

    suspend fun logActivity(userId: Int, username: String, action: String, details: String) {
        val log = ActivityLog(
            userId = userId,
            username = username,
            action = action,
            details = details
        )
        logDao.insertLog(log)
    }

    // --- Admin Operations ---
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()
    
    suspend fun deleteUser(userId: Int, adminId: Int, adminUsername: String) = withContext(Dispatchers.IO) {
        userDao.deleteUserById(userId)
        logActivity(adminId, adminUsername, "Delete User", "Deleted user with ID $userId")
    }
}
