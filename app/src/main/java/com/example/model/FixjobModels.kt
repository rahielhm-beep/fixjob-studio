package com.example.model

data class User(
    val id: String,
    val name: String,
    val phone: String,
    val role: String, // "CUSTOMER" or "PRO"
    val activeMode: String, // "CUSTOMER" or "PRO"
    val division: String,
    val neighborhood: String,
    val momoProvider: String,
    val momoNumber: String,
    val isVerified: Boolean = true,
    val proId: String? = null
)

data class Service(
    val id: String,
    val title: String,
    val price: Double,
    val unit: String,
    val desc: String
)

data class Review(
    val author: String,
    val neighborhood: String,
    val rating: Int,
    val text: String
)

data class Pro(
    val id: String,
    val userId: String,
    val businessName: String,
    val category: String,
    val bio: String,
    val experienceYears: Int,
    val baseLocation: String,
    val divisions: List<String>,
    val tradeLicenseLabel: String,
    val rating: Double,
    val reviewCount: Int,
    val baseRateUgx: Double,
    val rateLabel: String,
    val isAvailable: Boolean,
    val availableBalanceUgx: Double,
    val escrowBalanceUgx: Double,
    val avgResponseMins: Int,
    val quotesSentBaseline: Int,
    val jobsWonBaseline: Int,
    val unlockedJobIds: List<String>,
    val workPhoto: String,
    val services: List<Service>,
    val reviews: List<Review>,
    val subscriptionStatus: String = "ACTIVE", // "ACTIVE", "GRACE_PERIOD", "FROZEN", "DISQUALIFIED"
    val subscriptionFeeUgx: Double = 20000.0,
    val subscriptionDueDate: String = "2026-04-15",
    val graceDaysLeft: Int = 3,
    val reminderSent: Boolean = false
)

data class Job(
    val id: String,
    val customerId: String,
    val customerName: String,
    val category: String,
    val title: String,
    val description: String,
    val division: String,
    val neighborhood: String,
    val timing: String,
    val budgetUgx: Double,
    val targetProId: String? = null,
    val status: String = "OPEN", // "OPEN", "BOOKED", "COMPLETED"
    val createdAt: Long = System.currentTimeMillis()
)

data class Quote(
    val id: String,
    val jobId: String,
    val proId: String,
    val amountUgx: Double,
    val arrivalEta: String,
    val warranty: String,
    val note: String,
    val status: String = "PENDING", // "PENDING", "ACCEPTED", "DECLINED"
    val responseMinutes: Int = 15,
    val leadCostUgx: Double = 6000.0,
    val createdAt: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val text: String,
    val time: String
)

data class Booking(
    val id: String,
    val customerId: String,
    val customerName: String,
    val customerPhone: String,
    val proId: String,
    val title: String,
    val scheduledDate: String,
    val scheduledTime: String,
    val address: String,
    val landmarkNote: String,
    val serviceAmountUgx: Double,
    val escrowFeeUgx: Double,
    val totalAmountUgx: Double,
    val momoProvider: String,
    val momoPhone: String,
    val status: String = "BOOKED", // "BOOKED", "EN_ROUTE", "IN_PROGRESS", "PENDING_CONFIRMATION", "COMPLETED"
    val escrowStatus: String = "HELD", // "HELD", "RELEASED"
    val reviewed: Boolean = false,
    val messages: List<ChatMessage> = emptyList()
)

data class WalletTx(
    val id: String,
    val proId: String,
    val type: String,
    val amountUgx: Double,
    val title: String,
    val meta: String
)
