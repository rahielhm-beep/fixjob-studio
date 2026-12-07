package com.example.ui.screens.native

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Job
import com.example.viewmodel.FixjobState
import com.example.viewmodel.FixjobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProLeadsNativeScreen(
    viewModel: FixjobViewModel,
    state: FixjobState,
    modifier: Modifier = Modifier
) {
    val currentUser = state.users.find { it.id == state.currentUserId }
    val pro = state.pros.find { it.id == currentUser?.proId } ?: state.pros.first()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Pro Leads & Subscriptions", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pro Subscription & Membership Card (UGX 20,000 / mo)
            item {
                val status = pro.subscriptionStatus
                val isFrozen = status == "FROZEN" || status == "DISQUALIFIED"
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isFrozen) Color(0xFFFEF2F2) else Color.White),
                    border = BorderStroke(1.dp, if (isFrozen) Color(0xFFFCA5A5) else Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Pro Subscription (UGX 20,000 / mo)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when (status) {
                                    "ACTIVE" -> Color(0xFFECFDF5)
                                    "GRACE_PERIOD" -> Color(0xFFFEF3C7)
                                    else -> Color(0xFFFEE2E2)
                                }
                            ) {
                                Text(
                                    text = when (status) {
                                        "ACTIVE" -> "● Active"
                                        "GRACE_PERIOD" -> "⚠️ Grace Period (${pro.graceDaysLeft}d)"
                                        "FROZEN" -> "❄️ Account Frozen"
                                        else -> "🚫 Disqualified"
                                    },
                                    color = when (status) {
                                        "ACTIVE" -> Color(0xFF10B981)
                                        "GRACE_PERIOD" -> Color(0xFFD97706)
                                        else -> Color(0xFFDC2626)
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text("Mandatory booking & lead access subscription. Due: ${pro.subscriptionDueDate}", fontSize = 11.sp, color = Color.Gray)

                        if (status != "ACTIVE") {
                            Text(
                                text = if (status == "FROZEN") "Account frozen due to unpaid monthly subscription. You cannot receive works." else "Payment delayed. Reminder sent with 3-day grace period.",
                                fontSize = 11.sp,
                                color = Color(0xFFDC2626),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.payProSubscription(pro.id) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Pay UGX 20,000", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { viewModel.simulateSubscriptionReminder(pro.id) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Test Reminder", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            item {
                Text("New Customer Leads", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A))
            }

            val availableJobs = state.jobs.filter { it.category == pro.category && it.status == "OPEN" }
            if (availableJobs.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Inbox, contentDescription = null, tint = Color.Gray)
                            Text("No new leads right now", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Check back soon or post a job in Customer Mode.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            } else {
                items(availableJobs) { job ->
                    JobLeadCard(job = job, isFrozen = pro.subscriptionStatus == "FROZEN" || pro.subscriptionStatus == "DISQUALIFIED")
                }
            }
        }
    }
}

@Composable
fun JobLeadCard(job: Job, isFrozen: Boolean) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(job.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text("${job.neighborhood}, ${job.division} · Budget: UGX ${job.budgetUgx.toInt()}", fontSize = 11.sp, color = Color.Gray)
            Text(job.description, fontSize = 12.sp, color = Color(0xFF475569))
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {},
                enabled = !isFrozen,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isFrozen) "Account Frozen - Unlock Unavailable" else "Unlock Lead & Quote", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
