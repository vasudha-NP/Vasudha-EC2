package com.example.service

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(val text: String)

@JsonClass(generateAdapter = true)
data class GeminiContent(val parts: List<GeminiPart>)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(val content: GeminiContent)

@JsonClass(generateAdapter = true)
data class GeminiResponse(val candidates: List<GeminiCandidate>)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)
}

class GeminiService {
    private val systemInstructionText = """
        You are an expert AWS Cloud Architect, Full-Stack Developer, and Computer Engineering Educator.
        You are acting as the AI Lab Tutor for the 'Cloud Storage Learning Platform' application.
        Provide accurate, educational, clear, and highly encouraging responses to students' questions about:
        1. Amazon EC2, Ubuntu instances, Nginx, Gunicorn, Flask.
        2. Virtualization, Hypervisors, Virtual Machines, EBS vs S3.
        3. Cloud computing service models (IaaS, PaaS, SaaS) and deployment models.
        4. Security Groups, firewall rules, and IAM Roles.
        5. Common Linux commands on EC2 (chmod, ssh, ls, systemctl, etc.).
        Keep your tone supportive, authoritative yet simple, and format responses with clear bullet points, brief code snippets, or commands where applicable.
    """.trimIndent()

    suspend fun getTutorResponse(userMessage: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Check if API key is missing or a placeholder
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey.startsWith("PLACEHOLDER")) {
            return@withContext getOfflineResponse(userMessage)
        }

        try {
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = userMessage)))
                ),
                systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemInstructionText)))
            )
            val response = GeminiClient.api.generateContent(apiKey, request)
            response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "I apologize, but I could not formulate a response at this moment. Let's try again!"
        } catch (e: Exception) {
            e.printStackTrace()
            // If API call fails (network issue or quota exceeded), fall back to offline database
            "I am currently operating in [Laboratory Local Offline Mode] due to network status. Let me assist you with standard cloud topics:\n\n${getOfflineResponse(userMessage)}"
        }
    }

    private fun getOfflineResponse(query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("s3") && q.contains("ebs") || q.contains("difference") && q.contains("storage") -> {
                """
                **Local Lab Tutor Note: S3 vs EBS Storage**
                
                *   **Amazon S3 (Simple Storage Service):** 
                    *   *Type:* Object Storage.
                    *   *Use Case:* Storing static assets (images, backup zip files, academic PDFs).
                    *   *Scale:* Globally accessible, infinitely scalable, accessed via HTTP/HTTPS/API.
                    *   *Analogy:* Dropbox or Google Drive.
                *   **Amazon EBS (Elastic Block Store):**
                    *   *Type:* Block Storage.
                    *   *Use Case:* Virtual hard drive attached directly to your EC2 instance. Runs the OS, file system, database.
                    *   *Scale:* Scalable up to specific sizes, attached to a single instance via virtual hardware connector.
                    *   *Analogy:* A USB external SSD plugged into your computer.
                """.trimIndent()
            }
            q.contains("ec2") || q.contains("ubuntu") || q.contains("instance") -> {
                """
                **Local Lab Tutor Note: Amazon EC2 (Elastic Compute Cloud)**
                
                *   **What it is:** A secure, resizable compute capacity (Virtual Machine) in the AWS cloud.
                *   **Ubuntu 22.04:** A popular Linux distribution used as the base Operating System for cloud web applications.
                *   **t2.micro:** A burstable General Purpose instance type offering 1 vCPU and 1 GB Memory, covered in the AWS Free Tier.
                *   **Nginx + Gunicorn + Flask:**
                    *   *Flask:* The Python app backend that processes logic.
                    *   *Gunicorn:* The WSGI server that communicates between Flask and Nginx.
                    *   *Nginx:* The reverse-proxy web server that listens on port 80 and handles static content.
                """.trimIndent()
            }
            q.contains("virtualization") || q.contains("hypervisor") || q.contains("vm") -> {
                """
                **Local Lab Tutor Note: Virtualization & Hypervisors**
                
                *   **Virtualization:** The technology that lets you create multiple virtual environments (VMs) on a single physical machine.
                *   **Hypervisor:** The software that creates, manages, and allocates physical CPU, memory, and storage to VMs.
                    *   *Type 1 (Bare-metal):* Runs directly on physical hardware (e.g., VMware ESXi, AWS Nitro).
                    *   *Type 2 (Hosted):* Runs on top of an existing OS (e.g., VirtualBox).
                *   **Benefit:** Enables high server density, efficiency, isolation, and quick backups/migration.
                """.trimIndent()
            }
            q.contains("security group") || q.contains("firewall") || q.contains("port") -> {
                """
                **Local Lab Tutor Note: Security Groups**
                
                *   **Definition:** An instance-level virtual firewall that controls inbound and outbound traffic.
                *   **Rules:** By default, all outbound traffic is allowed, and all inbound traffic is blocked.
                *   **Common Ports to Open:**
                    *   **Port 22 (SSH):** To connect and run terminal commands on your server.
                    *   **Port 80 (HTTP):** To serve web pages to public browsers.
                    *   **Port 443 (HTTPS):** To serve encrypted, secure web traffic.
                """.trimIndent()
            }
            q.contains("linux") || q.contains("command") || q.contains("terminal") -> {
                """
                **Local Lab Tutor Note: Essential EC2 Linux Commands**
                
                *   `ls -la` : List all files in the current folder with detailed properties.
                *   `df -h` : Display disk storage space usage in human-readable gigabytes.
                *   `sudo systemctl restart nginx` : Restart the Nginx web server.
                *   `chmod 400 key.pem` : Change file permissions so only you can read your private SSH key.
                *   `ssh -i key.pem ubuntu@public-ip` : Securely log in to your EC2 virtual instance.
                """.trimIndent()
            }
            else -> {
                """
                **Welcome to the AWS Cloud Lab Tutor!**
                
                I can explain many Cloud concepts. Try asking me:
                *   "What is the difference between S3 and EBS?"
                *   "Explain Security Groups and Ports"
                *   "What is Virtualization and Hypervisors?"
                *   "What Linux commands are used on EC2?"
                *   "Explain the EC2 Nginx and Flask architecture"
                
                *(Note: Set your GEMINI_API_KEY in the AI Studio Secrets panel for live-generated custom architectural tutoring!)*
                """.trimIndent()
            }
        }
    }
}
