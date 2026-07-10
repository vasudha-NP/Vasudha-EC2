package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Question(
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

@Composable
fun QuizScreen(viewModel: MainViewModel) {
    val quizScores by viewModel.quizScores.collectAsState()
    val allQuestions = remember { getCloudQuestions() }

    var isQuizActive by remember { mutableStateOf(false) }
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var showExplanation by remember { mutableStateOf(false) }
    var showResults by remember { mutableStateOf(false) }

    // Shuffled list of questions of size 20
    var activeQuestions by remember { mutableStateOf<List<Question>>(emptyList()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quiz_screen")
    ) {
        if (!isQuizActive && !showResults) {
            // Quiz Start and History Panel
            QuizStartScreen(
                scoresHistory = quizScores,
                onStartQuiz = {
                    activeQuestions = allQuestions.shuffled().take(20)
                    isQuizActive = true
                    currentQuestionIndex = 0
                    score = 0
                    selectedOptionIndex = null
                    showExplanation = false
                    showResults = false
                }
            )
        } else if (isQuizActive && activeQuestions.isNotEmpty()) {
            // Active Quiz Question Interface
            val q = activeQuestions[currentQuestionIndex]
            ActiveQuizScreen(
                question = q,
                questionNumber = currentQuestionIndex + 1,
                totalQuestions = activeQuestions.size,
                selectedOption = selectedOptionIndex,
                isAnswered = showExplanation,
                onOptionSelect = { optionIndex ->
                    if (!showExplanation) {
                        selectedOptionIndex = optionIndex
                    }
                },
                onSubmitAnswer = {
                    if (selectedOptionIndex != null) {
                        if (selectedOptionIndex == q.correctIndex) {
                            score++
                        }
                        showExplanation = true
                    }
                },
                onNextQuestion = {
                    if (currentQuestionIndex + 1 < activeQuestions.size) {
                        currentQuestionIndex++
                        selectedOptionIndex = null
                        showExplanation = false
                    } else {
                        // Save score to Room
                        viewModel.submitQuizScore(score, activeQuestions.size)
                        isQuizActive = false
                        showResults = true
                    }
                }
            )
        } else if (showResults) {
            // Quiz Completed Results Screen
            QuizResultsScreen(
                score = score,
                total = activeQuestions.size,
                onRestart = {
                    showResults = false
                    isQuizActive = false
                }
            )
        }
    }
}

@Composable
fun QuizStartScreen(
    scoresHistory: List<com.example.data.QuizScore>,
    onStartQuiz: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Intro Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = "Quiz Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Cloud Architecture Examination",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Test your skills in Virtualization, Amazon EC2 server setup, Nginx reverse proxy configs, EBS Volume allocation, and global Amazon S3 pricing models.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onStartQuiz,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_quiz_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Launch 20-MCQ Quiz", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Student Progress / History Title
        item {
            Text(
                text = "My Laboratory Quiz Records",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (scoresHistory.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No recorded scores yet. Start your first exam!",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(scoresHistory) { index, scoreRecord ->
                val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                val formattedTime = sdf.format(Date(scoreRecord.timestamp))
                val percentage = (scoreRecord.score.toFloat() / scoreRecord.totalQuestions * 100).toInt()
                val isPassed = percentage >= 60

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Attempt #${scoresHistory.size - index}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formattedTime,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 12.dp)) {
                                Text(
                                    text = "${scoreRecord.score} / ${scoreRecord.totalQuestions}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPassed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = if (isPassed) "PASSED" else "FAILED",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPassed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isPassed) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    )
                                    .border(
                                        1.dp,
                                        if (isPassed) Color(0xFFA5D6A7) else Color(0xFFEF9A9A),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPassed) Icons.Default.Check else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (isPassed) Color(0xFF2E7D32) else Color.Red,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveQuizScreen(
    question: Question,
    questionNumber: Int,
    totalQuestions: Int,
    selectedOption: Int?,
    isAnswered: Boolean,
    onOptionSelect: (Int) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextQuestion: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Progress Bar
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question $questionNumber of $totalQuestions",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${(questionNumber * 100) / totalQuestions}% Completed",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = questionNumber.toFloat() / totalQuestions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // Question text Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = question.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(20.dp),
                    lineHeight = 22.sp
                )
            }
        }

        // Options listing
        itemsIndexed(question.options) { index, option ->
            val isSelected = selectedOption == index
            val isCorrect = index == question.correctIndex
            val optionBgColor = when {
                isAnswered && isCorrect -> Color(0xFFE8F5E9) // Green highlight for correct
                isAnswered && isSelected && !isCorrect -> Color(0xFFFFEBEE) // Red highlight for selected incorrect
                isSelected -> MaterialTheme.colorScheme.primaryContainer // Selected before submit
                else -> MaterialTheme.colorScheme.surface
            }

            val optionBorderColor = when {
                isAnswered && isCorrect -> Color(0xFF2E7D32)
                isAnswered && isSelected && !isCorrect -> Color.Red
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            }

            val optionTextColor = when {
                isAnswered && isCorrect -> Color(0xFF2E7D32)
                isAnswered && isSelected && !isCorrect -> Color.Red
                isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(optionBgColor)
                    .border(1.dp, optionBorderColor, RoundedCornerShape(16.dp))
                    .clickable { onOptionSelect(index) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Alphabet letter
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ('A' + index).toString(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = option,
                    fontSize = 14.sp,
                    color = optionTextColor,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )

                // Status Icon indicator after answering
                if (isAnswered) {
                    if (isCorrect) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Correct",
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(20.dp)
                        )
                    } else if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Incorrect",
                            tint = Color.Red,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Explanation and Next button Area
        item {
            Column {
                AnimatedVisibility(visible = isAnswered) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            Icon(
                                imageVector = Icons.Default.HelpOutline,
                                contentDescription = "Explain",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Tutor Explanation:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = question.explanation,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isAnswered) {
                    Button(
                        onClick = onSubmitAnswer,
                        enabled = selectedOption != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_answer_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Lock In Answer", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("next_question_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text(
                            text = if (questionNumber == totalQuestions) "View Score Summary" else "Next Question",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuizResultsScreen(
    score: Int,
    total: Int,
    onRestart: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val ratio = score.toFloat() / total
            val percent = (ratio * 100).toInt()
            val passed = percent >= 60

            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (passed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(80.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (passed) "Congratulations, Passed!" else "Attempt Completed",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (passed) "You have shown competent understanding of modern AWS Cloud systems."
                else "Study the modules in the 'Lessons' tab and retry the quiz to pass.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(0.8f),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("YOUR SCORE", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "$score / $total",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (passed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "$percent% Correct",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (passed) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (passed) "PASSING GRADE" else "FAILED (<60%)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (passed) Color(0xFF2E7D32) else Color.Red
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("restart_quiz_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Replay, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Return to Quiz Hub", fontWeight = FontWeight.Bold)
            }
        }
    }
}

fun getCloudQuestions(): List<Question> {
    return listOf(
        Question(
            text = "What type of storage is Amazon EBS?",
            options = listOf("Object Storage", "Block Storage", "File Storage", "Archive Storage"),
            correctIndex = 1,
            explanation = "EBS provides block storage volumes. They are raw sector partitions designed to act as physical virtual disks mounted to a single EC2 Instance."
        ),
        Question(
            text = "Which virtual firewall component acts on the EC2 Instance level?",
            options = listOf("Network Access Control List (NACL)", "Security Groups", "IAM Policy", "VPC Router"),
            correctIndex = 1,
            explanation = "Security Groups act directly at the Instance level as a virtual stateful firewall controlling inbound/outbound TCP traffic."
        ),
        Question(
            text = "How does Amazon S3 scale its object storage capacity?",
            options = listOf("Requires manual disk expansion", "Scales up to maximum 100 GB", "Infinite horizontal autoscaling", "Attached via physical hard drive"),
            correctIndex = 2,
            explanation = "Amazon S3 offers globally accessible, virtually infinite horizontal object storage, scaling automatically with API posts."
        ),
        Question(
            text = "What is the standard TCP port for secure shell terminal connections (SSH)?",
            options = listOf("Port 80", "Port 443", "Port 22", "Port 8000"),
            correctIndex = 2,
            explanation = "SSH (Secure Shell) runs on Port 22 by default to permit remote developer CLI terminal controls."
        ),
        Question(
            text = "Which component is responsible for virtualizing hardware resource isolation on host racks?",
            options = "Hypervisor,Operating System,Kernel compiler,Docker Daemon".split(","),
            correctIndex = 0,
            explanation = "A hypervisor (Xen, KVM, Nitro) acts as virtual resource managers partitioning single hardware layers to host isolated VMs."
        ),
        Question(
            text = "What is the difference between EBS and S3?",
            options = listOf(
                "EBS is object store, S3 is block store",
                "EBS attaches as instance volume disk, S3 is API-accessed global object store",
                "EBS is infinite, S3 has 8 GB boundaries",
                "EBS is accessed via HTTP link, S3 is mounted as raw file system"
            ),
            correctIndex = 1,
            explanation = "EBS is block storage acting as a virtual hard disk attached directly to an EC2. S3 is accessed globally via HTTP APIs."
        ),
        Question(
            text = "What AWS service represents Infrastructure-As-A-Service (IaaS)?",
            options = listOf("Amazon EC2", "AWS Lambda", "AWS Elastic Beanstalk", "Amazon Gmail"),
            correctIndex = 0,
            explanation = "EC2 is a classic IaaS, giving developers full access to virtual computing resources, operating systems, and root shells."
        ),
        Question(
            text = "What is the purpose of Nginx in a Python Flask deployment?",
            options = listOf("Runs python modules", "Acts as dynamic reverse proxy and static asset server on Port 80", "Compiles SQLite database schemas", "Provides local virtual hard disk storage"),
            correctIndex = 1,
            explanation = "Nginx acts as a fast reverse proxy listening on Port 80 to redirect public requests to internal Gunicorn servers."
        ),
        Question(
            text = "In AWS, what controls permissions granted to computing nodes (like EC2) without using API keys?",
            options = listOf("IAM Users", "IAM Roles", "Security Groups", "EBS volume keys"),
            correctIndex = 1,
            explanation = "IAM Roles provide temporary secure permission sets to entities like EC2 nodes, avoiding the need to hardcode API secret keys inside application scripts."
        ),
        Question(
            text = "Which Linux command displays active storage volume partition size and remaining megabytes?",
            options = listOf("ls -lh", "chmod -R", "df -h", "cat /proc/cpuinfo"),
            correctIndex = 2,
            explanation = "`df -h` stands for 'disk free' in human-readable terms, printing partition size and mounts on active volumes."
        ),
        Question(
            text = "Which cloud deployment model uses a combination of on-premises hardware and public cloud services?",
            options = listOf("Public Cloud", "Private Cloud", "Hybrid Cloud", "Community Cloud"),
            correctIndex = 2,
            explanation = "Hybrid cloud deployment integrates both private local hardware nodes and public regional instances for combined workloads."
        ),
        Question(
            text = "What is the t2.micro AWS EC2 instance characteristics?",
            options = listOf("16 vCPUs and 64 GB RAM", "1 vCPU and 1 GB RAM (AWS Free Tier)", "No CPU and infinite S3 space", "100 GB SSD storage attached directly"),
            correctIndex = 1,
            explanation = "The t2.micro is a general-purpose burstable instance offering 1 vCPU and 1 GB RAM, commonly used for educational testing in the Free Tier."
        ),
        Question(
            text = "What port is utilized to serve encrypted, secure web traffic under HTTPS protocol?",
            options = listOf("Port 22", "Port 80", "Port 443", "Port 8080"),
            correctIndex = 2,
            explanation = "HTTPS utilizes Port 443 by default to serve secure SSL encrypted HTTP data to browsers."
        ),
        Question(
            text = "What type of virtualization software runs on top of an existing host Operating System?",
            options = listOf("Type 1 Hypervisor", "Type 2 Hypervisor", "AWS Nitro Core", "Raw kernel bootloader"),
            correctIndex = 1,
            explanation = "Type 2 (Hosted) Hypervisors (like VirtualBox or VMware Workstation) run on top of an operating system. Type 1 runs on raw bare metal."
        ),
        Question(
            text = "What does the 'Elastic' in Elastic Compute Cloud (EC2) mean?",
            options = listOf("Physical hard drive is rubberized", "The CPU expands physically", "Can scale compute capacity up or down dynamically", "Only supports virtual block storage"),
            correctIndex = 2,
            explanation = "Elastic means compute capacity can expand or shrink dynamically according to application requirements and scale thresholds."
        ),
        Question(
            text = "Which file format represents standard system settings for Nginx server virtual blocks?",
            options = listOf(".py", ".conf", ".docx", ".png"),
            correctIndex = 1,
            explanation = "Nginx configuration files use the `.conf` extension to declare routing server blocks, root directories, and proxy rules."
        ),
        Question(
            text = "Which of the following is NOT a supported file type in the S3 module of our app?",
            options = listOf("PDF", "ZIP", "EXE (Executable Program)", "JPG"),
            correctIndex = 2,
            explanation = "The storage modules support academic and typical files (PDF, DOCX, ZIP, JPG, PNG). Executable EXE files are restricted for security guidelines."
        ),
        Question(
            text = "What Gunicorn configuration parameter specifies the number of parallel workers processing request threads?",
            options = listOf("-w [number]", "-p [port]", "-s [socket]", "--daemon-only"),
            correctIndex = 0,
            explanation = "The `-w` (or `--workers`) flag controls how many parallel process workers Gunicorn spawns to manage web traffic threads."
        ),
        Question(
            text = "Which AWS region represents Northern Virginia?",
            options = listOf("us-west-2", "us-east-1", "eu-central-1", "ap-south-1"),
            correctIndex = 1,
            explanation = "The us-east-1 regional identifier represents the massive AWS Northern Virginia data hub center."
        ),
        Question(
            text = "Why do stopped EC2 instances still accumulate billing charges?",
            options = listOf("They are still running background computation", "They continue reservation on public IP keys", "They still occupy EBS block volume spaces", "Stopped VMs do not charge anything"),
            correctIndex = 2,
            explanation = "When you stop a VM, computing resources are freed, but your EBS virtual hard disk partition space remains reserved on physical storage clusters, incurring small persistence charges."
        )
    )
}
