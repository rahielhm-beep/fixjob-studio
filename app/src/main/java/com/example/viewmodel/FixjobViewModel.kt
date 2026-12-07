package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppScreen {
    EXPLORE, MATCHER, PROFILE, POST_JOB, ORDERS, CHECKOUT, JOB_DETAIL, PRO_LEADS, PRO_JOBS, PRO_WALLET, ACCOUNT
}

data class CheckoutContext(
    val type: String, // "DIRECT" or "QUOTE"
    val proId: String,
    val title: String,
    val amountUgx: Double,
    val quoteId: String? = null,
    val jobId: String? = null,
    val defaultAddress: String? = null
)

data class FixjobState(
    val currentScreen: AppScreen = AppScreen.EXPLORE,
    val previousScreen: AppScreen = AppScreen.EXPLORE,
    val currentDivision: String = "Kampala",
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val sortOrder: String = "rating", // "rating" or "rate"
    val selectedProId: String = "pro_1",
    val selectedServiceId: String = "svc_1",
    val activeOrdersTab: String = "active", // "active", "quotes", "history"
    val activeProLeadsTab: String = "new", // "new", "sent"
    val activeProJobsTab: String = "active", // "active", "completed"
    val activeBookingId: String? = null,
    val checkoutContext: CheckoutContext? = null,
    val checkoutProvider: String = "MTN",
    val users: List<User> = listOf(
        User(
            id = "user_cust_1",
            name = "Brian Kigozi",
            phone = "+256772123456",
            role = "CUSTOMER",
            activeMode = "CUSTOMER",
            division = "Nakawa",
            neighborhood = "Ntinda, Ministers Village",
            momoProvider = "MTN",
            momoNumber = "+256772123456",
            isVerified = true
        ),
        User(
            id = "user_pro_1",
            name = "Joseph Mukasa",
            phone = "+256782998877",
            role = "PRO",
            activeMode = "PRO",
            division = "Nakawa",
            neighborhood = "Bugolobi, Spring Rd",
            momoProvider = "MTN",
            momoNumber = "+256782998877",
            isVerified = true,
            proId = "pro_1"
        )
    ),
    val currentUserId: String? = "user_cust_1",
    val pros: List<Pro> = listOf(
        Pro(
            id = "pro_1",
            userId = "user_pro_1",
            businessName = "Mukasa Master Plumbers Ltd",
            category = "Plumbing",
            bio = "Licensed master plumber with 12+ years fixing booster pumps, overhead Sintex tanks, solar heaters, and pipe bursts across Kampala.",
            experienceYears = 12,
            baseLocation = "Bugolobi & Luzira",
            divisions = listOf("Nakawa", "Central", "Makindye"),
            tradeLicenseLabel = "KCCA & DIT Certified Plumber",
            rating = 4.8,
            reviewCount = 89,
            baseRateUgx = 90000.0,
            rateLabel = "callout",
            isAvailable = true,
            availableBalanceUgx = 340000.0,
            escrowBalanceUgx = 0.0,
            avgResponseMins = 14,
            quotesSentBaseline = 24,
            jobsWonBaseline = 16,
            unlockedJobIds = listOf("job_seed_1"),
            workPhoto = "https://images.unsplash.com/photo-1581244277943-fe4a9c777189?w=800",
            services = listOf(
                Service("svc_1", "Booster Pump & Pressure Fix", 90000.0, "callout", "Diagnostics, pressure switch recalibration & wiring."),
                Service("svc_2", "Overhead Tank Installation", 150000.0, "starting", "Piping, float valve & stand mount."),
                Service("svc_3", "Fixture & Pipe Leak Repair", 60000.0, "callout", "Basin mixers, toilets & PPR/PVC joints.")
            ),
            reviews = listOf(
                Review("Eng. Brian K.", "Muyenga", 5, "Fixed our booster pump in under 2 hours. Transparent pricing."),
                Review("Sarah T.", "Kololo", 5, "Clean solar water heater installation, zero mess left behind.")
            ),
            subscriptionStatus = "ACTIVE"
        ),
        Pro(
            id = "pro_2",
            userId = "seed_pro_2",
            businessName = "Kigozi Electro & Solar",
            category = "Electrical",
            bio = "ERA Class B certified technician for Yaka pre-paid submetering, solar inverter backups, and distribution board rewiring.",
            experienceYears = 8,
            baseLocation = "Kololo & Nakasero",
            divisions = listOf("Central", "Nakawa", "Kawempe"),
            tradeLicenseLabel = "ERA Class B Licensed",
            rating = 5.0,
            reviewCount = 112,
            baseRateUgx = 100000.0,
            rateLabel = "assessment",
            isAvailable = true,
            availableBalanceUgx = 150000.0,
            escrowBalanceUgx = 0.0,
            avgResponseMins = 11,
            quotesSentBaseline = 30,
            jobsWonBaseline = 23,
            unlockedJobIds = emptyList(),
            workPhoto = "https://images.unsplash.com/photo-1621905252507-b35492cc74b4?w=800",
            services = listOf(
                Service("svc_4", "Yaka & Breaker Tripping Diagnostic", 100000.0, "assessment", "Insulation test & main breaker inspection."),
                Service("svc_5", "3kVA Hybrid Solar Inverter Setup", 450000.0, "per system", "Inverter mounting, changeover switch & earthing.")
            ),
            reviews = listOf(
                Review("David O.", "Kololo", 5, "Solved a recurring breaker trip in 40 minutes.")
            ),
            subscriptionStatus = "ACTIVE"
        ),
        Pro(
            id = "pro_3",
            userId = "seed_pro_3",
            businessName = "Kampala Sparkle Cleaning",
            category = "Cleaning",
            bio = "Eco-cleaning, deep sanitization, sofa shampooing & post-tenancy handovers across Kampala residential estates.",
            experienceYears = 6,
            baseLocation = "Ntinda & Naguru",
            divisions = listOf("Nakawa", "Central"),
            tradeLicenseLabel = "KCCA Sanitation Registered",
            rating = 4.9,
            reviewCount = 142,
            baseRateUgx = 75000.0,
            rateLabel = "visit",
            isAvailable = true,
            availableBalanceUgx = 60000.0,
            escrowBalanceUgx = 0.0,
            avgResponseMins = 18,
            quotesSentBaseline = 40,
            jobsWonBaseline = 28,
            unlockedJobIds = emptyList(),
            workPhoto = "https://images.unsplash.com/photo-1581578731548-c64695cc6952?w=800",
            services = listOf(
                Service("svc_6", "2-Bedroom Deep Clean", 75000.0, "visit", "Bathrooms, kitchen degreasing, tiles & windows."),
                Service("svc_7", "4-Bedroom Post-Tenancy Clean", 250000.0, "full home", "Full home steam sanitization and floor scrubbing.")
            ),
            reviews = listOf(
                Review("Grace M.", "Naguru", 5, "Punctual crew and spotless kitchen work.")
            ),
            subscriptionStatus = "ACTIVE"
        )
    ),
    val jobs: List<Job> = listOf(
        Job(
            id = "job_seed_1",
            customerId = "user_cust_1",
            customerName = "Brian K.",
            category = "Plumbing",
            title = "Overhead 2000L water tank pipe leak",
            description = "PVC joint from rooftop tank is leaking into ceiling crawlspace. Need heavy-duty pipe replacement today.",
            division = "Nakawa",
            neighborhood = "Bugolobi, Spring Rd",
            timing = "TODAY",
            budgetUgx = 180000.0,
            status = "OPEN"
        )
    ),
    val quotes: List<Quote> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val walletTx: List<WalletTx> = emptyList(),
    val filterRating: Double = 0.0,
    val filterMaxPrice: Double = 999999.0,
    val filterReviewSearch: String = ""
)

class FixjobViewModel : ViewModel() {
    private val _state = MutableStateFlow(FixjobState())
    val state: StateFlow<FixjobState> = _state.asStateFlow()

    fun switchScreen(screen: AppScreen) {
        _state.update { current ->
            current.copy(
                previousScreen = if (current.currentScreen != AppScreen.CHECKOUT && current.currentScreen != AppScreen.PROFILE) current.currentScreen else current.previousScreen,
                currentScreen = screen
            )
        }
    }

    fun setDivision(division: String) {
        _state.update { it.copy(currentDivision = division) }
    }

    fun setCategory(category: String) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun setSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun setSortOrder(order: String) {
        _state.update { it.copy(sortOrder = order) }
    }

    fun selectPro(proId: String) {
        _state.update { it.copy(selectedProId = proId, currentScreen = AppScreen.PROFILE) }
    }

    fun openCheckout(ctx: CheckoutContext) {
        _state.update { it.copy(checkoutContext = ctx, currentScreen = AppScreen.CHECKOUT) }
    }

    fun payProSubscription(proId: String) {
        _state.update { current ->
            current.copy(pros = current.pros.map { p ->
                if (p.id == proId) p.copy(subscriptionStatus = "ACTIVE", graceDaysLeft = 3, reminderSent = false, subscriptionDueDate = "2026-05-15") else p
            })
        }
    }

    fun simulateSubscriptionReminder(proId: String) {
        _state.update { current ->
            current.copy(pros = current.pros.map { p ->
                if (p.id == proId) p.copy(subscriptionStatus = "GRACE_PERIOD", graceDaysLeft = 3, reminderSent = true) else p
            })
        }
    }

    fun simulateSubscriptionFreeze(proId: String) {
        _state.update { current ->
            current.copy(pros = current.pros.map { p ->
                if (p.id == proId) p.copy(subscriptionStatus = "FROZEN") else p
            })
        }
    }

    fun disqualifyPro(proId: String) {
        _state.update { current ->
            current.copy(pros = current.pros.map { p ->
                if (p.id == proId) p.copy(subscriptionStatus = "DISQUALIFIED") else p
            })
        }
    }

    fun toggleUserMode(userId: String) {
        _state.update { current ->
            val updatedUsers = current.users.map { u ->
                if (u.id == userId) {
                    val newMode = if (u.activeMode == "CUSTOMER") "PRO" else "CUSTOMER"
                    u.copy(activeMode = newMode)
                } else u
            }
            val currentUser = updatedUsers.find { it.id == userId }
            val targetScreen = if (currentUser?.activeMode == "PRO") AppScreen.PRO_LEADS else AppScreen.EXPLORE
            current.copy(users = updatedUsers, currentScreen = targetScreen)
        }
    }

    fun confirmBooking(booking: Booking, quoteId: String?, jobId: String?) {
        _state.update { current ->
            val updatedJobs = if (jobId != null) {
                current.jobs.map { j -> if (j.id == jobId) j.copy(status = "BOOKED") else j }
            } else current.jobs

            val updatedQuotes = if (jobId != null && quoteId != null) {
                current.quotes.map { q ->
                    if (q.jobId == jobId) q.copy(status = if (q.id == quoteId) "ACCEPTED" else "DECLINED") else q
                }
            } else current.quotes

            val updatedPros = current.pros.map { p ->
                if (p.id == booking.proId) p.copy(escrowBalanceUgx = p.escrowBalanceUgx + booking.serviceAmountUgx) else p
            }

            current.copy(
                bookings = listOf(booking) + current.bookings,
                jobs = updatedJobs,
                quotes = updatedQuotes,
                pros = updatedPros,
                activeBookingId = booking.id,
                currentScreen = AppScreen.JOB_DETAIL
            )
        }
    }

    fun releaseEscrow(bookingId: String) {
        _state.update { current ->
            val updatedBookings = current.bookings.map { b ->
                if (b.id == bookingId) b.copy(status = "COMPLETED", escrowStatus = "RELEASED") else b
            }
            current.copy(bookings = updatedBookings)
        }
    }

    fun postJob(job: Job) {
        _state.update { current ->
            current.copy(jobs = listOf(job) + current.jobs, currentScreen = AppScreen.EXPLORE)
        }
    }

    fun updateFilters(minRating: Double, maxPrice: Double, reviewSearch: String) {
        _state.update { it.copy(filterRating = minRating, filterMaxPrice = maxPrice, filterReviewSearch = reviewSearch) }
    }

    fun signOut() {
        _state.update { it.copy(currentUserId = null, currentScreen = AppScreen.EXPLORE) }
    }

    fun signIn(phone: String): Boolean {
        val found = _state.value.users.find { it.phone == phone || it.phone.replace("+256", "") == phone.replace("+256", "") }
        if (found != null) {
            _state.update { it.copy(currentUserId = found.id, currentScreen = AppScreen.EXPLORE) }
            return true
        }
        return false
    }

    fun signUp(name: String, phone: String, role: String, division: String, neighborhood: String): User {
        val newUser = User(
            id = "user_" + System.currentTimeMillis(),
            name = name,
            phone = phone,
            role = role,
            activeMode = role,
            division = division,
            neighborhood = neighborhood,
            momoProvider = "MTN",
            momoNumber = phone,
            isVerified = true
        )
        _state.update { it.copy(users = it.users + newUser, currentUserId = newUser.id, currentScreen = AppScreen.EXPLORE) }
        return newUser
    }
}
