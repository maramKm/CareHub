package com.example.carehub.domain.repositories

import com.example.carehub.domain.models.User

interface ProfileRepository {

    suspend fun getUserProfile(uid: String): User

    suspend fun updatePatientProfile(
        uid: String,
        displayName: String,
        age: Int,
        gender: String,
        medicalHistory: List<String>,
        photoBase64: String
    ): User

    suspend fun updateDoctorProfile(
        uid: String,
        displayName: String,
        specialties: List<String>,
        bio: String,
        phone: String,
        photoBase64: String
    ): User
}