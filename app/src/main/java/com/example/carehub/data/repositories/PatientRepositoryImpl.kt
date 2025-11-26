package com.example.carehub.data.repositories

import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Service
import com.example.carehub.domain.models.Doctor
import com.example.carehub.domain.repositories.PatientRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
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

    // --------------------
    // SERVICES
    // --------------------
    override suspend fun getAllServices(): List<Service> {
        requireAuth()
        val snap = firestore.collection("services").get().await()
        return snap.documents.mapNotNull { it.toObject(Service::class.java)?.copy(id = it.id) }
    }

    override suspend fun getServiceById(serviceId: String): Service? {
        requireAuth()
        val doc = firestore.collection("services").document(serviceId).get().await()
        return doc.toObject(Service::class.java)?.copy(id = serviceId)
    }

    // --------------------
    // DOCTOR (FIXED)
    // --------------------
    override suspend fun getDoctorById(doctorId: String): Doctor? {
        val doc = firestore.collection("users").document(doctorId).get().await()
        if (!doc.exists()) return null

        return Doctor(
            id = doctorId,
            displayName = doc.getString("displayName") ?: "",
            email = doc.getString("email") ?: "",
            specialties = doc.get("specialties") as? List<String> ?: emptyList(),
            bio = doc.getString("bio") ?: "",
            phone = doc.getString("phone") ?: "",
            profileImageBase64 = doc.getString("photoBase64")
        )
    }

    override suspend fun getDoctorsByService(serviceId: String): List<Doctor> {
        // 1. get service
        val service = getServiceById(serviceId) ?: return emptyList()

        // 2. doctorId from service
        val doctor = getDoctorById(service.doctorId)

        return doctor?.let { listOf(it) } ?: emptyList()
    }

    // --------------------
    // APPOINTMENTS
    // --------------------
    override suspend fun createAppointment(appointment: Appointment): Appointment {
        val docRef = firestore.collection("appointments").document()

        val data = mapOf(
            "patientId" to appointment.patientId,
            "doctorId" to appointment.doctorId,
            "serviceId" to appointment.serviceId,
            "dateTime" to appointment.dateTime,
            "status" to appointment.status,
            "message" to appointment.message,
            "doctorName" to appointment.doctorName, // matches your model
            "createdAt" to System.currentTimeMillis()
        )

        docRef.set(data).await()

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
