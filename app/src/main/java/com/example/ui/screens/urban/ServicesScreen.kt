package com.example.ui.screens.urban

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ServiceItem
import com.example.viewmodel.UrbanTab
import com.example.viewmodel.UrbanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    viewModel: UrbanViewModel,
    onProceedToCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var selectedServiceDetail by remember { mutableStateOf<ServiceItem?>(null) }

    val filteredServices = state.services.filter { s ->
        val matchesCategory = state.selectedCategory == "All" || s.categoryId == state.categories.find { it.name == state.selectedCategory }?.id || s.title.contains(state.selectedCategory, true)
        val matchesSearch = state.searchQuery.isBlank() || s.title.contains(state.searchQuery, true) || s.description.contains(state.searchQuery, true)
        matchesCategory && matchesSearch
    }

    val totalCartCount = state.cart.sumOf { it.quantity }
    val cartSubtotal = state.cart.sumOf { it.serviceItem.priceUgx * it.quantity }
    val cartDiscount = if (state.isPlusMember) cartSubtotal * 0.15 else 0.0
    val cartTotal = cartSubtotal - cartDiscount

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Search Service", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF111827)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            if (totalCartCount > 0) {
                Surface(
                    color = Color.White,
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("$totalCartCount items · UGX ${cartTotal.toInt()}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                            if (state.isPlusMember) {
                                Text("Includes 15% FixJob Plus Savings", fontSize = 10.sp, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                            } else {
                                Text("Join Plus to save 15% on this order", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                        Button(
                            onClick = onProceedToCheckout,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8))
                        ) {
                            Text("Proceed to Checkout", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(innerPadding)
        ) {
            // Search Input matching reference design
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search Popular Service..", fontSize = 12.sp, color = Color.Gray) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF1D4ED8),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            // Category Chips (All, Cleaning, Plumber, Repairing...)
            val categories = listOf("All") + state.categories.map { it.name }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val selected = state.selectedCategory == cat
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) Color(0xFF1D4ED8) else Color(0xFFF1F5F9),
                        modifier = Modifier.clickable { viewModel.setCategory(cat) }
                    ) {
                        Text(
                            text = cat,
                            color = if (selected) Color.White else Color(0xFF334155),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredServices) { service ->
                    ServiceRowCardUrban(
                        service = service,
                        viewModel = viewModel,
                        onViewDetails = { selectedServiceDetail = service }
                    )
                }
            }
        }
    }

    // Service Detail Bottom Sheet
    if (selectedServiceDetail != null) {
        val s = selectedServiceDetail!!
        ModalBottomSheet(onDismissRequest = { selectedServiceDetail = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(s.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111827))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                    Text("${s.rating} (${s.reviewCount} reviews) · ${s.durationMins} mins", fontSize = 11.sp, color = Color.Gray)
                }
                Text("UGX ${s.priceUgx.toInt()}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1D4ED8))
                Text(s.description, fontSize = 12.sp, color = Color(0xFF475569))

                HorizontalDivider()

                Text("What’s Included", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                s.inclusions.forEach { inc ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(14.dp))
                        Text(inc, fontSize = 11.sp, color = Color(0xFF334155))
                    }
                }

                Text("What’s Excluded", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                s.exclusions.forEach { exc ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(14.dp))
                        Text(exc, fontSize = 11.sp, color = Color(0xFF334155))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFECFDF5),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Verified, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                        Text(s.warrantyInfo, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                    }
                }

                Button(
                    onClick = {
                        viewModel.addToCart(s)
                        selectedServiceDetail = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Add to Cart · UGX ${s.priceUgx.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ServiceRowCardUrban(service: ServiceItem, viewModel: UrbanViewModel, onViewDetails: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(service.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF111827))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(12.dp))
                        Text("${service.rating} (${service.reviewCount} reviews)", fontSize = 11.sp, color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("UGX ${service.priceUgx.toInt()}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1D4ED8))
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFCCFBF1)
                ) {
                    Text("Cleaning", color = Color(0xFF0F766E), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }

            // Side-by-side buttons matching reference design ("View Details" & "Book Now")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onViewDetails,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Visibility, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF334155))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("View Details", fontSize = 11.sp, color = Color(0xFF334155), fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = { viewModel.addToCart(service) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Book Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
