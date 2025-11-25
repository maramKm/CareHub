package com.example.carehub.domain.usecases.doctor

import com.example.carehub.domain.repositories.DoctorRepository
import javax.inject.Inject

class DeleteServiceUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(serviceId: String): Result<Boolean> {
        return try {
            if (serviceId.isBlank()) {
                return Result.failure(IllegalArgumentException("Service ID is required"))
            }

            val success = repository.deleteService(serviceId)
            Result.success(success)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}