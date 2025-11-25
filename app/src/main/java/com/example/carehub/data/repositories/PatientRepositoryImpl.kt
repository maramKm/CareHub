package com.example.carehub.data.repositories

import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Service
import com.example.carehub.domain.models.Doctor
import com.example.carehub.domain.repositories.PatientRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PatientRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : PatientRepository {
    private fun requireAuth(): String =
        FirebaseAuth.getInstance().currentUser?.uid
            ?: throw Exception("User not authenticated")

    // Services
    override suspend fun getAllServices(): List<Service> {
        requireAuth()
        val snap = firestore.collection("services").get().await()
        return snap.documents.mapNotNull { it.toObject(Service::class.java)?.copy(id = it.id) }
    }

    override suspend fun getServiceById(serviceId: String): Service? {
        val snap = firestore.collection("services").document(serviceId).get().await()
        return snap.toObject(Service::class.java)?.copy(id = serviceId)
    }

    // Doctors
    override suspend fun getDoctorById(doctorId: String): Doctor? {
        val snap = firestore.collection("doctors").document(doctorId).get().await()
        return snap.toObject(Doctor::class.java)?.copy(id = doctorId)
    }
    override suspend fun getDoctorsByService(serviceId: String): List<Doctor> {
        val snap = firestore.collection("doctors")
            .whereArrayContains("specialties", serviceId)
            .get()
            .await()

        return snap.documents.mapNotNull { it.toObject(Doctor::class.java)?.copy(id = it.id) }
    }


    // Appointments
    override suspend fun createAppointment(appointment: Appointment): Appointment {
        val docRef = firestore.collection("appointments").document()
        val map = mapOf(
            "patientId" to appointment.patientId,
            "doctorId" to appointment.doctorId,
            "doctorName" to appointment.doctorName,
            "serviceId" to appointment.serviceId,
            "dateTime" to appointment.dateTime,
            "status" to appointment.status,
            "message" to appointment.message,
            "createdAt" to FieldValue.serverTimestamp()
        )
        docRef.set(map).await()
        return appointment.copy(id = docRef.id)
    }

    override suspend fun getAppointmentsForPatient(patientId: String): List<Appointment> {
        val snap = firestore.collection("appointments")
            .whereEqualTo("patientId", patientId)
            .get().await()
        return snap.documents.mapNotNull { it.toObject(Appointment::class.java)?.copy(id = it.id) }
    }

    override suspend fun getAppointmentsForDoctor(doctorId: String): List<Appointment> {
        val snap = firestore.collection("appointments")
            .whereEqualTo("doctorId", doctorId)
            .get().await()
        return snap.documents.mapNotNull { it.toObject(Appointment::class.java)?.copy(id = it.id) }
    }
}
