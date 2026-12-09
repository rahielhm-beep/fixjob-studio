package com.example.ui.screens.native

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.example.model.Pro
import com.example.viewmodel.AppScreen
import com.example.viewmodel.FixjobState
import com.example.viewmodel.FixjobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreNativeScreen(
    viewModel: FixjobViewModel,
    state: FixjobState,
    modifier: Modifier = Modifier
) {
    val currentUser = state.users.find { it.id == state.currentUserId }
    val isProMode = currentUser?.activeMode == "PRO"

    var showSignInDialog by remember { mutableStateOf(false) }
    var showSignUpDialog by remember { mutableStateOf(false) }
    var signInPhone by remember { mutableStateOf("") }

    var signUpName by remember { mutableStateOf("") }
    var signUpPhone by remember { mutableStateOf("") }
    var signUpDivision by remember { mutableStateOf("Nakawa") }
    var signUpNeighborhood by remember { mutableStateOf("") }
    var signUpRole by remember { mutableStateOf("CUSTOMER") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Fixjob.", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF0F172A))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF1F5F9)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(state.currentDivision, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                            }
                        }
                    }
                },
                actions = {
                    if (currentUser == null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { showSignInDialog = true }) {
                                Text("Sign In", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { showSignUpDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Sign Up", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        IconButton(onClick = { currentUser.let { viewModel.toggleUserMode(it.id) } }) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isProMode) "P" else currentUser.name.take(1).uppercase(),
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                if (isProMode) {
                    NavigationBarItem(
                        selected = state.currentScreen == AppScreen.PRO_LEADS,
                        onClick = { viewModel.switchScreen(AppScreen.PRO_LEADS) },
                        icon = { Icon(Icons.Outlined.Inbox, contentDescription = null) },
                        label = { Text("Leads") }
                    )
                    NavigationBarItem(
                        selected = state.currentScreen == AppScreen.ACCOUNT,
                        onClick = { viewModel.switchScreen(AppScreen.ACCOUNT) },
                        icon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        label = { Text("Account") }
                    )
                } else {
                    NavigationBarItem(
                        selected = state.currentScreen == AppScreen.EXPLORE,
                        onClick = { viewModel.switchScreen(AppScreen.EXPLORE) },
                        icon = { Icon(Icons.Outlined.Explore, contentDescription = null) },
                        label = { Text("Explore") }
                    )
                    NavigationBarItem(
                        selected = state.currentScreen == AppScreen.ORDERS,
                        onClick = { viewModel.switchScreen(AppScreen.ORDERS) },
                        icon = { Icon(Icons.Outlined.ReceiptLong, contentDescription = null) },
                        label = { Text("Orders") }
                    )
                    NavigationBarItem(
                        selected = state.currentScreen == AppScreen.ACCOUNT,
                        onClick = { viewModel.switchScreen(AppScreen.ACCOUNT) },
                        icon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        label = { Text("Account") }
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search Bar
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("What do you need done? (plumber, Yaka, geyser...)", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // Category Strip
            item {
                val categories = listOf("All", "Plumbing", "Electrical", "Cleaning", "Compound", "Painting", "Movers")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val selected = state.selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.White,
                            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color(0xFFE2E8F0)),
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
            }

            // Matcher Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Compare quotes from Kampala pros", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Text("Answer 3 quick questions and get matched in minutes.", fontSize = 11.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.switchScreen(AppScreen.MATCHER) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Get Matched", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Advanced Filters Card with Fully Functional Dropdowns
            item {
                var showRatingMenu by remember { mutableStateOf(false) }
                var showPriceMenu by remember { mutableStateOf(false) }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Outlined.FilterList, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("Filter Pros by Price, Stars & Reviews", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            }
                            TextButton(onClick = { viewModel.updateFilters(0.0, 999999.0, "") }) {
                                Text("Reset", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = if (state.filterRating > 0) "${state.filterRating}★+" else "All Ratings",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Min Stars", fontSize = 10.sp) },
                                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.clickable { showRatingMenu = true }) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showRatingMenu = true },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                DropdownMenu(expanded = showRatingMenu, onDismissRequest = { showRatingMenu = false }) {
                                    DropdownMenuItem(text = { Text("All Ratings") }, onClick = { viewModel.updateFilters(0.0, state.filterMaxPrice, state.filterReviewSearch); showRatingMenu = false })
                                    DropdownMenuItem(text = { Text("★ 5.0 Only") }, onClick = { viewModel.updateFilters(5.0, state.filterMaxPrice, state.filterReviewSearch); showRatingMenu = false })
                                    DropdownMenuItem(text = { Text("★ 4.5+") }, onClick = { viewModel.updateFilters(4.5, state.filterMaxPrice, state.filterReviewSearch); showRatingMenu = false })
                                    DropdownMenuItem(text = { Text("★ 4.0+") }, onClick = { viewModel.updateFilters(4.0, state.filterMaxPrice, state.filterReviewSearch); showRatingMenu = false })
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = if (state.filterMaxPrice < 999999.0) "Up to ${state.filterMaxPrice.toInt()}" else "Any Price",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Max Rate", fontSize = 10.sp) },
                                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.clickable { showPriceMenu = true }) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showPriceMenu = true },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                DropdownMenu(expanded = showPriceMenu, onDismissRequest = { showPriceMenu = false }) {
                                    DropdownMenuItem(text = { Text("Any Price") }, onClick = { viewModel.updateFilters(state.filterRating, 999999.0, state.filterReviewSearch); showPriceMenu = false })
                                    DropdownMenuItem(text = { Text("Up to UGX 70,000") }, onClick = { viewModel.updateFilters(state.filterRating, 70000.0, state.filterReviewSearch); showPriceMenu = false })
                                    DropdownMenuItem(text = { Text("Up to UGX 100,000") }, onClick = { viewModel.updateFilters(state.filterRating, 100000.0, state.filterReviewSearch); showPriceMenu = false })
                                    DropdownMenuItem(text = { Text("Up to UGX 150,000") }, onClick = { viewModel.updateFilters(state.filterRating, 150000.0, state.filterReviewSearch); showPriceMenu = false })
                                }
                            }
                        }
                        OutlinedTextField(
                            value = state.filterReviewSearch,
                            onValueChange = { viewModel.updateFilters(state.filterRating, state.filterMaxPrice, it) },
                            placeholder = { Text("Search reviews (e.g. pump, solar, clean)...", fontSize = 11.sp) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            // Results count
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    val filteredPros = state.pros.filter { p ->
                        if (p.subscriptionStatus == "DISQUALIFIED" || p.subscriptionStatus == "FROZEN") return@filter false
                        if (state.selectedCategory != "All" && p.category != state.selectedCategory) return@filter false
                        if (state.currentDivision != "Kampala" && !p.divisions.contains(state.currentDivision)) return@filter false
                        if (p.rating < state.filterRating) return@filter false
                        if (p.baseRateUgx > state.filterMaxPrice) return@filter false
                        true
                    }
                    Text("${filteredPros.size} verified pros in ${state.currentDivision}", fontSize = 12.sp, color = Color.Gray)
                }
            }

            // Pros List
            val filteredPros = state.pros.filter { p ->
                if (p.subscriptionStatus == "DISQUALIFIED" || p.subscriptionStatus == "FROZEN") return@filter false
                if (state.selectedCategory != "All" && p.category != state.selectedCategory) return@filter false
                if (state.currentDivision != "Kampala" && !p.divisions.contains(state.currentDivision)) return@filter false
                if (p.rating < state.filterRating) return@filter false
                if (p.baseRateUgx > state.filterMaxPrice) return@filter false
                true
            }

            items(filteredPros) { pro ->
                ProCardItem(pro = pro, onSelect = { viewModel.selectPro(pro.id) })
            }
        }
    }

    // Sign In Dialog
    if (showSignInDialog) {
        AlertDialog(
            onDismissRequest = { showSignInDialog = false },
            title = { Text("Sign In to Fixjob", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter your registered phone number:", fontSize = 12.sp)
                    OutlinedTextField(
                        value = signInPhone,
                        onValueChange = { signInPhone = it },
                        label = { Text("Phone Number (+256...)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val success = viewModel.signIn(signInPhone)
                        if (success) showSignInDialog = false
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Sign In")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignInDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Sign Up Dialog (Fully interactive, requires customer input)
    if (showSignUpDialog) {
        AlertDialog(
            onDismissRequest = { showSignUpDialog = false },
            title = { Text("Create Fixjob Account", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = signUpName,
                        onValueChange = { signUpName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = signUpPhone,
                        onValueChange = { signUpPhone = it },
                        label = { Text("Phone Number (+256...)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = signUpNeighborhood,
                        onValueChange = { signUpNeighborhood = it },
                        label = { Text("Neighborhood / Suburb (e.g. Kololo)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = signUpDivision,
                        onValueChange = { signUpDivision = it },
                        label = { Text("Kampala Division (e.g. Nakawa)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { signUpRole = "CUSTOMER" },
                            colors = ButtonDefaults.buttonColors(containerColor = if (signUpRole == "CUSTOMER") MaterialTheme.colorScheme.primary else Color(0xFFF1F5F9)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Customer", color = if (signUpRole == "CUSTOMER") Color.White else Color(0xFF334155), fontSize = 11.sp)
                        }
                        Button(
                            onClick = { signUpRole = "PRO" },
                            colors = ButtonDefaults.buttonColors(containerColor = if (signUpRole == "PRO") MaterialTheme.colorScheme.primary else Color(0xFFF1F5F9)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Join as Pro", color = if (signUpRole == "PRO") Color.White else Color(0xFF334155), fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (signUpName.isNotBlank() && signUpPhone.isNotBlank() && signUpNeighborhood.isNotBlank()) {
                            viewModel.signUp(signUpName, signUpPhone, signUpRole, signUpDivision, signUpNeighborhood)
                            showSignUpDialog = false
                        }
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Register & Sign In")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignUpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProCardItem(pro: Pro, onSelect: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(pro.businessName.take(2).uppercase(), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0F172A))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(pro.businessName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF10B981))
                    }
                    Text("★ ${pro.rating} (${pro.reviewCount}) · ${pro.baseLocation}", fontSize = 11.sp, color = Color.Gray)
                }
            }
            Text(pro.bio, fontSize = 12.sp, color = Color(0xFF475569), maxLines = 2)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "From UGX ${pro.baseRateUgx.toInt()} / ${pro.rateLabel}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Button(
                    onClick = onSelect,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text("Book", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
