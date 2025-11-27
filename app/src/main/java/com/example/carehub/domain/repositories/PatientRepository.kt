package com.example.carehub.domain.repositories

import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Service
import com.example.carehub.domain.models.Doctor

interface PatientRepository {

    // Services
    suspend fun getAllServices(): List<Service>
    suspend fun getServiceById(serviceId: String): Service?

    fun getServiceByIdAsFlow(serviceId: String): kotlinx.coroutines.flow.Flow<Service?>

    // Doctors
    suspend fun getDoctorById(doctorId: String): Doctor?
    suspend fun getDoctorsByService(serviceId: String): List<Doctor>

    // Appointments
    suspend fun createAppointment(appointment: Appointment): Appointment
    suspend fun getAppointmentsForPatient(patientId: String): List<Appointment>
    suspend fun getAppointmentsForDoctor(doctorId: String): List<Appointment>
}
