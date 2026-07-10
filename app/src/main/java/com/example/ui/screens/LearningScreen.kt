package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LessonTopic(
    val title: String,
    val category: String,
    val summary: String,
    val diagramAscii: String,
    val detailedExplanation: String,
    val realWorldExample: String,
    val advantages: List<String>,
    val limitations: List<String>
)

@Composable
fun LearningScreen() {
    val topics = remember { getEducationalLessons() }
    var selectedTopicIndex by remember { mutableStateOf(0) }
    val currentTopic = topics[selectedTopicIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("learning_screen")
    ) {
        // Topic Selector horizontal bar
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(topics) { index, topic ->
                val selected = selectedTopicIndex == index
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        )
                        .border(
                            1.dp,
                            if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedTopicIndex = index }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = topic.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Active Lesson Detail Panel
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Article Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Topic Category: ${currentTopic.category}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = currentTopic.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Simple Explanation
            item {
                LessonCard(title = "Core Explanation") {
                    Text(
                        text = currentTopic.detailedExplanation,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Architectural Illustration / Diagram
            item {
                LessonCard(title = "Architectural Diagram / Layout") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = currentTopic.diagramAscii,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Real World Analogy/Example
            item {
                LessonCard(title = "Real-World Industrial Example") {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = "Analogy",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentTopic.realWorldExample,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Pros and Cons Splitted
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Advantages Card
                    Card(
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Advantages",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32) // Soft Green
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            currentTopic.advantages.forEach { adv ->
                                Text(
                                    text = "• $adv",
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                    }

                    // Limitations Card
                    Card(
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Limitations",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            currentTopic.limitations.forEach { limit ->
                                Text(
                                    text = "• $limit",
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(bottom = 4.dp)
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
fun LessonCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            content()
        }
    }
}

fun getEducationalLessons(): List<LessonTopic> {
    return listOf(
        LessonTopic(
            title = "1. Cloud Computing",
            category = "Foundations",
            summary = "On-demand delivery of IT resources over the Internet with pay-as-you-go pricing.",
            diagramAscii = """
  +------------------[ Internet Cloud ]-------------------+
  |   Compute Servers   Storage buckets   Databases       |
  +-------------------------------------------------------+
        ^                      ^                     ^
        |                      |                     |
  [ Student Mobile ]    [ Dev Laptop ]        [ IoT Devices ]
            """.trimIndent(),
            detailedExplanation = "Instead of buying, owning, and maintaining physical servers, Cloud Computing allows students to lease server capacity, file storage, and active routing networks on-demand. Resources are managed dynamically from central massive data centers operated by providers like Amazon AWS.",
            realWorldExample = "Netflix streams petabytes of video data globally using Amazon Web Services. They spin up thousands of virtual machines dynamically based on peak streaming hours without owning single server facilities.",
            advantages = listOf("No hardware maintenance", "Global high-availability", "Pay only for active usage"),
            limitations = listOf("Requires Internet connection", "Data transfer costs", "Shared hosting vulnerabilities")
        ),
        LessonTopic(
            title = "2. What is AWS?",
            category = "Infrastructure",
            summary = "Amazon Web Services: The world's most comprehensive and adopted cloud suite.",
            diagramAscii = """
  +--------------------[ AWS Global ]--------------------+
  |  +--[ Regions ]--+  +--[ Availability Zones (AZ) ]--+ |
  |  |  us-east-1    |  |  us-east-1a   us-east-1b      | |
  |  +---------------+  +-------------------------------+ |
  |      EC2 Virtual Compute       S3 Object Stores       |
  +-------------------------------------------------------+
            """.trimIndent(),
            detailedExplanation = "AWS is a secure cloud service provider delivering scalable compute capacity, storage buckets, custom analytics pipelines, and secure user administration. AWS divides physical hardware into distinct global Regions (geographical areas) and Availability Zones (fault-tolerant data centers).",
            realWorldExample = "Airbnb hosts its entire global property catalog, dynamic reservation database, and customer photo storage strictly on AWS regional instances.",
            advantages = listOf("Broadest service variety", "Enterprise-grade safety", "Huge documentation support"),
            limitations = listOf("Complex cost calculations", "Vendor lock-in risk", "Difficult learning curve")
        ),
        LessonTopic(
            title = "3. Amazon EC2",
            category = "Compute",
            summary = "Elastic Compute Cloud: Secure, resizable virtual servers in the cloud.",
            diagramAscii = """
  +-------------------[ AWS Physical Host ]-----------------+
  |  +------------------[ Hypervisor (Xen/Nitro) ]-------+  |
  |  |  +-------------+   +-------------+  +-----------+ |  |
  |  |  | EC2 VM 1    |   | EC2 VM 2    |  | EC2 VM 3  | |  |
  |  |  | (t2.micro)  |   | (m5.large)  |  | (c5.xlarge| |  |
  |  |  +-------------+   +-------------+  +-----------+ |  |
  |  +---------------------------------------------------+  |
  +---------------------------------------------------------+
            """.trimIndent(),
            detailedExplanation = "EC2 provides on-demand virtual compute hardware. Students can launch virtual servers (known as 'instances'), choose their OS (e.g., Ubuntu, Linux AMI, Windows), attach specific storage (EBS), and secure them using virtual firewalls known as Security Groups.",
            realWorldExample = "A computer engineering student launches a single Free Tier t2.micro instance of Ubuntu 22.04 on AWS, deploys a Flask server inside it, and points a web link to its Public IP address.",
            advantages = listOf("Instances load in seconds", "Resize CPU & RAM easily", "Full administrator root shell access"),
            limitations = listOf("Student is responsible for OS updates", "Improper settings expose root access", "Stopped VMs still charge for storage")
        ),
        LessonTopic(
            title = "4. Virtualization",
            category = "Architecture",
            summary = "The technology behind partitioning a single physical host into multiple virtual guests.",
            diagramAscii = """
  +---------------------------------------------------+
  | Virtual Machine Guest OS | Virtual Machine Guest OS|
  +---------------------------------------------------+
  |      Hypervisor Virtualization layer (Type 1/2)   |
  +---------------------------------------------------+
  |      Physical Hardware (CPU, RAM, Hard Drives)     |
  +---------------------------------------------------+
            """.trimIndent(),
            detailedExplanation = "Virtualization uses special software called a Hypervisor to isolate physical compute hardware. Type-1 Hypervisors run directly on bare metal (e.g., AWS Nitro), whereas Type-2 Hypervisors run on top of an host OS (e.g., VirtualBox). This allows multiple isolated OS layers to run safely on the same rack.",
            realWorldExample = "A physical rack server with 128 cores in AWS is divided into 64 separate Free-Tier t2.micro instances with 2 cores each, rented to 64 independent computer science students.",
            advantages = listOf("High server density", "Isolated developer spaces", "Instant snapshot backups"),
            limitations = listOf("Slight performance overhead", "Single hardware crash halts all hosted VMs", "Resource contention issues")
        ),
        LessonTopic(
            title = "5. Elastic Block Store",
            category = "Storage (Block)",
            summary = "EBS: Virtual block storage disks designed to be attached to single EC2 instances.",
            diagramAscii = """
  +-----------------[ EC2 Instance VM ]-----------------+
  |  Operating System (Ubuntu) ----> Files (/var/www)   |
  +-----------------------^-----------------------------+
                          | (Mount block drive link)
  +-----------------------v-----------------------------+
  |  Amazon EBS Virtual Disk Volume (/dev/xvdf partition)|
  +-----------------------------------------------------+
            """.trimIndent(),
            detailedExplanation = "Amazon EBS provides block-level storage volumes for use with EC2. Think of EBS as a virtual hard drive. EBS volumes are highly available, reliable, and can be easily formatted with standard Linux file systems (e.g., ext4) to run OS files, custom code, and databases.",
            realWorldExample = "An EC2 server running a relational SQLite database stores its primary database files on a 10 GB general purpose gp3 EBS volume attached directly to the host instance.",
            advantages = listOf("Persists when VM is stopped", "Sub-millisecond latency", "Snapshot backup options"),
            limitations = listOf("Attached to single VM at a time", "Finite capacity (must expand manually)", "Paying for provisioned size, not used size")
        ),
        LessonTopic(
            title = "6. Amazon S3",
            category = "Storage (Object)",
            summary = "Simple Storage Service: Scalable object storage accessed globally via APIs.",
            diagramAscii = """
  [ Student App ] --( API HTTP POST )--> s3://my-bucket/lab_photo.png
  
  +------------------------[ Amazon S3 ]-------------------------+
  |  Bucket: cloud-lab-bucket                                   |
  |  +--------------------------------------------------------+ |
  |  | Metadata: {type: PNG, owner: StudentVasudha}           | |
  |  | Object Key: /lab_photo.png                             | |
  |  | Real Binary: [ 1010101111000... ]                      | |
  |  +--------------------------------------------------------+ |
  +-------------------------------------------------------------+
            """.trimIndent(),
            detailedExplanation = "S3 is object storage. Unlike traditional block or file systems, S3 stores files as 'objects' in folders called 'buckets'. Each object contains the file data, a unique string key, and metadata properties. Files are uploaded and fetched using HTTP REST API endpoints directly.",
            realWorldExample = "A web app stores user profile photos in an S3 Bucket. The user uploads from their phone, S3 returns a unique URL (e.g. s3.amazonaws.com/profile.jpg), and the app renders it directly in the browser.",
            advantages = listOf("Virtually infinite capacity", "Guarantees 99.999999999% durability", "Directly hosts static websites"),
            limitations = listOf("Not suitable for databases (higher latency)", "Cannot install OS files inside S3", "Data transfer fees can spike quickly")
        ),
        LessonTopic(
            title = "7. Service Models",
            category = "Taxonomy",
            summary = "IaaS, PaaS, SaaS: The divisions of cloud service responsibility.",
            diagramAscii = """
  +-------------------------------------------------------+
  | SaaS  | Applications (Gmail, Microsoft 365)           | [User managed]
  +-------+-----------------------------------------------+
  | PaaS  | Runtimes, DBs (Heroku, AWS Elastic Beanstalk) | [User config]
  +-------+-----------------------------------------------+
  | IaaS  | OS, VMs, Virtual Networks (AWS EC2, S3)       | [Full root]
  +-------------------------------------------------------+
            """.trimIndent(),
            detailedExplanation = "Cloud service structures fall into three categories: \n*   **IaaS (Infrastructure as a Service):** You manage OS, files, code. Provider manages hardware (EC2).\n*   **PaaS (Platform as a Service):** You manage code. Provider handles OS/scaling (Beanstalk).\n*   **SaaS (Software as a Service):** Fully ready application (Gmail, OneDrive).",
            realWorldExample = "Hosting a website on EC2 (IaaS) requires you to install Nginx, write Flask code, and patch Ubuntu. Hosting on AWS Amplify (PaaS) only requires pushing code to GitHub.",
            advantages = listOf("Clear separation of duties", "Scale developer workloads", "Flexible control options"),
            limitations = listOf("IaaS is time-consuming to secure", "PaaS has restricted configurations", "SaaS lacks codebase customization")
        ),
        LessonTopic(
            title = "8. Security Groups",
            category = "Security",
            summary = "Instance-level virtual firewalls controlling inbound and outbound traffic.",
            diagramAscii = """
  [ Inbound Traffic ] ----> [ Port 80 (HTTP) Allowed? YES ] ----> [ Nginx Webserver ]
  [ Inbound Traffic ] ----> [ Port 3306 (MySQL) Blocked? NO] -x- [ Database port ]
  
  +-----------------------[ Security Group Rules ]-------------------------+
  | Protocol: TCP | Port: 22  | Source: 104.12.8.21/32 (My IP) -> Allow    |
  | Protocol: TCP | Port: 80  | Source: 0.0.0.0/0 (Anywhere)   -> Allow    |
  +------------------------------------------------------------------------+
            """.trimIndent(),
            detailedExplanation = "Security Groups act as a stateful virtual firewall for your EC2 instances. You configure Inbound Rules to control what traffic is permitted to reach your VM (based on IP address, Port range, and Protocol). All un-explicitly allowed traffic is blocked by default.",
            realWorldExample = "A developer configures their EC2 Security Group to allow inbound traffic on Port 80 (HTTP) from anywhere (0.0.0.0/0) so people can visit their website, but restricts Port 22 (SSH) to only their home office IP.",
            advantages = listOf("Stateful filtering", "Instant global firewall updates", "Decoupled from OS software"),
            limitations = listOf("Can misconfigure and lock yourself out", "Only filters at IP/port layers", "Limit to number of active rules")
        ),
        LessonTopic(
            title = "9. IAM Users & Roles",
            category = "Security",
            summary = "Identity and Access Management: Access control and permissions for AWS users and machines.",
            diagramAscii = """
  [ EC2 Instance VM ] --( Assumes IAM Role )--> [ Policy: Allow S3 Read/Write ]
                                                        |
                                                        v
                                             [ Read S3 Bucket Data ]
            """.trimIndent(),
            detailedExplanation = "IAM enables secure administration of AWS services. You can create IAM Users with unique passwords, or assign temporary permission tokens called IAM Roles to virtual instances (like EC2) so they can access S3 buckets without hardcoding cleartext API keys.",
            realWorldExample = "Instead of writing AWS_SECRET_KEY inside their Flask code, a developer associates an IAM Role with 'AmazonS3FullAccess' directly to their EC2 instance, allowing Python to read files securely.",
            advantages = listOf("No hardcoded keys in git", "Granular user permissions", "Multi-Factor authentication"),
            limitations = listOf("Very steep configurations", "Can block critical app links", "Policy errors are hard to debug")
        ),
        LessonTopic(
            title = "10. Linux on EC2",
            category = "Operations",
            summary = "The terminal commands required to run and manage applications on AWS servers.",
            diagramAscii = """
  ubuntu@ec2-54-210-12-89:~$ sudo apt update && sudo apt install nginx -y
  [sudo] password for ubuntu: ...
  [INFO] Installing high-performance reverse proxy web server.
  [INFO] Serving /var/www/html index file on Port 80.
            """.trimIndent(),
            detailedExplanation = "Most cloud instances run Linux. Developers must master basic SSH terminal actions to connect, update software packages, inspect storage boundaries (`df -h`), run custom backend servers, and view log details (`tail -f /var/log/nginx/error.log`).",
            realWorldExample = "A student SSHs into Ubuntu on AWS using `ssh -i lab_key.pem ubuntu@54.210.12.89`, navigates to Nginx directories via `cd /var/www/html`, and changes web permissions using `chmod`.",
            advantages = listOf("Extremely lightweight", "Fully scriptable and automatable", "Secure remote encryption standard"),
            limitations = listOf("No visual desktop UI", "Accidental commands like 'rm -rf' can delete everything", "Requires terminal experience")
        )
    )
}
