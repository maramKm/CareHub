package com.example.carehub.domain.models

data class AppointmentNotification(
    val id: String = "",
    val appointmentId: String = "",
    val doctorId: String = "",
    val patientName: String = "",
    val serviceName: String = "",
    val message: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)