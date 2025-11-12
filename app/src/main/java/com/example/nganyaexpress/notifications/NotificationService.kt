package com.example.nganyaexpress.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.nganyaexpress.R
import com.example.nganyaexpress.data.model.SafetyReport
import com.example.nganyaexpress.data.model.SafetySeverity

class NotificationService(private val context: Context) {
    
    companion object {
        private const val CHANNEL_ID_SAFETY = "safety_alerts"
        private const val CHANNEL_ID_ARRIVAL = "arrival_updates"
        private const val CHANNEL_ID_GENERAL = "general_notifications"
        
        private const val NOTIFICATION_ID_SAFETY = 1001
        private const val NOTIFICATION_ID_ARRIVAL = 1002
        private const val NOTIFICATION_ID_GENERAL = 1003
    }
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            // Safety Alerts Channel
            val safetyChannel = NotificationChannel(
                CHANNEL_ID_SAFETY,
                "Safety Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical safety alerts and emergency notifications"
                enableVibration(true)
                enableLights(true)
            }
            
            // Arrival Updates Channel
            val arrivalChannel = NotificationChannel(
                CHANNEL_ID_ARRIVAL,
                "Arrival Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Matatu arrival notifications and tracking updates"
            }
            
            // General Notifications Channel
            val generalChannel = NotificationChannel(
                CHANNEL_ID_GENERAL,
                "General Notifications",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "General app notifications and updates"
            }
            
            notificationManager.createNotificationChannels(
                listOf(safetyChannel, arrivalChannel, generalChannel)
            )
        }
    }
    
    fun showSafetyAlert(report: SafetyReport) {
        val title = when (report.severity) {
            SafetySeverity.CRITICAL -> "🚨 CRITICAL SAFETY ALERT"
            SafetySeverity.HIGH -> "⚠️ HIGH PRIORITY ALERT"
            SafetySeverity.MEDIUM -> "⚠️ Safety Concern"
            SafetySeverity.LOW -> "ℹ️ Safety Notice"
        }
        
        val priority = when (report.severity) {
            SafetySeverity.CRITICAL -> NotificationCompat.PRIORITY_MAX
            SafetySeverity.HIGH -> NotificationCompat.PRIORITY_HIGH
            SafetySeverity.MEDIUM -> NotificationCompat.PRIORITY_DEFAULT
            SafetySeverity.LOW -> NotificationCompat.PRIORITY_LOW
        }
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_SAFETY)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(getReportTypeDisplayName(report.reportType))
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("${getReportTypeDisplayName(report.reportType)}\n\n${report.description}"))
            .setPriority(priority)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID_SAFETY, notification)
        }
    }
    
    fun showArrivalNotification(matatuNumber: String, stopName: String, estimatedTime: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ARRIVAL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Matatu ${matatuNumber} Arriving")
            .setContentText("Expected at $stopName in $estimatedTime")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Matatu ${matatuNumber} is expected to arrive at $stopName in approximately $estimatedTime"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID_ARRIVAL, notification)
        }
    }
    
    fun showGeneralNotification(title: String, message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_GENERAL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID_GENERAL, notification)
        }
    }
    
    fun showDriverRatingReminder(driverName: String, routeNumber: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_GENERAL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Rate Your Ride")
            .setContentText("How was your experience with driver $driverName on route $routeNumber?")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Please take a moment to rate your recent ride with driver $driverName on route $routeNumber. Your feedback helps improve service quality."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID_GENERAL, notification)
        }
    }
    
    private fun getReportTypeDisplayName(type: com.example.nganyaexpress.data.model.SafetyReportType): String {
        return when (type) {
            com.example.nganyaexpress.data.model.SafetyReportType.SPEEDING -> "Speeding Violation"
            com.example.nganyaexpress.data.model.SafetyReportType.RECKLESS_DRIVING -> "Reckless Driving"
            com.example.nganyaexpress.data.model.SafetyReportType.OVERLOADING -> "Vehicle Overloading"
            com.example.nganyaexpress.data.model.SafetyReportType.HARASSMENT -> "Harassment Report"
            com.example.nganyaexpress.data.model.SafetyReportType.THEFT -> "Theft Incident"
            com.example.nganyaexpress.data.model.SafetyReportType.ACCIDENT -> "Accident Report"
            com.example.nganyaexpress.data.model.SafetyReportType.BREAKDOWN -> "Vehicle Breakdown"
            com.example.nganyaexpress.data.model.SafetyReportType.OTHER -> "Other Safety Concern"
        }
    }
}
