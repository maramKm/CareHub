package com.example.carehub.domain.models

data class Service(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val imageBase64: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
