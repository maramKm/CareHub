package com.example.carehub.domain.usecases.doctor

import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.repositories.DoctorRepository
import javax.inject.Inject

class GetMyAppointmentsUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(doctorId: String): List<Appointment> {
        return repository.getAppointmentsForDoctor(doctorId)
    }
}