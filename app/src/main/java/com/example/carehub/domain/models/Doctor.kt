package com.example.carehub.domain.models

data class Doctor(
    val id: String = "",
    val displayName: String = "",
    val specialties: List<String> = emptyList(),
    val email: String = "",
    val phone: String = "",
    val bio: String = "",
    val profileImageBase64: String? = null,
    val fcmToken: String? = null,
)
