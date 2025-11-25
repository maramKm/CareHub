package com.example.carehub.domain.usecases.doctor

import com.example.carehub.domain.models.Service
import com.example.carehub.domain.repositories.DoctorRepository
import javax.inject.Inject

class CreateServiceUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(service: Service): Result<Service> {
        return try {
            // Validate service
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
            if (service.doctorId.isBlank()) {
                return Result.failure(IllegalArgumentException("Doctor ID is required"))
            }

            val createdService = repository.createService(service)
            Result.success(createdService)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}