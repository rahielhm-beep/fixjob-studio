package com.example.ui.screens.urban

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookingItem
import com.example.viewmodel.UrbanTab
import com.example.viewmodel.UrbanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: UrbanViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val session = state.userSession

    var address by remember { mutableStateOf("Plot 14, Acacia Avenue") }
    var landmark by remember { mutableStateOf("Near Acacia Mall") }
    var phone by remember { mutableStateOf(session.phone) }
    var selectedDate by remember { mutableStateOf("Today, 30 Mar") }
    var selectedTime by remember { mutableStateOf("10:00 AM - 11:00 AM") }
    var paymentMethod by remember { mutableStateOf("MTN Mobile Money") }

    var confirmedBooking by remember { mutableStateOf<BookingItem?>(null) }

    val subtotal = state.cart.sumOf { it.serviceItem.priceUgx * it.quantity }
    val discount = if (state.isPlusMember) subtotal * 0.15 else 0.0
    val total = subtotal - discount

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(if (confirmedBooking == null) "Checkout & Payment" else "Booking Confirmed", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF111827)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        if (confirmedBooking != null) {
            // Confirmation Receipt
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FA))
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(64.dp))
                Text("Booking Confirmed Successfully!", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF111827))
                Text("Reference: ${confirmedBooking!!.bookingReference}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1D4ED8))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Assigned Kampala Specialist", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                        Text("Name: ${confirmedBooking!!.assignedPro.name} (${confirmedBooking!!.assignedPro.specialty})", fontSize = 12.sp)
                        Text("Rating: ★ ${confirmedBooking!!.assignedPro.rating} · ${confirmedBooking!!.assignedPro.jobsCompleted} jobs done", fontSize = 11.sp, color = Color.Gray)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Scheduled: ${confirmedBooking!!.date} at ${confirmedBooking!!.timeSlot}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Location: ${confirmedBooking!!.address}, ${confirmedBooking!!.suburb}", fontSize = 11.sp, color = Color.Gray)
                        Text("Total Paid: UGX ${confirmedBooking!!.totalUgx.toInt()} via ${confirmedBooking!!.paymentMethod}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                    }
                }

                Button(
                    onClick = { viewModel.selectTab(UrbanTab.BOOKINGS) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View My Bookings", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FA))
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Cart Items Review Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Cart Summary", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                        state.cart.forEach { item ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${item.serviceItem.title} (x${item.quantity})", fontSize = 12.sp, color = Color(0xFF334155), modifier = Modifier.weight(1f))
                                Text("UGX ${(item.serviceItem.priceUgx * item.quantity).toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", fontSize = 12.sp, color = Color.Gray)
                            Text("UGX ${subtotal.toInt()}", fontSize = 12.sp)
                        }
                        if (state.isPlusMember) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("FixJob Plus 15% Discount", fontSize = 12.sp, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                                Text("- UGX ${discount.toInt()}", fontSize = 12.sp, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Amount", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                            Text("UGX ${total.toInt()}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1D4ED8))
                        }
                    }
                }

                // Address & Kampala Suburb
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Kampala Address & Contact", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Street Address / Plot") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = landmark,
                            onValueChange = { landmark = it },
                            label = { Text("Landmark / Gate description") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Ugandan Phone (+256...)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                // Date & Time Slot
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Select Date & Time Slot", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Today, 30 Mar", "Tomorrow, 31 Mar", "1 Apr").forEach { dt ->
                                val selected = selectedDate == dt
                                Button(
                                    onClick = { selectedDate = dt },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (selected) Color(0xFF1D4ED8) else Color(0xFFF1F5F9)),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(4.dp)
                                ) {
                                    Text(dt, color = if (selected) Color.White else Color(0xFF334155), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                // Payment Methods
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ugandan Payment Method", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                        val methods = listOf("MTN Mobile Money", "Airtel Money", "Visa / Mastercard", "Pay Cash After Service")
                        methods.forEach { m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { paymentMethod = m }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = paymentMethod == m, onClick = { paymentMethod = m })
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(m, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827))
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val newBooking = viewModel.createBooking(
                            address = address,
                            landmark = landmark,
                            phone = phone,
                            date = selectedDate,
                            timeSlot = selectedTime,
                            paymentMethod = paymentMethod
                        )
                        confirmedBooking = newBooking
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Place Booking · UGX ${total.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
