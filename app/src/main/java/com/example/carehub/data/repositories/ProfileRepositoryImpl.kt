package com.example.carehub.data.repositories

import com.example.carehub.data.remote.FirestoreService
import com.example.carehub.domain.models.User
import com.example.carehub.domain.repositories.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val firestoreService: FirestoreService
) : ProfileRepository {

    override suspend fun getUserProfile(uid: String): User {
        if (uid.isBlank()) {
            throw IllegalArgumentException("UID cannot be empty")
        }

        return firestoreService.getUser(uid)
            ?: throw Exception("User not found in Firestore for uid=$uid")
    }

    override suspend fun updatePatientProfile(
        uid: String,
        displayName: String,
        age: Int,
        gender: String,
        medicalHistory: List<String>,
        photoBase64: String
    ): User {
        if (uid.isBlank()) {
            throw IllegalArgumentException("UID cannot be empty")
        }

        firestoreService.updatePatient(
            uid = uid,
            displayName = displayName,
            age = age,
            gender = gender,
            medicalHistory = medicalHistory,
            photoBase64 = photoBase64
        )

        // Always return the newly updated user
        return getUserProfile(uid)
    }

    override suspend fun updateDoctorProfile(
        uid: String,
        displayName: String,
        specialties: List<String>,
        bio: String,
        phone: String,
        photoBase64: String
    ): User {
        if (uid.isBlank()) {
            throw IllegalArgumentException("UID cannot be empty")
        }

        firestoreService.updateDoctor(
            uid = uid,
            displayName = displayName,
            specialties = specialties,
            bio = bio,
            phone = phone,
            photoBase64 = photoBase64
        )

        return getUserProfile(uid)
    }
}
