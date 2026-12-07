package com.example.ui.screens.urban

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookingItem
import com.example.viewmodel.UrbanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsScreen(
    viewModel: UrbanViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableStateOf("Upcoming") }

    val filteredBookings = state.bookings.filter {
        if (selectedTab == "Upcoming") it.status == "Upcoming" else it.status != "Upcoming"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("My Bookings", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF111827)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Upcoming", "History").forEach { tab ->
                    val selected = selectedTab == tab
                    Button(
                        onClick = { selectedTab = tab },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (selected) Color(0xFF1D4ED8) else Color(0xFFE2E8F0)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(tab, color = if (selected) Color.White else Color(0xFF334155), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (filteredBookings.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.ReceiptLong, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Text("No $selectedTab bookings", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                        Text("Explore services and book a Kampala professional.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filteredBookings) { booking ->
                        BookingCardItem(booking = booking, onCancel = { viewModel.cancelBooking(booking.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun BookingCardItem(booking: BookingItem, onCancel: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Ref: ${booking.bookingReference}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1D4ED8))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (booking.status == "Upcoming") Color(0xFFEFF6FF) else Color(0xFFF1F5F9)
                ) {
                    Text(
                        text = booking.status,
                        color = if (booking.status == "Upcoming") Color(0xFF1D4ED8) else Color(0xFF475569),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            booking.items.forEach { item ->
                Text("• ${item.serviceItem.title} (x${item.quantity})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
            }

            Text("Scheduled: ${booking.date} at ${booking.timeSlot}", fontSize = 11.sp, color = Color.Gray)
            Text("Location: ${booking.address}, ${booking.suburb}", fontSize = 11.sp, color = Color.Gray)

            Divider(modifier = Modifier.padding(vertical = 4.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Total: UGX ${booking.totalUgx.toInt()}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                    Text("Paid via ${booking.paymentMethod}", fontSize = 10.sp, color = Color.Gray)
                }
                if (booking.status == "Upcoming") {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("Cancel", fontSize = 11.sp, color = Color(0xFFDC2626))
                    }
                }
            }
        }
    }
}
