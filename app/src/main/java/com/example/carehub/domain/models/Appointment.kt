package com.example.carehub.domain.models

import java.util.Date

data class Appointment(
    val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val dateTime: Date = Date(),
    val status: String = "pending", // pending / accepted / rejected
    val message: String? = null,
    val createdAt: Date = Date()
)
