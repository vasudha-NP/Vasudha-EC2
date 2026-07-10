package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLog
import com.example.data.AppDatabase
import com.example.data.DatabaseRepository
import com.example.data.FileItem
import com.example.data.QuizScore
import com.example.data.User
import com.example.service.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Custom security rule representation
data class SecurityRule(
    val id: String,
    val name: String,
    val port: Int,
    val protocol: String = "TCP",
    val source: String = "0.0.0.0/0",
    var isEnabled: Boolean
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    val repository = DatabaseRepository(db)
    private val geminiService = GeminiService()

    // --- Authentication State ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _registrationSuccess = MutableStateFlow<Boolean>(false)
    val registrationSuccess: StateFlow<Boolean> = _registrationSuccess.asStateFlow()

    private val _registrationError = MutableStateFlow<String?>(null)
    val registrationError: StateFlow<String?> = _registrationError.asStateFlow()

    // --- Dynamic Data State (reactive flows based on logged in user) ---
    val files: StateFlow<List<FileItem>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getFilesForUser(user.id, user.role)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<ActivityLog>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getLogs(user.id, user.role)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizScores: StateFlow<List<QuizScore>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getScores(user.id, user.role)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<User>> = _currentUser
        .flatMapLatest { user ->
            if (user?.role == "ADMIN") {
                repository.getAllUsers()
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Simulated EC2 Instance State ---
    private val _isVmRunning = MutableStateFlow(true)
    val isVmRunning: StateFlow<Boolean> = _isVmRunning.asStateFlow()

    private val _securityRules = MutableStateFlow(
        listOf(
            SecurityRule("rule_ssh", "SSH (Remote Access)", 22, isEnabled = true),
            SecurityRule("rule_http", "HTTP (Nginx Server)", 80, isEnabled = true),
            SecurityRule("rule_https", "HTTPS (Secure SSL)", 443, isEnabled = false)
        )
    )
    val securityRules: StateFlow<List<SecurityRule>> = _securityRules.asStateFlow()

    val publicIp = "54.210.12.89"
    val privateIp = "172.31.22.14"
    val instanceType = "t2.micro"

    // --- Interactive Terminal State ---
    private val _terminalOutputs = MutableStateFlow<List<String>>(
        listOf(
            "Welcome to Ubuntu 22.04 LTS (GNU/Linux 5.15.0-1018-aws x86_64)",
            "System load: 0.12 | Temperature: 34.2 C | Active Nginx reverse proxy.",
            "Type 'help' to see list of educational terminal commands available.",
            "ubuntu@ec2-54-210-12-89:~$ "
        )
    )
    val terminalOutputs: StateFlow<List<String>> = _terminalOutputs.asStateFlow()
    private var currentDirectory = "/home/ubuntu"

    // --- AI Chatbot State ---
    private val _aiMessages = MutableStateFlow<List<Pair<String, Boolean>>>(
        listOf(
            "Hello! I am your AI Cloud Architect and Lab Tutor. You can ask me any questions about AWS EC2, S3, Security Groups, EBS, Linux, or database configurations!" to false
        )
    )
    val aiMessages: StateFlow<List<Pair<String, Boolean>>> = _aiMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // --- Storage Stats ---
    val ebsLimitKb = 8388608L // 8 GB simulated EBS limit
    val s3LimitKb = -1L // Infinite S3 capacity

    val storageStats = files.combine(_currentUser) { fileList, user ->
        val ebsUsed = fileList.filter { it.storageType == "EBS" }.sumOf { it.fileSizeKb }
        val s3Used = fileList.filter { it.storageType == "S3" }.sumOf { it.fileSizeKb }
        Triple(ebsUsed, s3Used, fileList.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Triple(0L, 0L, 0))

    // --- Authentication actions ---
    fun login(username: String, passwordRaw: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loginError.value = null
            if (username.isBlank() || passwordRaw.isBlank()) {
                _loginError.value = "Username and password cannot be empty"
                return@launch
            }
            val user = repository.authenticateUser(username.trim(), passwordRaw)
            if (user != null) {
                _currentUser.value = user
                onSuccess()
            } else {
                _loginError.value = "Invalid username or password"
            }
        }
    }

    fun register(username: String, passwordRaw: String, fullName: String, role: String) {
        viewModelScope.launch {
            _registrationError.value = null
            _registrationSuccess.value = false
            if (username.isBlank() || passwordRaw.isBlank() || fullName.isBlank()) {
                _registrationError.value = "All fields are required"
                return@launch
            }
            val user = repository.registerUser(username.trim(), passwordRaw, fullName.trim(), role)
            if (user != null) {
                _registrationSuccess.value = true
            } else {
                _registrationError.value = "Username already exists"
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user != null) {
                repository.logActivity(user.id, user.username, "Logout", "Logged out from the learning session")
            }
            _currentUser.value = null
            _loginError.value = null
            _registrationSuccess.value = false
            onSuccess()
        }
    }

    fun clearAuthStates() {
        _loginError.value = null
        _registrationError.value = null
        _registrationSuccess.value = false
    }

    // --- File operations ---
    fun uploadFile(name: String, type: String, sizeKb: Long, storageType: String, content: String = "") {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            
            // Check EBS limits if target is EBS
            if (storageType == "EBS") {
                val ebsUsed = storageStats.value.first
                if (ebsUsed + sizeKb > ebsLimitKb) {
                    repository.logActivity(user.id, user.username, "Upload Failed", "EBS volume storage quota exceeded for $name")
                    return@launch
                }
            }

            repository.addFile(
                userId = user.id,
                username = user.username,
                name = name,
                fileType = type,
                fileSizeKb = sizeKb,
                storageType = storageType,
                content = content
            )
        }
    }

    fun renameFile(fileId: Int, newName: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            repository.renameFile(fileId, newName, user.id, user.username)
        }
    }

    fun deleteFile(fileId: Int) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            repository.deleteFile(fileId, user.id, user.username)
        }
    }

    // --- Virtual Machine and Firewall rules ---
    fun setVmState(isRunning: Boolean) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            _isVmRunning.value = isRunning
            val action = if (isRunning) "Start VM" else "Stop VM"
            repository.logActivity(user.id, user.username, action, "Modified EC2 virtual instance state to $action")
        }
    }

    fun toggleSecurityRule(ruleId: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val updated = _securityRules.value.map { rule ->
                if (rule.id == ruleId) {
                    val nextVal = !rule.isEnabled
                    repository.logActivity(
                        user.id,
                        user.username,
                        "Firewall Change",
                        "Modified Security Group inbound rule: ${rule.name} ${if (nextVal) "ENABLED" to "Port " + rule.port else "DISABLED"}"
                    )
                    rule.copy(isEnabled = nextVal)
                } else rule
            }
            _securityRules.value = updated
        }
    }

    // --- Interactive Command-Line Simulation ---
    fun executeCliCommand(commandInput: String) {
        val trimmed = commandInput.trim()
        if (trimmed.isEmpty()) return

        val user = _currentUser.value
        viewModelScope.launch {
            if (user != null) {
                repository.logActivity(user.id, user.username, "CLI Command", "Executed shell command: $trimmed")
            }
        }

        val prompt = "ubuntu@ec2-$publicIp:${getShortPath(currentDirectory)}$ "
        val outputs = _terminalOutputs.value.toMutableList()
        outputs.add(prompt + trimmed)

        val parts = trimmed.split("\\s+".toRegex())
        val command = parts[0].lowercase()
        val args = parts.drop(1)

        if (!_isVmRunning.value) {
            outputs.add("bash: connect: Connection refused (VM is Stopped. Start instance first!)")
            outputs.add("ubuntu@ec2-$publicIp:~$ ")
            _terminalOutputs.value = outputs
            return
        }

        // Check if SSH port 22 is disabled in Security Group
        val sshEnabled = _securityRules.value.firstOrNull { it.id == "rule_ssh" }?.isEnabled == true
        if (!sshEnabled) {
            outputs.add("ssh_exchange_identification: read: Connection reset by peer (SSH Port 22 is closed in Security Groups!)")
            outputs.add("ubuntu@ec2-$publicIp:~$ ")
            _terminalOutputs.value = outputs
            return
        }

        when (command) {
            "help" -> {
                outputs.add("--- EDUCATIONAL LINUX LAB SHELL ---")
                outputs.add("The following commands are simulated to demonstrate Cloud Infrastructure operations:")
                outputs.add("  ls               : List files in current simulated directory.")
                outputs.add("  cd [dir]         : Change directory (e.g., cd /var/www/html or cd /home/ubuntu).")
                outputs.add("  pwd              : Print working directory.")
                outputs.add("  mkdir [dir]      : Create a directory.")
                outputs.add("  df -h            : Display storage volume space.")
                outputs.add("  cat [file]       : Preview simulated contents of a text file.")
                outputs.add("  sudo systemctl status nginx : View server Nginx running status.")
                outputs.add("  aws s3 ls        : CLI command to list Amazon S3 bucket contents.")
                outputs.add("  aws s3 mb s3://[name] : Create an S3 Bucket object container.")
                outputs.add("  clear            : Clear the terminal screen.")
            }
            "clear" -> {
                outputs.clear()
            }
            "pwd" -> {
                outputs.add(currentDirectory)
            }
            "ls" -> {
                if (currentDirectory == "/home/ubuntu") {
                    outputs.add("drwxr-xr-x  2 ubuntu ubuntu  4096 Jul 10 02:50 downloads")
                    outputs.add("-rw-r--r--  1 ubuntu ubuntu  2450 Jul 10 02:50 aws_storage_guide.pdf")
                } else if (currentDirectory == "/var/www/html") {
                    outputs.add("-rw-r--r--  1 nginx  nginx      4 Jul 10 02:50 index.html")
                    outputs.add("-rw-r--r--  1 nginx  nginx     12 Jul 10 02:50 nginx_config.conf")
                } else {
                    outputs.add("total 0")
                }
            }
            "cd" -> {
                if (args.isEmpty()) {
                    currentDirectory = "/home/ubuntu"
                } else {
                    val target = args[0]
                    when (target) {
                        "/var/www/html" -> currentDirectory = "/var/www/html"
                        "/home/ubuntu" -> currentDirectory = "/home/ubuntu"
                        "~" -> currentDirectory = "/home/ubuntu"
                        ".." -> {
                            if (currentDirectory == "/var/www/html") currentDirectory = "/var"
                            else if (currentDirectory == "/var") currentDirectory = "/"
                            else if (currentDirectory == "/home/ubuntu") currentDirectory = "/home"
                            else if (currentDirectory == "/home") currentDirectory = "/"
                        }
                        else -> outputs.add("cd: no such file or directory: $target (Try /var/www/html or /home/ubuntu)")
                    }
                }
            }
            "mkdir" -> {
                if (args.isEmpty()) {
                    outputs.add("mkdir: missing operand")
                } else {
                    outputs.add("Created directory: ${args[0]} (Simulated on EBS partition)")
                }
            }
            "df", "df -h" -> {
                val ebsUsedMb = (storageStats.value.first / 1024f).toInt()
                val ebsLimitMb = (ebsLimitKb / 1024f).toInt()
                val ebsFreeMb = ebsLimitMb - ebsUsedMb
                outputs.add("Filesystem      Size  Used Avail Use% Mounted on")
                outputs.add("/dev/xvda1       8.0G  2.4G  5.6G  30% /")
                outputs.add("/dev/xvdf        8.0G  ${ebsUsedMb}M  ${ebsFreeMb}M  ${(ebsUsedMb * 100) / ebsLimitMb}% /mnt/ebs_volume")
                outputs.add("tmpfs           488M     0  488M   0% /dev/shm")
            }
            "cat" -> {
                if (args.isEmpty()) {
                    outputs.add("cat: missing operand")
                } else {
                    val fileTarget = args[0]
                    val matchedFile = files.value.firstOrNull { it.name.lowercase() == fileTarget.lowercase() }
                    if (matchedFile != null) {
                        outputs.add(matchedFile.simulatedContent.ifEmpty { "[Binary or PDF Content Preview Blocked in terminal]" })
                    } else {
                        outputs.add("cat: $fileTarget: No such file or directory (Try 'index.html' or 'nginx_config.conf' while in /var/www/html)")
                    }
                }
            }
            "sudo" -> {
                if (args.size >= 3 && args[0] == "systemctl" && args[1] == "status" && args[2] == "nginx") {
                    val nginxEnabled = _securityRules.value.firstOrNull { it.id == "rule_http" }?.isEnabled == true
                    outputs.add("● nginx.service - A high performance web server and a reverse proxy server")
                    outputs.add("     Loaded: loaded (/lib/systemd/system/nginx.service; enabled; vendor preset: enabled)")
                    outputs.add("     Active: ${if (nginxEnabled) "active (running)" else "inactive (dead) due to Port 80 rule blocked"}")
                    outputs.add("     Main PID: 1245 (nginx)")
                    outputs.add("     Tasks: 2 (limit: 1158)")
                    outputs.add("     Memory: 5.6M")
                } else if (args.size >= 3 && args[0] == "systemctl" && (args[1] == "restart" || args[1] == "start") && args[2] == "nginx") {
                    outputs.add("Restarting Nginx service... [OK]")
                } else {
                    outputs.add("sudo: instruction permitted but only 'sudo systemctl status nginx' is active in this lab.")
                }
            }
            "aws" -> {
                if (args.size >= 2 && args[0] == "s3" && args[1] == "ls") {
                    outputs.add("--- Amazon S3 Bucket Objects (Querying API) ---")
                    val s3Files = files.value.filter { it.storageType == "S3" }
                    if (s3Files.isEmpty()) {
                        outputs.add("(S3 bucket contains no files yet. Create or upload some!)")
                    } else {
                        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        for (f in s3Files) {
                            outputs.add("${sdf.format(Date(f.uploadDate))}   ${f.fileSizeKb * 1024} bytes   s3://cloud-lab-bucket/${f.name}")
                        }
                    }
                } else if (args.size >= 3 && args[0] == "s3" && args[1] == "mb" && args[2].startsWith("s3://")) {
                    outputs.add("make_bucket: ${args[2]} completed successfully.")
                } else {
                    outputs.add("aws: Command parsed successfully. Try 'aws s3 ls'")
                }
            }
            else -> {
                outputs.add("bash: $command: command not found (Type 'help' to see list of simulated commands)")
            }
        }

        outputs.add("ubuntu@ec2-$publicIp:${getShortPath(currentDirectory)}$ ")
        _terminalOutputs.value = outputs
    }

    private fun getShortPath(path: String): String {
        return if (path == "/home/ubuntu") "~" else path
    }

    // --- AI Chatbot Tutoring actions ---
    fun sendAiMessage(message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return

        val messageList = _aiMessages.value.toMutableList()
        messageList.add(trimmed to true)
        _aiMessages.value = messageList

        _isAiLoading.value = true
        viewModelScope.launch {
            val tutorResponse = geminiService.getTutorResponse(trimmed)
            val updatedList = _aiMessages.value.toMutableList()
            updatedList.add(tutorResponse to false)
            _aiMessages.value = updatedList
            _isAiLoading.value = false
        }
    }

    fun submitQuizScore(score: Int, total: Int = 20) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            repository.saveQuizScore(user.id, user.username, score, total)
        }
    }

    fun deleteStudentUser(studentId: Int) {
        viewModelScope.launch {
            val admin = _currentUser.value ?: return@launch
            if (admin.role == "ADMIN") {
                repository.deleteUser(studentId, admin.id, admin.username)
            }
        }
    }
}
