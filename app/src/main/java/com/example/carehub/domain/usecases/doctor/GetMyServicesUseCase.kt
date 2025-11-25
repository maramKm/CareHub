package com.example.carehub.domain.usecases.doctor

import com.example.carehub.domain.models.Service
import com.example.carehub.domain.repositories.DoctorRepository
import javax.inject.Inject

class GetMyServicesUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(doctorId: String): List<Service> {
        return repository.getServicesForDoctor(doctorId)
    }
}