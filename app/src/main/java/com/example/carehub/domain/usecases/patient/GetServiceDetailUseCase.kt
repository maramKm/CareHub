package com.example.carehub.domain.usecases.patient

import com.example.carehub.domain.models.Service
import com.example.carehub.domain.repositories.PatientRepository
import javax.inject.Inject

class GetServiceDetailUseCase @Inject constructor(
    private val repository: PatientRepository
) {
    suspend operator fun invoke(serviceId: String): Service? = repository.getServiceById(serviceId)
}
