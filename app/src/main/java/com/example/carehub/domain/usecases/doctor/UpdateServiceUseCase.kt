package com.example.carehub.domain.usecases.doctor

import com.example.carehub.domain.models.Service
import com.example.carehub.domain.repositories.DoctorRepository
import javax.inject.Inject

class UpdateServiceUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(service: Service): Result<Service> {
        return try {
            // Validate service
            if (service.id.isBlank()) {
                return Result.failure(IllegalArgumentException("Service ID is required"))
            }
            if (service.title.isBlank()) {
                return Result.failure(IllegalArgumentException("Service title is required"))
            }
            if (service.description.isBlank()) {
                return Result.failure(IllegalArgumentException("Service description is required"))
            }
            if (service.category.isBlank()) {
                return Result.failure(IllegalArgumentException("Service category is required"))
            }
            if (service.price <= 0) {
                return Result.failure(IllegalArgumentException("Service price must be greater than 0"))
            }

            val updatedService = repository.updateService(service)
            Result.success(updatedService)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}