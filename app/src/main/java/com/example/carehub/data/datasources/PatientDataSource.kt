package com.example.carehub.data.datasources

import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Doctor
import com.example.carehub.domain.models.Service
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PatientDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    // Services
    suspend fun getAllServices(): List<Service> {
        val snap = firestore.collection("services").get().await()
        return snap.documents.mapNotNull { it.toObject(Service::class.java)?.copy(id = it.id) }
    }

    suspend fun getServiceById(serviceId: String): Service? {
        val snap = firestore.collection("services").document(serviceId).get().await()
        return snap.toObject(Service::class.java)?.copy(id = snap.id)
    }


    // Doctors
    suspend fun getDoctorById(doctorId: String): Doctor? {
        val snap = firestore.collection("users").document(doctorId).get().await()
        return snap.toObject(Doctor::class.java)?.copy(id = snap.id)
    }

    // Appointments
    suspend fun createAppointment(appointment: Appointment): Appointment {
        val docRef = firestore.collection("appointments").document()
        val map = mapOf(
            "patientId" to appointment.patientId,
            "patientName" to appointment.patientName,
            "doctorId" to appointment.doctorId,
            "doctorName" to appointment.doctorName,
            "serviceId" to appointment.serviceId,
            "serviceName" to appointment.serviceName,
            "dateTime" to appointment.dateTime,
            "status" to appointment.status,
            "message" to appointment.message,
            "createdAt" to FieldValue.serverTimestamp()
        )

        docRef.set(map).await()
        val snap = docRef.get().await()
        return snap.toObject(Appointment::class.java)!!.copy(id = docRef.id)
    }

    suspend fun getAppointmentsForPatient(patientId: String): List<Appointment> {
        val snap = firestore.collection("appointments")
            .whereEqualTo("patientId", patientId)
            .get().await()
        return snap.documents.mapNotNull { doc ->
            val appt = doc.toObject(Appointment::class.java) ?: return@mapNotNull null

            appt.copy(
                id = doc.id,
                createdAt = (doc.getTimestamp("createdAt")?.toDate() ?: appt.createdAt),
                dateTime = (doc.getTimestamp("dateTime")?.toDate() ?: appt.dateTime)
            )
        }

    }

    suspend fun getAppointmentsForDoctor(doctorId: String): List<Appointment> {
        val snap = firestore.collection("appointments")
            .whereEqualTo("doctorId", doctorId)
            .get().await()
        return snap.documents.mapNotNull { it.toObject(Appointment::class.java)?.copy(id = it.id) }
    }
}
