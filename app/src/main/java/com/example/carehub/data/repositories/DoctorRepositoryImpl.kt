package com.example.carehub.data.repositories

import com.example.carehub.data.remote.FirestoreService
import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Service
import com.example.carehub.domain.repositories.DoctorRepository
import com.example.carehub.domain.models.DoctorStats
import com.example.carehub.domain.models.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DoctorRepositoryImpl @Inject constructor(
    private val firestore: FirestoreService
) : DoctorRepository {

    override suspend fun getAppointmentsForDoctor(doctorId: String): List<Appointment> {
        return firestore.getAppointmentsForDoctor(doctorId)
    }

    override suspend fun updateAppointmentStatus(appointmentId: String, status: String): Appointment {
        return firestore.updateAppointmentStatus(appointmentId, status)
    }

    override suspend fun getServicesForDoctor(doctorId: String): List<Service> {
        return firestore.getServicesForDoctor(doctorId)
    }

    override suspend fun createService(service: Service): Service {
        return firestore.createService(service)
    }

    override suspend fun updateService(service: Service): Service {
        return firestore.updateService(service)
    }

    override suspend fun deleteService(serviceId: String): Boolean {
        return firestore.deleteService(serviceId)
    }

    override suspend fun getDoctorStats(doctorId: String): DoctorStats {
        val appointments = firestore.getAppointmentsForDoctor(doctorId)
        val services = firestore.getServicesForDoctor(doctorId)

        return DoctorStats(
            totalAppointments = appointments.size,
            pendingAppointments = appointments.count { it.status == "pending" },
            acceptedAppointments = appointments.count { it.status == "accepted" },
            rejectedAppointments = appointments.count { it.status == "rejected" },
            totalServices = services.size
        )
    }

    override suspend fun getPatientById(patientId: String): User? {
        return firestore.getPatientById(patientId)
    }
}