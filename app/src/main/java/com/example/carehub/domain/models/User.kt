package com.example.carehub.domain.models

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "",
    val isActive: Boolean = true,
    val photoBase64: String = "",

    //doctor
    val specialties: List<String> = emptyList(), // ex: ["dentiste", "yeux"]
    val bio: String = "",
    val phone: String = "",

    // Infos patient
    val age: Int? = null,
    val gender: String? = null,
    val medicalHistory: List<String>? = null,

    )