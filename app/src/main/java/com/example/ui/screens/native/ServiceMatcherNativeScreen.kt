package com.example.ui.screens.native

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Job
import com.example.viewmodel.AppScreen
import com.example.viewmodel.FixjobState
import com.example.viewmodel.FixjobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceMatcherNativeScreen(
    viewModel: FixjobViewModel,
    state: FixjobState,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(1) }
    var selectedCategory by remember { mutableStateOf("Plumbing") }
    var selectedIssue by remember { mutableStateOf("Pipe / Tap Leak") }
    var description by remember { mutableStateOf("") }
    var division by remember { mutableStateOf(state.currentDivision) }
    var budget by remember { mutableStateOf("100000") }
    var submitted by remember { mutableStateOf(false) }

    val issuesMap = mapOf(
        "Plumbing" to listOf("Pipe / Tap Leak", "Water Tank Issue", "Booster Pump", "Blocked Drain"),
        "Electrical" to listOf("Yaka / Breaker Trip", "Solar Inverter", "Socket / Wiring", "Security Lights"),
        "Cleaning" to listOf("Deep Home Clean", "Move-In / Out", "Sofa / Carpet", "Post-Construction"),
        "Compound" to listOf("Lawn Mowing", "Hedge Trimming", "Tree Pruning", "Compound Cleanup"),
        "Painting" to listOf("Interior Rooms", "Exterior Wall", "Damp Proofing", "Touch-Up")
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Step $step of 3 · Service Matcher", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (step > 1) step-- else viewModel.switchScreen(AppScreen.EXPLORE)
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LinearProgressIndicator(
                progress = { step / 3f },
                modifier = Modifier.fillMaxWidth()
            )

            if (submitted) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(56.dp))
                        Text("Project Request Broadcasted!", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827))
                        Text("Verified $selectedCategory pros in Kampala have been notified and will send custom quotes shortly.", fontSize = 12.sp, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Button(
                            onClick = { viewModel.switchScreen(AppScreen.EXPLORE) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8))
                        ) {
                            Text("Back to Home", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (step == 1) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("What service category do you need?", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Plumbing", "Electrical", "Cleaning").forEach { cat ->
                                val selected = selectedCategory == cat
                                Button(
                                    onClick = {
                                        selectedCategory = cat
                                        selectedIssue = issuesMap[cat]?.first() ?: ""
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (selected) Color(0xFF1D4ED8) else Color(0xFFF1F5F9)),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(4.dp)
                                ) {
                                    Text(cat, color = if (selected) Color.White else Color(0xFF334155), fontSize = 11.sp)
                                }
                            }
                        }

                        Text("What specifically needs work?", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                        issuesMap[selectedCategory]?.forEach { iss ->
                            val selected = selectedIssue == iss
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) Color(0xFFEFF6FF) else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (selected) Color(0xFF1D4ED8) else Color(0xFFE2E8F0)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedIssue = iss }
                            ) {
                                Text(iss, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = if (selected) Color(0xFF1D4ED8) else Color(0xFF334155), modifier = Modifier.padding(12.dp))
                            }
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Additional notes (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Button(
                            onClick = { step = 2 },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Continue", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (step == 2) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Location & Budget in Kampala", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                        OutlinedTextField(
                            value = division,
                            onValueChange = { division = it },
                            label = { Text("Kampala Suburb / Area") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = budget,
                            onValueChange = { budget = it },
                            label = { Text("Estimated Budget (UGX)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Button(
                            onClick = { step = 3 },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("See Matched Pros", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Matched Verified Pros in $division", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                        Text("Category: $selectedCategory · Issue: $selectedIssue", fontSize = 12.sp, color = Color.Gray)
                        Text("Budget: UGX ${budget.toDoubleOrNull()?.toInt() ?: 100000}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1D4ED8))

                        val matchingPros = state.pros.filter { it.category.contains(selectedCategory, true) }
                        if (matchingPros.isEmpty()) {
                            Text("No pros found in this exact category right now, but we will broadcast your request.", fontSize = 11.sp, color = Color.Gray)
                        } else {
                            matchingPros.forEach { pro ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(pro.businessName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("★ ${pro.rating} (${pro.reviewCount} reviews) · ${pro.baseLocation}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val user = state.users.find { it.id == state.currentUserId } ?: state.users.first()
                                val newJob = Job(
                                    id = "job_" + System.currentTimeMillis(),
                                    customerId = user.id,
                                    customerName = user.name,
                                    category = selectedCategory,
                                    title = selectedIssue,
                                    description = description.ifBlank { "Requested $selectedIssue in $division" },
                                    division = division,
                                    neighborhood = division,
                                    timing = "TODAY",
                                    budgetUgx = budget.toDoubleOrNull() ?: 100000.0,
                                    status = "OPEN"
                                )
                                viewModel.postJob(newJob)
                                submitted = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Send Request to Matched Pros", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
