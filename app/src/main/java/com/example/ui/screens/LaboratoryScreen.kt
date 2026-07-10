package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel

@Composable
fun LaboratoryScreen(viewModel: MainViewModel) {
    var selectedLabTab by remember { mutableStateOf(0) } // 0: EC2 Instance, 1: Bash CLI Terminal, 2: Deployment Guide

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("laboratory_screen")
    ) {
        // Tab Row
        TabRow(
            selectedTabIndex = selectedLabTab,
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ) {
            Tab(
                selected = selectedLabTab == 0,
                onClick = { selectedLabTab = 0 },
                text = { Text("EC2 Dashboard", fontSize = 13.sp) }
            )
            Tab(
                selected = selectedLabTab == 1,
                onClick = { selectedLabTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Linux Shell", fontSize = 13.sp)
                    }
                }
            )
            Tab(
                selected = selectedLabTab == 2,
                onClick = { selectedLabTab = 2 },
                text = { Text("Deploy Manual", fontSize = 13.sp) }
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedLabTab) {
                0 -> Ec2DashboardTab(viewModel)
                1 -> LiveTerminalTab(viewModel)
                2 -> DeploymentManualTab()
            }
        }
    }
}

@Composable
fun Ec2DashboardTab(viewModel: MainViewModel) {
    val isRunning by viewModel.isVmRunning.collectAsState()
    val securityRules by viewModel.securityRules.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Virtual VM Machine Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Instance ID: i-0e8a7197b09bf9e",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "AWS EC2 Ubuntu Host",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Power Toggle Button
                    Button(
                        onClick = { viewModel.setVmState(!isRunning) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            contentColor = if (isRunning) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Power Toggle",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isRunning) "Stop VM" else "Start VM", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

                // VM Properties grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Instance State", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isRunning) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    )
                                    .border(
                                        1.dp,
                                        if (isRunning) Color(0xFFA5D6A7) else Color(0xFFEF9A9A),
                                        RoundedCornerShape(50)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isRunning) "RUNNING" else "STOPPED",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRunning) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                        }
                    }

                    Column {
                        Text("Public IP Address", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        Text(
                            text = if (isRunning) viewModel.publicIp else "— (Instance Off)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Column {
                        Text("Instance Class", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        Text(
                            text = viewModel.instanceType,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // Security Groups Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = "Firewall", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Security Group (sg-01bf8a)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Virtual stateful firewall ruling. Inbound rules govern which TCP ports accept outside student connections.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

                // Rules Toggle Items
                securityRules.forEach { rule ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = rule.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Protocol: ${rule.protocol} | Port: ${rule.port} | Source: ${rule.source}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = rule.isEnabled,
                            onCheckedChange = { viewModel.toggleSecurityRule(rule.id) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.testTag("switch_" + rule.id)
                        )
                    }
                }
            }
        }

        // Network Connectivity Simulation Info
        val sshEnabled = securityRules.firstOrNull { it.id == "rule_ssh" }?.isEnabled == true
        val httpEnabled = securityRules.firstOrNull { it.id == "rule_http" }?.isEnabled == true
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Current Laboratory Port Status:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                LaboratoryStatusRow(
                    label = "Secure Shell Connect (SSH on Port 22)",
                    status = if (!isRunning) "Stopped" else if (sshEnabled) "Listening" else "Port Blocked",
                    active = isRunning && sshEnabled
                )
                LaboratoryStatusRow(
                    label = "Web-Server Display (HTTP on Port 80)",
                    status = if (!isRunning) "Stopped" else if (httpEnabled) "Nginx Ready" else "Port Blocked",
                    active = isRunning && httpEnabled
                )
            }
        }
    }
}

@Composable
fun LaboratoryStatusRow(label: String, status: String, active: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(
                    if (active) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                )
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = status,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) Color(0xFF2E7D32) else Color.Red
            )
        }
    }
}

@Composable
fun LiveTerminalTab(viewModel: MainViewModel) {
    val terminalOutputs by viewModel.terminalOutputs.collectAsState()
    var commandText by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()

    // Auto scroll terminal to bottom on new outputs
    LaunchedEffect(terminalOutputs.size) {
        if (terminalOutputs.isNotEmpty()) {
            lazyListState.animateScrollToItem(terminalOutputs.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E)) // True terminal dark
            .padding(12.dp)
    ) {
        // Quick input shell shortcuts row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val shortcuts = listOf("help", "ls", "pwd", "df -h", "cat index.html", "sudo systemctl status nginx", "aws s3 ls", "clear")
            items(shortcuts) { cmd ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF333333))
                        .clickable {
                            if (cmd == "clear") {
                                viewModel.executeCliCommand("clear")
                            } else {
                                commandText = cmd
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cmd,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.Green,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Terminal Log Area
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF121212), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF333333), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            items(terminalOutputs) { output ->
                Text(
                    text = output,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = if (output.startsWith("ubuntu@")) Color.Green
                    else if (output.contains("Error") || output.contains("refused") || output.contains("Blocked")) Color.Red
                    else Color.White,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Command Entry Field
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$ ",
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                color = Color.Green,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 6.dp)
            )

            OutlinedTextField(
                value = commandText,
                onValueChange = { commandText = it },
                placeholder = { Text("Type cloud command...", color = Color.Gray) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_input"),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = Color.White
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Green,
                    unfocusedBorderColor = Color(0xFF333333),
                    cursorColor = Color.Green
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (commandText.isNotBlank()) {
                        viewModel.executeCliCommand(commandText)
                        commandText = ""
                    }
                })
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (commandText.isNotBlank()) {
                        viewModel.executeCliCommand(commandText)
                        commandText = ""
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Green)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun DeploymentManualTab() {
    val steps = remember { getAwsDeploymentSteps() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "AWS EC2 Ubuntu Deployment Protocol",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Follow these official Linux operations to deploy this Flask/Nginx app on a real Amazon Web Services EC2 VPS host.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )
        }

        itemsIndexed(steps) { index, step ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Step ${index + 1}: ${step.title}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Done",
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = step.instructionText,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    // Code snippet block
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E1E))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = step.bashCode,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color.Green,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

data class DeploymentStep(val title: String, val instructionText: String, val bashCode: String)

fun getAwsDeploymentSteps(): List<DeploymentStep> {
    return listOf(
        DeploymentStep(
            title = "Launch and Connection",
            instructionText = "Open AWS Console, launch a t2.micro Ubuntu 22.04 instance, and open Ports 22 and 80. Obtain your private key, restrict its permissions, and securely login via SSH.",
            bashCode = """
# Limit key file reading permission to yourself
chmod 400 laboratory_key.pem

# SSH login to the EC2 Host
ssh -i "laboratory_key.pem" ubuntu@54.210.12.89
            """.trimIndent()
        ),
        DeploymentStep(
            title = "Update and Python Virtualenv",
            instructionText = "Update APT package registry and install system prerequisites like Python PIP, Virtualenv development tools, and Nginx reverse proxy.",
            bashCode = """
# Update virtual system libraries
sudo apt update && sudo apt upgrade -y

# Install Python environment and web servers
sudo apt install python3-pip python3-venv nginx git -y
            """.trimIndent()
        ),
        DeploymentStep(
            title = "Clone and Build Virtual Env",
            instructionText = "Pull repository files, instantiate isolated python virtual environments, and resolve application dependencies.",
            bashCode = """
# Clone source files
git clone https://github.com/lab/cloud-learn.git
cd cloud-learn

# Setup and trigger sandbox virtualenv
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt
            """.trimIndent()
        ),
        DeploymentStep(
            title = "WSGI Server (Gunicorn) Settings",
            instructionText = "Run Gunicorn as a secure background daemon system service so it stays active when you log out.",
            bashCode = """
# Create systemd daemon unit configuration
sudo nano /etc/systemd/system/cloud.service

# Paste standard systemd wrapper:
# [Service]
# ExecStart=/home/ubuntu/cloud-learn/venv/bin/gunicorn -w 3 app:app
            """.trimIndent()
        ),
        DeploymentStep(
            title = "Nginx Reverse Proxy routing",
            instructionText = "Configure Nginx server blocks to capture traffic on Port 80 and reverse-proxy route it to the Gunicorn service listening locally on port 8000.",
            bashCode = """
# Configure Nginx proxy blocks
sudo nano /etc/nginx/sites-available/cloud

# Symbolically link configuration and start server
sudo ln -s /etc/nginx/sites-available/cloud /etc/nginx/sites-enabled/
sudo systemctl restart nginx
sudo systemctl enable nginx
            """.trimIndent()
        )
    )
}
