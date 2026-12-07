package com.example.ui.screens.urban

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ProPartner
import com.example.viewmodel.UrbanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    viewModel: UrbanViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val session = state.userSession

    var showProDialog by remember { mutableStateOf(false) }
    var proName by remember { mutableStateOf("") }
    var proPhone by remember { mutableStateOf("+256 ") }
    var proCategory by remember { mutableStateOf("Plumbing") }
    var proSuburb by remember { mutableStateOf("Kololo") }
    var proExp by remember { mutableStateOf("5") }
    var proNin by remember { mutableStateOf("") }
    var registeredSuccess by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("My Account & Pro Partner", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF111827)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = CircleShape, color = Color(0xFF1D4ED8), modifier = Modifier.size(50.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("BK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(session.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF111827))
                        Text(session.phone, fontSize = 12.sp, color = Color.Gray)
                        Text("Default Suburb: ${session.suburb}, Kampala", fontSize = 11.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // FixJob Plus Membership Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (session.isPlusMember) Color(0xFFEFF6FF) else Color.White),
                border = BorderStroke(1.dp, if (session.isPlusMember) Color(0xFF93C5FD) else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("FixJob Plus Membership", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                        Switch(
                            checked = session.isPlusMember,
                            onCheckedChange = { viewModel.togglePlusMembership() }
                        )
                    }
                    Text(
                        text = if (session.isPlusMember) "Active (UGX 25,000/mo) · 15% discount applied to all orders." else "Save 15% on every booking across Kampala for UGX 25,000/mo.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            // Register as a Professional Partner
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Are you a Kampala Professional?", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                    Text("Join FixJob as a verified technician, stylist, or cleaner and get direct customer bookings across Kampala.", fontSize = 12.sp, color = Color.Gray)
                    Button(
                        onClick = { showProDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Register as a Professional", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showProDialog) {
        AlertDialog(
            onDismissRequest = { showProDialog = false },
            title = { Text("Professional Partner Application", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (registeredSuccess) {
                        Text("Application submitted successfully! Our Kampala onboarding team will contact you within 24 hours.", fontSize = 12.sp, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                    } else {
                        OutlinedTextField(value = proName, onValueChange = { proName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
                        OutlinedTextField(value = proPhone, onValueChange = { proPhone = it }, label = { Text("Phone (+256...)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
                        OutlinedTextField(value = proSuburb, onValueChange = { proSuburb = it }, label = { Text("Kampala Base Suburb") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
                        OutlinedTextField(value = proNin, onValueChange = { proNin = it }, label = { Text("Ugandan NIN (ID Number)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
                    }
                }
            },
            confirmButton = {
                if (!registeredSuccess) {
                    Button(
                        onClick = {
                            if (proName.isNotBlank() && proPhone.isNotBlank()) {
                                viewModel.registerPro(ProPartner(id = "pro_" + System.currentTimeMillis(), fullName = proName, phone = proPhone, category = proCategory, suburb = proSuburb, experienceYears = proExp.toIntOrNull() ?: 3, nationalId = proNin))
                                registeredSuccess = true
                            }
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Submit Application")
                    }
                } else {
                    Button(onClick = { showProDialog = false; registeredSuccess = false }, shape = RoundedCornerShape(8.dp)) {
                        Text("Done")
                    }
                }
            },
            dismissButton = {
                if (!registeredSuccess) {
                    TextButton(onClick = { showProDialog = false }) { Text("Cancel") }
                }
            }
        )
    }
}
