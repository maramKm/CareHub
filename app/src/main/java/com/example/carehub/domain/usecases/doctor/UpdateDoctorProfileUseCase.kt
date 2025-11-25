package com.example.carehub.domain.usecases.doctor

import com.example.carehub.domain.models.Doctor
import com.example.carehub.domain.repositories.ProfileRepository
import javax.inject.Inject

class UpdateDoctorProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(doctor: Doctor): Doctor {

        require(doctor.displayName.isNotBlank()) { "Name is required" }
        require(doctor.email.isNotBlank()) { "Email is required" }

        val updatedUser = repository.updateDoctorProfile(
            uid = doctor.id,
            displayName = doctor.displayName,
            specialties = doctor.specialties,
            bio = doctor.bio ?: "",
            phone = doctor.phone ?: "",
            photoBase64 = doctor.profileImageBase64 ?: ""
        )

        // Retourner un Doctor (si User doit être converti)
        return doctor.copy(
            displayName = updatedUser.displayName,
            specialties = updatedUser.specialties ?: doctor.specialties,
            bio = updatedUser.bio ?: doctor.bio,
            phone = updatedUser.phone ?: doctor.phone,
            profileImageBase64 = updatedUser.photoBase64 ?: doctor.profileImageBase64
        )
    }
}
