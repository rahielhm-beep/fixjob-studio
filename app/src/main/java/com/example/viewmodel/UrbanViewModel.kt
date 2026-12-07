package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class UrbanTab {
    HOME, SERVICES, BOOKINGS, ACCOUNT
}

data class UrbanState(
    val currentTab: UrbanTab = UrbanTab.HOME,
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val selectedSuburb: String = "Kololo",
    val isPlusMember: Boolean = false,
    val cart: List<CartItem> = emptyList(),
    val bookings: List<BookingItem> = listOf(
        BookingItem(
            id = "bk_seed_1",
            bookingReference = "FJ-KLA-8492",
            items = listOf(
                CartItem(
                    serviceItem = ServiceItem(
                        id = "srv_1",
                        categoryId = "acct_1",
                        title = "Full Home Deep Cleaning — 1 to 2 Bedroom",
                        priceUgx = 150000.0,
                        durationMins = 180,
                        rating = 4.88,
                        reviewCount = 1420,
                        description = "Intensive professional deep cleaning for apartments and homes across Kampala.",
                        inclusions = listOf("Floor scrubbing & polishing", "Bathroom sanitization", "Kitchen degreasing", "Dusting all surfaces"),
                        exclusions = listOf("Ceiling damage repair", "External window cleaning above floor 2"),
                        equipmentUsed = listOf("Karcher professional vacuum", "Eco-friendly disinfectants", "Floor buffers"),
                        warrantyInfo = "30-Day FixJob Service Warranty",
                        imageUrl = "",
                        reviews = listOf(ServiceReview("Sarah N.", "Kololo", 5, "Immaculate cleaning service, extremely punctual.", "2 days ago"))
                    ),
                    quantity = 1
                )
            ),
            subtotalUgx = 150000.0,
            discountUgx = 0.0,
            totalUgx = 150000.0,
            suburb = "Kololo",
            address = "Plot 14, Acacia Avenue",
            landmark = "Near Acacia Mall",
            phone = "+256 772 123 456",
            date = "Tomorrow, 31 Mar",
            timeSlot = "10:00 AM - 11:00 AM",
            paymentMethod = "MTN Mobile Money",
            status = "Upcoming",
            assignedPro = AssignedPro("Moses Kintu", "MK", "Master Cleaning Specialist", 4.92, 340, "Kololo"),
            platformCommissionUgx = 30000.0,
            proPayoutUgx = 120000.0
        )
    ),
    val userSession: UserSession = UserSession(),
    val categories: List<Category> = listOf(
        Category("cat_1", "Salon & Spa at Home", "spa", "Professional grooming, massages and styling in your Kampala home"),
        Category("cat_2", "Home Cleaning & Pest", "cleaning", "Deep cleaning, sofa shampooing & fumigation"),
        Category("cat_3", "Appliance Repair", "appliance", "AC, fridge, washing machine & microwave servicing"),
        Category("cat_4", "Plumbers & Electricians", "trades", "Certified technicians for wiring, Yaka, pumps & leaks"),
        Category("cat_5", "Painting & Waterproofing", "painting", "Interior room painting, damp-proofing & consultation"),
        Category("cat_6", "Smart Home & Security", "security", "CCTV installation, DSTV alignment & TV wall mounting")
    ),
    val services: List<ServiceItem> = listOf(
        // Salon & Spa
        ServiceItem(
            id = "sal_1",
            categoryId = "cat_1",
            title = "Women’s Haircut, Blow-dry & Styling",
            priceUgx = 55000.0,
            durationMins = 60,
            rating = 4.85,
            reviewCount = 920,
            description = "Professional salon styling, wash, cut and premium blow-dry at your home.",
            inclusions = listOf("Hair wash & conditioning", "Precision haircut", "Blow-dry and professional styling"),
            exclusions = listOf("Chemical hair coloring or relaxing"),
            equipmentUsed = listOf("Professional ceramic blow-dryer", "Sterilized shears"),
            warrantyInfo = "100% Satisfaction Guarantee",
            imageUrl = "",
            reviews = listOf(ServiceReview("Brenda A.", "Nakasero", 5, "Amazing haircut right in my living room!", "1 week ago"))
        ),
        ServiceItem(
            id = "sal_2",
            categoryId = "cat_1",
            title = "Classic Pedicure & Manicure",
            priceUgx = 60000.0,
            durationMins = 75,
            rating = 4.90,
            reviewCount = 1100,
            description = "Relaxing hand and foot grooming with cuticle care, scrub, massage and polish.",
            inclusions = listOf("Nail shaping & cuticle care", "Exfoliating scrub", "Relaxing massage", "Standard polish application"),
            exclusions = listOf("Gel removal or acrylic extensions"),
            equipmentUsed = listOf("Autoclaved stainless steel tools", "OPI organic lotions"),
            warrantyInfo = "Chip-free warranty for 3 days",
            imageUrl = "",
            reviews = listOf(ServiceReview("Diana K.", "Bugolobi", 5, "Very hygienic and relaxing session.", "3 days ago"))
        ),
        ServiceItem(
            id = "sal_3",
            categoryId = "cat_1",
            title = "Full Body Swedish / Deep Tissue Massage",
            priceUgx = 110000.0,
            durationMins = 60,
            rating = 4.92,
            reviewCount = 780,
            description = "Therapeutic full body massage by certified wellness therapists to relieve muscle tension.",
            inclusions = listOf("Aromatherapy oils", "Full body massage", "Hot towel compress"),
            exclusions = listOf("Physiotherapy treatments"),
            equipmentUsed = listOf("Portable massage table", "Hypoallergenic massage oils"),
            warrantyInfo = "Certified Wellness Guarantee",
            imageUrl = "",
            reviews = listOf(ServiceReview("Mark M.", "Muyenga", 5, "Best massage in Kampala without leaving the house.", "Yesterday"))
        ),
        ServiceItem(
            id = "sal_4",
            categoryId = "cat_1",
            title = "Men’s Executive Haircut, Beard Trim & Facial",
            priceUgx = 40000.0,
            durationMins = 45,
            rating = 4.87,
            reviewCount = 1530,
            description = "Complete grooming package for gentlemen including haircut, beard styling and refreshing facial.",
            inclusions = listOf("Haircut & styling", "Beard trim with hot towel", "Charcoal facial scrub"),
            exclusions = listOf("Hair dye"),
            equipmentUsed = listOf("Cordless Wahl clippers", "Sanitized razors"),
            warrantyInfo = "Precision Guarantee",
            imageUrl = "",
            reviews = listOf(ServiceReview("Ronald S.", "Ntinda", 5, "Very professional barber and prompt arrival.", "4 days ago"))
        ),

        // Cleaning & Pest
        ServiceItem(
            id = "cln_1",
            categoryId = "cat_2",
            title = "Full Home Deep Cleaning — 1 to 2 Bedroom",
            priceUgx = 150000.0,
            durationMins = 180,
            rating = 4.88,
            reviewCount = 1420,
            description = "Intensive professional deep cleaning for apartments and homes across Kampala.",
            inclusions = listOf("Floor scrubbing & polishing", "Bathroom sanitization", "Kitchen degreasing", "Dusting all surfaces"),
            exclusions = listOf("Ceiling damage repair"),
            equipmentUsed = listOf("Karcher vacuum", "Disinfectants"),
            warrantyInfo = "30-Day FixJob Service Warranty",
            imageUrl = "",
            reviews = listOf(ServiceReview("Sarah N.", "Kololo", 5, "Immaculate cleaning service.", "2 days ago"))
        ),
        ServiceItem(
            id = "cln_2",
            categoryId = "cat_2",
            title = "Sofa & Carpet Shampooing",
            priceUgx = 85000.0,
            durationMins = 90,
            rating = 4.84,
            reviewCount = 640,
            description = "Deep extraction shampooing for 5-seater sofa set or large living room carpet.",
            inclusions = listOf("Vacuuming", "Shampoo foam treatment", "Stain extraction"),
            exclusions = listOf("Leather conditioning (extra)"),
            equipmentUsed = listOf("Extractor machine", "Bio-degradable foam shampoo"),
            warrantyInfo = "Stain Removal Guarantee",
            imageUrl = "",
            reviews = listOf(ServiceReview("Grace T.", "Naalya", 5, "Removed stubborn stains easily.", "5 days ago"))
        ),
        ServiceItem(
            id = "cln_3",
            categoryId = "cat_2",
            title = "General Pest & Fumigation (Cockroaches/Termites)",
            priceUgx = 130000.0,
            durationMins = 120,
            rating = 4.91,
            reviewCount = 510,
            description = "Comprehensive indoor and outdoor pest control treatment for Kampala homes.",
            inclusions = listOf("Spray and gel baiting", "Safe odorless chemicals", "Follow-up advice"),
            exclusions = listOf("Beehive removal"),
            equipmentUsed = listOf("Ulv fogging machine", "EPA-approved pesticides"),
            warrantyInfo = "90-Day Pest-Free Warranty",
            imageUrl = "",
            reviews = listOf(ServiceReview("Patrick W.", "Kansanga", 5, "Zero pests since treatment.", "1 week ago"))
        ),

        // Appliance Repair
        ServiceItem(
            id = "app_1",
            categoryId = "cat_3",
            title = "AC Servicing, Gas Refill & Filter Cleaning",
            priceUgx = 95000.0,
            durationMins = 75,
            rating = 4.89,
            reviewCount = 830,
            description = "Complete air conditioner maintenance, pressure check and deep coil washing.",
            inclusions = listOf("Filter & coil wash", "Gas pressure test", "Drainage pipe clearance"),
            exclusions = listOf("Compressor replacement hardware"),
            equipmentUsed = listOf("Pressure washer", "Manifold gauge set"),
            warrantyInfo = "30-Day Cooling Warranty",
            imageUrl = "",
            reviews = listOf(ServiceReview("Daniel O.", "Nakasero", 5, "AC is blowing ice cold now.", "3 days ago"))
        ),
        ServiceItem(
            id = "app_2",
            categoryId = "cat_3",
            title = "Refrigerator & Deep Freezer Repair",
            priceUgx = 75000.0,
            durationMins = 60,
            rating = 4.82,
            reviewCount = 420,
            description = "Expert diagnostics and repair for cooling failures, thermostat issues and gas leaks.",
            inclusions = listOf("Diagnostic test", "Thermostat / relay fix", "Gas leak repair"),
            exclusions = listOf("New compressor unit cost"),
            equipmentUsed = listOf("Digital multimeter", "Welding torch"),
            warrantyInfo = "30-Day Repair Warranty",
            imageUrl = "",
            reviews = listOf(ServiceReview("Juliet B.", "Bukoto", 5, "Fixed our double-door fridge quickly.", "4 days ago"))
        ),

        // Plumbers, Electricians & Carpenters
        ServiceItem(
            id = "trd_1",
            categoryId = "cat_4",
            title = "Electrician Visit — Fault Diagnosis & Breaker Fix",
            priceUgx = 35000.0,
            durationMins = 45,
            rating = 4.88,
            reviewCount = 1890,
            description = "Certified electrician for faulty sockets, tripped breakers, Yaka wiring and lighting.",
            inclusions = listOf("Fault troubleshooting", "Minor switch/socket replacement", "Safety inspection"),
            exclusions = listOf("Full house rewiring materials"),
            equipmentUsed = listOf("Insulated tools", "Voltage tester"),
            warrantyInfo = "30-Day Electrical Warranty",
            imageUrl = "",
            reviews = listOf(ServiceReview("Ivan K.", "Ntinda", 5, "Identified the short circuit instantly.", "Yesterday"))
        ),
        ServiceItem(
            id = "trd_2",
            categoryId = "cat_4",
            title = "Plumber Visit — Leak Repair, Tap & Toilet Cistern",
            priceUgx = 35000.0,
            durationMins = 45,
            rating = 4.90,
            reviewCount = 2100,
            description = "Expert plumber for leaking pipes, broken faucets, blocked drains and toilet repairs.",
            inclusions = listOf("Inspection & leak fixing", "Washer & seal replacement", "Drain clearing"),
            exclusions = listOf("PPR pipe replacement piping cost"),
            equipmentUsed = listOf("Pipe wrenches", "Plumbing snake"),
            warrantyInfo = "30-Day Leak-Free Warranty",
            imageUrl = "",
            reviews = listOf(ServiceReview("Arthur N.", "Bugolobi", 5, "Prompt and clean plumbing fix.", "2 days ago"))
        ),
        ServiceItem(
            id = "trd_3",
            categoryId = "cat_4",
            title = "Water Tank & Pressure Pump Installation",
            priceUgx = 140000.0,
            durationMins = 150,
            rating = 4.95,
            reviewCount = 340,
            description = "Installation of Sintex water tanks, booster pumps, pressure switches and auto-controllers.",
            inclusions = listOf("Pump mounting & alignment", "Pressure switch calibration", "PPR piping connections"),
            exclusions = listOf("Tank stand fabrication"),
            equipmentUsed = listOf("PPR welding machine", "Digital pressure gauge"),
            warrantyInfo = "60-Day Installation Warranty",
            imageUrl = "",
            reviews = listOf(ServiceReview("Eng. Kampala", "Muyenga", 5, "Flawless pressure pump setup.", "1 week ago"))
        ),

        // Painting & Waterproofing
        ServiceItem(
            id = "pnt_1",
            categoryId = "cat_5",
            title = "Interior Room Repainting — Per Room Labor",
            priceUgx = 180000.0,
            durationMins = 240,
            rating = 4.86,
            reviewCount = 310,
            description = "Professional wall preparation, sanding, primer and 2 coats of premium emulsion paint.",
            inclusions = listOf("Surface sanding & crack filling", "Primer application", "2 coats of premium paint"),
            exclusions = listOf("Paint material cost (billed separately)"),
            equipmentUsed = listOf("Rollers, brushes & drop cloths", "Scraping tools"),
            warrantyInfo = "30-Day Finish Warranty",
            imageUrl = "",
            reviews = listOf(ServiceReview("Cynthia R.", "Kololo", 5, "Walls look brand new. Very neat painters.", "5 days ago"))
        ),

        // Smart Home & Security
        ServiceItem(
            id = "sec_1",
            categoryId = "cat_6",
            title = "CCTV Camera Installation & Mobile Setup",
            priceUgx = 160000.0,
            durationMins = 150,
            rating = 4.93,
            reviewCount = 490,
            description = "Professional mounting of HD security cameras, DVR/NVR setup and smartphone remote viewing.",
            inclusions = listOf("Camera mounting", "Cabling & trunking", "DVR configuration & phone app linking"),
            exclusions = listOf("Camera hardware kits"),
            equipmentUsed = listOf("Drill, ladder & crimping tools", "Network tester"),
            warrantyInfo = "90-Day Setup Warranty",
            imageUrl = "",
            reviews = listOf(ServiceReview("Samuel L.", "Naalya", 5, "Crystal clear cameras on my phone now.", "3 days ago"))
        ),
        ServiceItem(
            id = "sec_2",
            categoryId = "cat_6",
            title = "DSTV / GOtv Alignment & Wall TV Mounting",
            priceUgx = 50000.0,
            durationMins = 60,
            rating = 4.88,
            reviewCount = 950,
            description = "Secure flat-screen TV wall mounting and satellite dish signal alignment.",
            inclusions = listOf("Heavy-duty wall bracket mounting", "Cable concealment", "Satellite signal peak tuning"),
            exclusions = listOf("Wall brackets (if custom)"),
            equipmentUsed = listOf("Digital satellite finder", "Impact drill & spirit level"),
            warrantyInfo = "30-Day Mounting Guarantee",
            imageUrl = "",
            reviews = listOf(ServiceReview("Moses O.", "Ntinda", 5, "Mounted my 65-inch TV securely.", "Yesterday"))
        )
    )
)

class UrbanViewModel : ViewModel() {
    private val _state = MutableStateFlow(UrbanState())
    val state: StateFlow<UrbanState> = _state.asStateFlow()

    val kampalaSuburbs = listOf(
        "Kololo", "Naguru", "Nakasero", "Bugolobi", "Ntinda",
        "Bukoto", "Muyenga", "Kansanga", "Makindye", "Munyonyo",
        "Naalya", "Kira", "Namugongo", "Rubaga", "Kawempe"
    )

    fun selectTab(tab: UrbanTab) {
        _state.update { it.copy(currentTab = tab) }
    }

    fun setCategory(category: String) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun setSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun setSuburb(suburb: String) {
        _state.update { it.copy(selectedSuburb = suburb, userSession = it.userSession.copy(suburb = suburb)) }
    }

    fun togglePlusMembership() {
        _state.update {
            val newStatus = !it.isPlusMember
            it.copy(
                isPlusMember = newStatus,
                userSession = it.userSession.copy(isPlusMember = newStatus)
            )
        }
    }

    fun addToCart(item: ServiceItem) {
        _state.update { current ->
            val existingIndex = current.cart.indexOfFirst { it.serviceItem.id == item.id }
            val updatedCart = if (existingIndex >= 0) {
                current.cart.mapIndexed { index, cartItem ->
                    if (index == existingIndex) cartItem.copy(quantity = cartItem.quantity + 1) else cartItem
                }
            } else {
                current.cart + CartItem(serviceItem = item, quantity = 1)
            }
            current.copy(cart = updatedCart)
        }
    }

    fun removeFromCart(itemId: String) {
        _state.update { current ->
            val existingIndex = current.cart.indexOfFirst { it.serviceItem.id == itemId }
            if (existingIndex < 0) return@update current
            val currentItem = current.cart[existingIndex]
            val updatedCart = if (currentItem.quantity > 1) {
                current.cart.mapIndexed { index, cartItem ->
                    if (index == existingIndex) cartItem.copy(quantity = cartItem.quantity - 1) else cartItem
                }
            } else {
                current.cart.filter { it.serviceItem.id != itemId }
            }
            current.copy(cart = updatedCart)
        }
    }

    fun createBooking(
        address: String,
        landmark: String,
        phone: String,
        date: String,
        timeSlot: String,
        paymentMethod: String
    ): BookingItem {
        val current = _state.value
        val subtotal = current.cart.sumOf { it.serviceItem.priceUgx * it.quantity }
        val discount = if (current.isPlusMember) subtotal * 0.15 else 0.0
        val total = subtotal - discount
        val commission = total * 0.20
        val payout = total * 0.80

        val newBooking = BookingItem(
            id = "bk_" + System.currentTimeMillis(),
            bookingReference = "FJ-KLA-" + (1000..9999).random(),
            items = current.cart,
            subtotalUgx = subtotal,
            discountUgx = discount,
            totalUgx = total,
            suburb = current.selectedSuburb,
            address = address,
            landmark = landmark,
            phone = phone,
            date = date,
            timeSlot = timeSlot,
            paymentMethod = paymentMethod,
            status = "Upcoming",
            assignedPro = AssignedPro(
                name = listOf("Moses Kintu", "Ronald Okello", "David Ssemwanga", "Joseph Mukasa").random(),
                initials = "MK",
                specialty = "Certified Kampala Technician",
                rating = 4.9,
                jobsCompleted = (200..500).random(),
                suburb = current.selectedSuburb
            ),
            platformCommissionUgx = commission,
            proPayoutUgx = payout
        )

        _state.update {
            it.copy(
                bookings = listOf(newBooking) + it.bookings,
                cart = emptyList(),
                currentTab = UrbanTab.BOOKINGS
            )
        }
        return newBooking
    }

    fun cancelBooking(bookingId: String) {
        _state.update { current ->
            current.copy(
                bookings = current.bookings.map {
                    if (it.id == bookingId) it.copy(status = "Cancelled") else it
                }
            )
        }
    }

    fun registerPro(partner: ProPartner) {
        // Handle pro registration
    }
}
