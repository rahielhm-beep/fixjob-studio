package com.example.ui.screens.native

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Booking
import com.example.viewmodel.FixjobState
import com.example.viewmodel.FixjobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutNativeScreen(
    viewModel: FixjobViewModel,
    state: FixjobState,
    modifier: Modifier = Modifier
) {
    val ctx = state.checkoutContext ?: return
    val pro = state.pros.find { it.id == ctx.proId }
    val user = state.users.find { it.id == state.currentUserId } ?: state.users.first()

    var address by remember { mutableStateOf(ctx.defaultAddress ?: "${user.neighborhood}, ${user.division}") }
    var landmark by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(user.phone.replace("+256", "")) }
    var provider by remember { mutableStateOf("MTN") }
    var showPinModal by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }

    val serviceAmount = ctx.amountUgx
    val escrowFee = Math.round(serviceAmount * 0.05).toDouble()
    val total = serviceAmount + escrowFee

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Confirm & Pay", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.switchScreen(state.previousScreen) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(ctx.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                    Text(pro?.businessName ?: "Verified Pro", fontSize = 11.sp, color = Color.Gray)
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Schedule & Address", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0F172A))
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Kampala Address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = landmark,
                        onValueChange = { landmark = it },
                        label = { Text("Gate / Landmark Note (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Payment Method", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0F172A))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { provider = "MTN" },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (provider == "MTN") MaterialTheme.colorScheme.primary else Color(0xFFF1F5F9)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("MTN MoMo", color = if (provider == "MTN") Color.White else Color(0xFF334155), fontSize = 12.sp)
                        }
                        Button(
                            onClick = { provider = "AIRTEL" },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (provider == "AIRTEL") MaterialTheme.colorScheme.primary else Color(0xFFF1F5F9)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Airtel Money", color = if (provider == "AIRTEL") Color.White else Color(0xFF334155), fontSize = 12.sp)
                        }
                    }
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        prefix = { Text("+256 ") },
                        label = { Text("Mobile Money Number") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Service Fee", fontSize = 12.sp, color = Color.Gray)
                        Text("UGX ${serviceAmount.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Escrow Protection (5%)", fontSize = 12.sp, color = Color.Gray)
                        Text("UGX ${escrowFee.toInt()}", fontSize = 12.sp)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("UGX ${total.toInt()}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                        Text("Held safely in Fixjob Escrow until you confirm completion.", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }

            Button(
                onClick = { showPinModal = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Pay UGX ${total.toInt()} via MoMo", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showPinModal) {
        AlertDialog(
            onDismissRequest = { showPinModal = false },
            title = { Text("Authorize Escrow Payment", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter $provider PIN for +256$phone to authorize UGX ${total.toInt()}.", fontSize = 12.sp)
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it },
                        placeholder = { Text("••••") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPinModal = false
                        val booking = Booking(
                            id = "bk_" + System.currentTimeMillis(),
                            customerId = user.id,
                            customerName = user.name,
                            customerPhone = user.phone,
                            proId = ctx.proId,
                            title = ctx.title,
                            scheduledDate = "2026-03-30",
                            scheduledTime = "10:00 AM",
                            address = address,
                            landmarkNote = landmark,
                            serviceAmountUgx = serviceAmount,
                            escrowFeeUgx = escrowFee,
                            totalAmountUgx = total,
                            momoProvider = provider,
                            momoPhone = "+256$phone",
                            status = "BOOKED",
                            escrowStatus = "HELD"
                        )
                        viewModel.confirmBooking(booking, ctx.quoteId, ctx.jobId)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Confirm Payment")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinModal = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
