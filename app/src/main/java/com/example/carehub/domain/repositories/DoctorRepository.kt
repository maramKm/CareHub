package com.example.carehub.domain.repositories

import com.example.carehub.domain.models.*

interface DoctorRepository {
    suspend fun getAppointmentsForDoctor(doctorId: String): List<Appointment>
    suspend fun updateAppointmentStatus(appointmentId: String, status: String): Appointment
    suspend fun getServicesForDoctor(doctorId: String): List<Service>
    suspend fun createService(service: Service): Service
    suspend fun updateService(service: Service): Service
    suspend fun deleteService(serviceId: String): Boolean
    suspend fun getDoctorStats(doctorId: String): DoctorStats
    suspend fun getPatientById(patientId: String): User?

}

