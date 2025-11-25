package com.example.carehub.domain.usecases.doctor

import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.repositories.DoctorRepository
import javax.inject.Inject

class UpdateAppointmentStatusUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(appointmentId: String, status: String): Result<Appointment> {
        return try {
            // Validate status
            if (status !in listOf("pending", "accepted", "rejected")) {
                return Result.failure(IllegalArgumentException("Invalid status: $status"))
            }

            val appointment = repository.updateAppointmentStatus(appointmentId, status)
            Result.success(appointment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}