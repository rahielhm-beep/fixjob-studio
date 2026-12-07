package com.example.ui.screens.native

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Service
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CheckoutContext
import com.example.viewmodel.FixjobState
import com.example.viewmodel.FixjobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProProfileNativeScreen(
    viewModel: FixjobViewModel,
    state: FixjobState,
    modifier: Modifier = Modifier
) {
    val pro = state.pros.find { it.id == state.selectedProId } ?: state.pros.first()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Pro Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.switchScreen(AppScreen.EXPLORE) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.openCheckout(
                                CheckoutContext(
                                    type = "DIRECT",
                                    proId = pro.id,
                                    title = pro.services.firstOrNull()?.title ?: "Pro Callout",
                                    amountUgx = pro.baseRateUgx
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Request Quote", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            viewModel.openCheckout(
                                CheckoutContext(
                                    type = "DIRECT",
                                    proId = pro.id,
                                    title = pro.services.firstOrNull()?.title ?: "Pro Callout",
                                    amountUgx = pro.baseRateUgx
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Book Visit · UGX ${pro.baseRateUgx.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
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
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = CircleShape, color = Color(0xFFF1F5F9), modifier = Modifier.size(52.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(pro.businessName.take(2).uppercase(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(pro.businessName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF10B981))
                                }
                                Text("★ ${pro.rating} (${pro.reviewCount} reviews) · ${pro.baseLocation}", fontSize = 12.sp, color = Color.Gray)
                                Text(pro.tradeLicenseLabel, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Text(pro.bio, fontSize = 12.sp, color = Color(0xFF475569))
                    }
                }
            }

            item {
                Text("Services & Pricing", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A))
            }

            items(pro.services) { service ->
                ServiceItemCard(service = service, onBook = {
                    viewModel.openCheckout(
                        CheckoutContext(
                            type = "DIRECT",
                            proId = pro.id,
                            title = service.title,
                            amountUgx = service.price
                        )
                    )
                })
            }
        }
    }
}

@Composable
fun ServiceItemCard(service: Service, onBook: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(service.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                Text(service.desc, fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text("UGX ${service.price.toInt()} / ${service.unit}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            }
            Button(
                onClick = onBook,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Select", fontSize = 11.sp)
            }
        }
    }
}
