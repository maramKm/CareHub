package com.example.carehub.domain.usecases.patient

import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.repositories.PatientRepository
import javax.inject.Inject

class GetPatientAppointmentsUseCase @Inject constructor(
    private val repository: PatientRepository
) {
    suspend operator fun invoke(patientId: String): List<Appointment> =
        repository.getAppointmentsForPatient(patientId)
}
