package com.example.nganyaexpress.data.model

import java.util.UUID

data class Matatu(
    val id: String = UUID.randomUUID().toString(),
    val routeNumber: String,
    val routeName: String,
    val operator: String,
    val capacity: Int,
    val currentPassengers: Int,
    val isAvailable: Boolean,
    val driverId: String? = null,
    val licensePlate: String? = null,
    val vehicleModel: String? = null,
    val year: Int? = null,
    val lastUpdated: Long = System.currentTimeMillis()
)

data class MatatuLocation(
    val matatuId: String,
    val latitude: Double,
    val longitude: Double,
    val speed: Double, // km/h
    val direction: Double, // degrees
    val timestamp: Long = System.currentTimeMillis()
)

data class Route(
    val id: String = UUID.randomUUID().toString(),
    val number: String,
    val name: String,
    val startPoint: String,
    val endPoint: String,
    val stops: List<RouteStop>,
    val estimatedDuration: Int, // minutes
    val fare: Int, // in KES
    val operatingHours: String,
    val frequency: Int // minutes between matatus
)

data class RouteStop(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val sequence: Int
)

data class ArrivalPrediction(
    val stopId: String,
    val matatuId: String,
    val estimatedArrival: Long, // timestamp
    val confidence: Double, // 0.0 to 1.0
    val delay: Int // minutes delay from schedule
)

data class UserFavorite(
    val id: String = UUID.randomUUID().toString(),
    val routeId: String,
    val stopId: String,
    val name: String,
    val addedAt: Long = System.currentTimeMillis()
)

data class Driver(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val licenseNumber: String,
    val phoneNumber: String,
    val experience: Int, // years
    val rating: Double = 0.0,
    val totalRides: Int = 0,
    val safetyScore: Double = 5.0,
    val isActive: Boolean = true,
    val profileImageUrl: String? = null,
    val joinedDate: Long = System.currentTimeMillis()
)

data class SafetyReport(
    val id: String = UUID.randomUUID().toString(),
    val reporterId: String, // User ID who reported
    val matatuId: String,
    val driverId: String,
    val routeId: String,
    val reportType: SafetyReportType,
    val description: String,
    val severity: SafetySeverity,
    val location: MatatuLocation,
    val timestamp: Long = System.currentTimeMillis(),
    val status: ReportStatus = ReportStatus.PENDING,
    val adminNotes: String? = null,
    val resolvedAt: Long? = null
)

enum class SafetyReportType {
    SPEEDING,
    RECKLESS_DRIVING,
    OVERLOADING,
    HARASSMENT,
    THEFT,
    ACCIDENT,
    BREAKDOWN,
    OTHER
}

enum class SafetySeverity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

enum class ReportStatus {
    PENDING,
    UNDER_REVIEW,
    RESOLVED,
    DISMISSED
}

data class Rating(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val matatuId: String,
    val driverId: String,
    val routeId: String,
    val driverRating: Int, // 1-5 stars
    val matatuRating: Int, // 1-5 stars
    val cleanlinessRating: Int, // 1-5 stars
    val punctualityRating: Int, // 1-5 stars
    val safetyRating: Int, // 1-5 stars
    val comment: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val rideId: String? = null
)

data class Feedback(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val matatuId: String,
    val driverId: String,
    val routeId: String,
    val feedbackType: FeedbackType,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isAnonymous: Boolean = false
)

enum class FeedbackType {
    COMPLIMENT,
    COMPLAINT,
    SUGGESTION,
    GENERAL
}

data class Ride(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val matatuId: String,
    val driverId: String,
    val routeId: String,
    val startStop: String,
    val endStop: String,
    val startTime: Long,
    val endTime: Long? = null,
    val fare: Int,
    val status: RideStatus = RideStatus.ACTIVE,
    val hasRated: Boolean = false,
    val hasReported: Boolean = false
)

enum class RideStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED
}