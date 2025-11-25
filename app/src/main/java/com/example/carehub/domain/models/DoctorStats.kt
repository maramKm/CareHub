package com.example.carehub.domain.models

data class DoctorStats(
    val totalAppointments: Int = 0,
    val pendingAppointments: Int = 0,
    val acceptedAppointments: Int = 0,
    val rejectedAppointments: Int = 0,
    val totalServices: Int = 0
)
