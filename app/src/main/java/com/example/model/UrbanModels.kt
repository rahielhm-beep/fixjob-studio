package com.example.model

data class ServiceItem(
    val id: String,
    val categoryId: String,
    val title: String,
    val priceUgx: Double,
    val durationMins: Int,
    val rating: Double,
    val reviewCount: Int,
    val description: String,
    val inclusions: List<String>,
    val exclusions: List<String>,
    val equipmentUsed: List<String>,
    val warrantyInfo: String,
    val imageUrl: String,
    val reviews: List<ServiceReview>
)

data class ServiceReview(
    val author: String,
    val suburb: String,
    val rating: Int,
    val comment: String,
    val timeAgo: String
)

data class Category(
    val id: String,
    val name: String,
    val iconName: String,
    val description: String
)

data class CartItem(
    val serviceItem: ServiceItem,
    var quantity: Int
)

data class BookingItem(
    val id: String,
    val bookingReference: String,
    val items: List<CartItem>,
    val subtotalUgx: Double,
    val discountUgx: Double,
    val totalUgx: Double,
    val suburb: String,
    val address: String,
    val landmark: String,
    val phone: String,
    val date: String,
    val timeSlot: String,
    val paymentMethod: String,
    val status: String, // "Upcoming", "Completed", "Cancelled"
    val assignedPro: AssignedPro,
    val platformCommissionUgx: Double,
    val proPayoutUgx: Double,
    val createdAt: Long = System.currentTimeMillis()
)

data class AssignedPro(
    val name: String,
    val initials: String,
    val specialty: String,
    val rating: Double,
    val jobsCompleted: Int,
    val suburb: String
)

data class ProPartner(
    val id: String,
    val fullName: String,
    val phone: String,
    val category: String,
    val suburb: String,
    val experienceYears: Int,
    val nationalId: String,
    val status: String = "Pending"
)

data class UserSession(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val suburb: String = "Kololo",
    val isPlusMember: Boolean = false
) {
    val isLoggedIn: Boolean get() = name.isNotBlank()
}
