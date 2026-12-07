package com.example.ui.screens.urban

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ServiceItem
import com.example.viewmodel.UrbanTab
import com.example.viewmodel.UrbanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: UrbanViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var showSuburbMenu by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("FixJob", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF111827))
                        Box {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.clickable { showSuburbMenu = true }
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF1D4ED8))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(state.selectedSuburb, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF1D4ED8))
                                }
                            }
                            DropdownMenu(expanded = showSuburbMenu, onDismissRequest = { showSuburbMenu = false }) {
                                viewModel.kampalaSuburbs.forEach { suburb ->
                                    DropdownMenuItem(
                                        text = { Text(suburb, fontSize = 12.sp) },
                                        onClick = {
                                            viewModel.setSuburb(suburb)
                                            showSuburbMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                actions = {
                    // Cart Badge Icon
                    val totalCartCount = state.cart.sumOf { it.quantity }
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(onClick = { viewModel.selectTab(UrbanTab.SERVICES) }) {
                            Icon(Icons.Outlined.ShoppingCart, contentDescription = "Cart", tint = Color(0xFF111827))
                        }
                        if (totalCartCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1D4ED8),
                                modifier = Modifier
                                    .size(18.dp)
                                    .align(Alignment.TopEnd)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(totalCartCount.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Bar
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search for AC repair, salon, deep cleaning...", fontSize = 12.sp, color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFF1D4ED8),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // Hero Banner & Trust Strip
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Quality home services, on demand in Kampala", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                        Text("Verified professionals · Transparent pricing · 30-day warranty", fontSize = 11.sp, color = Color.Gray)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                                Text("4.88 Rating", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("·", color = Color.Gray)
                            Text("15,000+ Homes", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("·", color = Color.Gray)
                            Text("Kampala, UG", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                        }
                    }
                }
            }

            // FixJob Plus Membership Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (state.isPlusMember) Color(0xFFEFF6FF) else Color(0xFF111827)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.togglePlusMembership() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.isPlusMember) "★ FixJob Plus Member Active" else "FixJob Plus Membership",
                                color = if (state.isPlusMember) Color(0xFF1D4ED8) else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (state.isPlusMember) "Enjoying 15% off all bookings across Kampala" else "Save 15% on every booking · UGX 25,000/mo",
                                color = if (state.isPlusMember) Color(0xFF1E40AF) else Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                        Button(
                            onClick = { viewModel.togglePlusMembership() },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.isPlusMember) Color(0xFF1D4ED8) else Color(0xFFF59E0B)
                            )
                        ) {
                            Text(if (state.isPlusMember) "Active" else "Join Plus", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Categories Grid
            item {
                Text("Explore Categories", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.categories.chunked(3).forEach { rowCats ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowCats.forEach { cat ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.setCategory(cat.name)
                                            viewModel.selectTab(UrbanTab.SERVICES)
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xFFEFF6FF),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Text(
                                            text = cat.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF111827),
                                            maxLines = 2,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                            if (rowCats.size < 3) {
                                Spacer(modifier = Modifier.weight((3 - rowCats.size).toFloat()))
                            }
                        }
                    }
                }
            }

            // Most Booked Services in Kampala
            item {
                Text("Most Booked in Kampala", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.services.take(4)) { service ->
                        ServiceCardCompact(service = service, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceCardCompact(service: ServiceItem, viewModel: UrbanViewModel) {
    val state by viewModel.state.collectAsState()
    val cartItem = state.cart.find { it.serviceItem.id == service.id }
    val qty = cartItem?.quantity ?: 0

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.width(180.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(service.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF111827), maxLines = 2, minLines = 2)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(12.dp))
                Text("${service.rating} · ${service.durationMins} mins", fontSize = 10.sp, color = Color.Gray)
            }
            Text("UGX ${service.priceUgx.toInt()}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1D4ED8))
            Spacer(modifier = Modifier.height(2.dp))

            if (qty == 0) {
                Button(
                    onClick = { viewModel.addToCart(service) },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add +", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.removeFromCart(service.id) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                    Text(qty.toString(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    IconButton(onClick = { viewModel.addToCart(service) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}
