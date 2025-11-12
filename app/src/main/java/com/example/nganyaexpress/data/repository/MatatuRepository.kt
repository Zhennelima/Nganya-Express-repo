package com.example.nganyaexpress.data.repository

import com.example.nganyaexpress.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import kotlin.math.*

class MatatuRepository {
    
    // Mock data for demonstration
    private val mockDrivers = listOf(
        Driver(
            name = "John Kamau",
            licenseNumber = "DL123456",
            phoneNumber = "+254712345678",
            experience = 5,
            rating = 4.2,
            totalRides = 1250,
            safetyScore = 4.5
        ),
        Driver(
            name = "Mary Wanjiku",
            licenseNumber = "DL789012",
            phoneNumber = "+254723456789",
            experience = 3,
            rating = 4.8,
            totalRides = 890,
            safetyScore = 4.9
        ),
        Driver(
            name = "Peter Mwangi",
            licenseNumber = "DL345678",
            phoneNumber = "+254734567890",
            experience = 7,
            rating = 3.9,
            totalRides = 2100,
            safetyScore = 3.8
        )
    )
    
    private val mockRoutes = listOf(
        Route(
            number = "14",
            name = "Kikuyu - City Centre",
            startPoint = "Kikuyu",
            endPoint = "City Centre",
            stops = listOf(
                RouteStop("1", "Kikuyu Market", -1.2426, 36.6629, 1),
                RouteStop("2", "Kikuyu Hospital", -1.2456, 36.6659, 2),
                RouteStop("3", "Uthiru", -1.2486, 36.6689, 3),
                RouteStop("4", "Kabete", -1.2516, 36.6719, 4),
                RouteStop("5", "City Centre", -1.2546, 36.6749, 5)
            ),
            estimatedDuration = 45,
            fare = 50,
            operatingHours = "5:00 AM - 10:00 PM",
            frequency = 15
        ),
        Route(
            number = "23",
            name = "Kasarani - CBD",
            startPoint = "Kasarani",
            endPoint = "CBD",
            stops = listOf(
                RouteStop("6", "Kasarani Stadium", -1.2126, 36.8929, 1),
                RouteStop("7", "Mwiki", -1.2156, 36.8959, 2),
                RouteStop("8", "Kahawa", -1.2186, 36.8989, 3),
                RouteStop("9", "CBD", -1.2216, 36.9019, 4)
            ),
            estimatedDuration = 30,
            fare = 40,
            operatingHours = "5:30 AM - 9:30 PM",
            frequency = 10
        ),
        Route(
            number = "46",
            name = "Eastleigh - Westlands",
            startPoint = "Eastleigh",
            endPoint = "Westlands",
            stops = listOf(
                RouteStop("10", "Eastleigh Mall", -1.2726, 36.8329, 1),
                RouteStop("11", "Pangani", -1.2756, 36.8359, 2),
                RouteStop("12", "City Centre", -1.2786, 36.8389, 3),
                RouteStop("13", "Westlands", -1.2816, 36.8419, 4)
            ),
            estimatedDuration = 35,
            fare = 60,
            operatingHours = "6:00 AM - 10:30 PM",
            frequency = 12
        )
    )
    
    private val mockMatatus = mutableListOf<Matatu>()
    private val mockLocations = mutableMapOf<String, MatatuLocation>()
    private val mockSafetyReports = mutableListOf<SafetyReport>()
    private val mockRatings = mutableListOf<Rating>()
    private val mockFeedback = mutableListOf<Feedback>()
    private val mockRides = mutableListOf<Ride>()
    
    init {
        // Initialize with some mock matatus
        initializeMockData()
    }
    
    private fun initializeMockData() {
        mockMatatus.clear()
        mockLocations.clear()
        
        // Add matatus for route 14
        repeat(3) { index ->
            val matatu = Matatu(
                routeNumber = "14",
                routeName = "Kikuyu - City Centre",
                operator = "Kikuyu Express",
                capacity = 14,
                currentPassengers = Random.nextInt(5, 13),
                isAvailable = true,
                driverId = mockDrivers[index % mockDrivers.size].id,
                licensePlate = "KAA ${Random.nextInt(100, 1000)}${Random.nextInt('A'.code, 'Z'.code + 1).toChar()}",
                vehicleModel = "Toyota Hiace",
                year = Random.nextInt(2015, 2024)
            )
            mockMatatus.add(matatu)
            
            // Add mock location
            mockLocations[matatu.id] = MatatuLocation(
                matatuId = matatu.id,
                latitude = -1.2426 + (index * 0.01),
                longitude = 36.6629 + (index * 0.01),
                speed = Random.nextDouble(20.0, 51.0),
                direction = Random.nextDouble(0.0, 361.0)
            )
        }
        
        // Add matatus for route 23
        repeat(2) { index ->
            val matatu = Matatu(
                routeNumber = "23",
                routeName = "Kasarani - CBD",
                operator = "Kasarani Transport",
                capacity = 14,
                currentPassengers = Random.nextInt(3, 11),
                isAvailable = true,
                driverId = mockDrivers[(index + 1) % mockDrivers.size].id,
                licensePlate = "KAA ${Random.nextInt(100, 1000)}${Random.nextInt('A'.code, 'Z'.code + 1).toChar()}",
                vehicleModel = "Nissan Urvan",
                year = Random.nextInt(2016, 2023)
            )
            mockMatatus.add(matatu)
            
            mockLocations[matatu.id] = MatatuLocation(
                matatuId = matatu.id,
                latitude = -1.2126 + (index * 0.01),
                longitude = 36.8929 + (index * 0.01),
                speed = Random.nextDouble(25.0, 46.0),
                direction = Random.nextDouble(0.0, 361.0)
            )
        }
    }
    
    fun getAllRoutes(): Flow<List<Route>> = flow {
        emit(mockRoutes)
    }
    
    fun getRouteById(routeId: String): Flow<Route?> = flow {
        emit(mockRoutes.find { it.id == routeId })
    }
    
    fun searchRoutes(query: String): Flow<List<Route>> = flow {
        val filtered = mockRoutes.filter { route ->
            route.name.contains(query, ignoreCase = true) ||
            route.number.contains(query, ignoreCase = true) ||
            route.startPoint.contains(query, ignoreCase = true) ||
            route.endPoint.contains(query, ignoreCase = true)
        }
        emit(filtered)
    }
    
    fun getMatatusForRoute(routeNumber: String): Flow<List<Matatu>> = flow {
        val routeMatatus = mockMatatus.filter { it.routeNumber == routeNumber }
        emit(routeMatatus)
    }
    
    fun getMatatuLocations(): Flow<Map<String, MatatuLocation>> = flow {
        emit(mockLocations)
    }
    
    fun getMatatuLocation(matatuId: String): Flow<MatatuLocation?> = flow {
        emit(mockLocations[matatuId])
    }
    
    fun getArrivalPredictions(stopId: String): Flow<List<ArrivalPrediction>> = flow {
        val predictions = mutableListOf<ArrivalPrediction>()
        
        // Generate mock predictions
        mockMatatus.forEach { matatu ->
            if (mockLocations.containsKey(matatu.id)) {
                val prediction = ArrivalPrediction(
                    stopId = stopId,
                    matatuId = matatu.id,
                    estimatedArrival = System.currentTimeMillis() + Random.nextInt(5, 31) * 60 * 1000L,
                    confidence = Random.nextDouble(0.7, 0.96),
                    delay = Random.nextInt(-5, 11)
                )
                predictions.add(prediction)
            }
        }
        
        emit(predictions.sortedBy { it.estimatedArrival })
    }
    
    fun getNearbyStops(latitude: Double, longitude: Double, radiusKm: Double = 2.0): Flow<List<RouteStop>> = flow {
        val allStops = mockRoutes.flatMap { it.stops }
        val nearbyStops = allStops.filter { stop ->
            val distance = calculateDistance(latitude, longitude, stop.latitude, stop.longitude)
            distance <= radiusKm
        }
        emit(nearbyStops)
    }
    
    // Simulate real-time updates
    fun startRealTimeUpdates(): Flow<Unit> = flow {
        while (true) {
            delay(10000) // Update every 10 seconds
            
            // Simulate matatu movement
            mockLocations.forEach { (matatuId, location) ->
                val newLatitude = location.latitude + (Random.nextDouble() - 0.5) * 0.001
                val newLongitude = location.longitude + (Random.nextDouble() - 0.5) * 0.001
                val newSpeed = (location.speed + (Random.nextDouble() - 0.5) * 10).coerceIn(0.0, 80.0)
                val newDirection = (location.direction + (Random.nextDouble() - 0.5) * 30) % 360
                
                mockLocations[matatuId] = location.copy(
                    latitude = newLatitude,
                    longitude = newLongitude,
                    speed = newSpeed,
                    direction = newDirection,
                    timestamp = System.currentTimeMillis()
                )
            }
            
            emit(Unit)
        }
    }
    
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371.0 // km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }
    
    // Driver-related methods
    fun getAllDrivers(): Flow<List<Driver>> = flow {
        emit(mockDrivers)
    }
    
    fun getDriverById(driverId: String): Flow<Driver?> = flow {
        emit(mockDrivers.find { it.id == driverId })
    }
    
    fun getTopRatedDrivers(): Flow<List<Driver>> = flow {
        emit(mockDrivers.sortedByDescending { it.rating }.take(10))
    }
    
    // Safety reporting methods
    fun submitSafetyReport(report: SafetyReport): Flow<Boolean> = flow {
        mockSafetyReports.add(report)
        emit(true)
    }
    
    fun getSafetyReports(): Flow<List<SafetyReport>> = flow {
        emit(mockSafetyReports.sortedByDescending { it.timestamp })
    }
    
    fun getSafetyReportsByDriver(driverId: String): Flow<List<SafetyReport>> = flow {
        emit(mockSafetyReports.filter { it.driverId == driverId })
    }
    
    fun getSafetyReportsByMatatu(matatuId: String): Flow<List<SafetyReport>> = flow {
        emit(mockSafetyReports.filter { it.matatuId == matatuId })
    }
    
    fun updateReportStatus(reportId: String, status: ReportStatus, adminNotes: String? = null): Flow<Boolean> = flow {
        val reportIndex = mockSafetyReports.indexOfFirst { it.id == reportId }
        if (reportIndex != -1) {
            val report = mockSafetyReports[reportIndex]
            mockSafetyReports[reportIndex] = report.copy(
                status = status,
                adminNotes = adminNotes,
                resolvedAt = if (status == ReportStatus.RESOLVED) System.currentTimeMillis() else null
            )
            emit(true)
        } else {
            emit(false)
        }
    }
    
    // Rating methods
    fun submitRating(rating: Rating): Flow<Boolean> = flow {
        mockRatings.add(rating)
        emit(true)
    }
    
    fun getRatingsByDriver(driverId: String): Flow<List<Rating>> = flow {
        emit(mockRatings.filter { it.driverId == driverId })
    }
    
    fun getRatingsByMatatu(matatuId: String): Flow<List<Rating>> = flow {
        emit(mockRatings.filter { it.matatuId == matatuId })
    }
    
    fun getAverageRating(driverId: String): Flow<Double> = flow {
        val driverRatings = mockRatings.filter { it.driverId == driverId }
        val average = if (driverRatings.isNotEmpty()) {
            driverRatings.map { it.driverRating }.average()
        } else {
            0.0
        }
        emit(average)
    }
    
    // Feedback methods
    fun submitFeedback(feedback: Feedback): Flow<Boolean> = flow {
        mockFeedback.add(feedback)
        emit(true)
    }
    
    fun getFeedbackByDriver(driverId: String): Flow<List<Feedback>> = flow {
        emit(mockFeedback.filter { it.driverId == driverId })
    }
    
    fun getFeedbackByMatatu(matatuId: String): Flow<List<Feedback>> = flow {
        emit(mockFeedback.filter { it.matatuId == matatuId })
    }
    
    // Ride methods
    fun startRide(ride: Ride): Flow<Boolean> = flow {
        mockRides.add(ride)
        emit(true)
    }
    
    fun endRide(rideId: String): Flow<Boolean> = flow {
        val rideIndex = mockRides.indexOfFirst { it.id == rideId }
        if (rideIndex != -1) {
            val ride = mockRides[rideIndex]
            mockRides[rideIndex] = ride.copy(
                status = RideStatus.COMPLETED,
                endTime = System.currentTimeMillis()
            )
            emit(true)
        } else {
            emit(false)
        }
    }
    
    fun getUserRides(userId: String): Flow<List<Ride>> = flow {
        emit(mockRides.filter { it.userId == userId })
    }
    
    fun getActiveRides(): Flow<List<Ride>> = flow {
        emit(mockRides.filter { it.status == RideStatus.ACTIVE })
    }
    
    // Safety alerts
    fun getSafetyAlerts(): Flow<List<SafetyReport>> = flow {
        emit(mockSafetyReports.filter { 
            it.severity == SafetySeverity.HIGH || it.severity == SafetySeverity.CRITICAL 
        })
    }
}
