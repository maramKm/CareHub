package com.example.carehub.data.repositories

import android.util.Log
import com.example.carehub.data.datasources.PatientDataSource
import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Service
import com.example.carehub.domain.models.Doctor
import com.example.carehub.domain.repositories.PatientRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PatientRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val dataSource: PatientDataSource,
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

        return snap.documents.mapNotNull { doc ->
            doc.toObject(Service::class.java)?.copy(id = doc.id)
        }
    }

    override suspend fun getServiceById(serviceId: String): Service? {
        requireAuth()
        val doc = firestore.collection("services").document(serviceId).get().await()

        if (!doc.exists()) return null

        return doc.toObject(Service::class.java)?.copy(id = serviceId)
    }

    override fun getServiceByIdAsFlow(serviceId: String) =
        dataSource.getServiceByIdAsFlow(serviceId)

    // --------------------
    // DOCTOR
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
        val service = getServiceById(serviceId) ?: return emptyList()
        val doctor = getDoctorById(service.doctorId)
        return doctor?.let { listOf(it) } ?: emptyList()
    }

    // --------------------
    // APPOINTMENTS
    // --------------------
    override suspend fun createAppointment(appointment: Appointment): Appointment {
        // Fetch patient name if not provided
        var patientName = appointment.patientName
        if (patientName.isNullOrEmpty()) {
            val userSnap = firestore.collection("users")
                .document(appointment.patientId)
                .get()
                .await()

            patientName = userSnap.getString("displayName") ?: ""
        }

        val docRef = firestore.collection("appointments").document()

        val data = mapOf(
            "patientId" to appointment.patientId,
            "patientName" to patientName,  // ✅ Use fetched value
            "doctorId" to appointment.doctorId,
            "doctorName" to appointment.doctorName,
            "serviceId" to appointment.serviceId,
            "serviceName" to appointment.serviceName,
            "dateTime" to appointment.dateTime,
            "status" to appointment.status,
            "message" to appointment.message,
            "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )

        docRef.set(data).await()

        val snap = docRef.get().await()
        val createdAt = snap.getTimestamp("createdAt")?.toDate() ?: Date()

        return appointment.copy(
            id = docRef.id,
            createdAt = createdAt,
            patientName = patientName  // ✅ Return fetched value
        )
    }

    override suspend fun getAppointmentsForPatient(patientId: String): List<Appointment> {
        val snap = firestore.collection("appointments")
            .whereEqualTo("patientId", patientId)
            .get()
            .await()

        return snap.documents.mapNotNull { doc ->
            try {
                val id = doc.id
                val patientIdValue = doc.getString("patientId") ?: ""
                val patientName = doc.getString("patientName") ?: ""
                val doctorIdValue = doc.getString("doctorId") ?: ""
                val doctorName = doc.getString("doctorName") ?: ""
                val serviceId = doc.getString("serviceId") ?: ""
                val serviceName = doc.getString("serviceName") ?: ""
                val status = doc.getString("status") ?: "pending"
                val message = doc.getString("message")

                val dateTime = when (val raw = doc.get("dateTime")) {
                    is com.google.firebase.Timestamp -> raw.toDate()
                    is Long -> Date(raw)
                    is Date -> raw
                    else -> Date()
                }

                val createdAt = when (val raw = doc.get("createdAt")) {
                    is com.google.firebase.Timestamp -> raw.toDate()
                    is Long -> Date(raw)
                    is Date -> raw
                    else -> Date()
                }

                Appointment(
                    id = id,
                    patientId = patientIdValue,
                    patientName = patientName,
                    doctorId = doctorIdValue,
                    doctorName = doctorName,
                    serviceId = serviceId,
                    serviceName = serviceName,
                    dateTime = dateTime,
                    status = status,
                    message = message,
                    createdAt = createdAt
                )
            } catch (e: Exception) {
                Log.e("PatientRepository", "Error deserializing appointment: ${e.message}")
                null
            }
        }
    }

    override suspend fun getAppointmentsForDoctor(doctorId: String): List<Appointment> {
        val snap = firestore.collection("appointments")
            .whereEqualTo("doctorId", doctorId)
            .get()
            .await()

        return snap.documents.mapNotNull { doc ->
            try {
                val id = doc.id
                val patientId = doc.getString("patientId") ?: ""
                val patientName = doc.getString("patientName") ?: ""
                val doctorIdValue = doc.getString("doctorId") ?: ""
                val doctorName = doc.getString("doctorName") ?: ""
                val serviceId = doc.getString("serviceId") ?: ""
                val serviceName = doc.getString("serviceName") ?: ""
                val status = doc.getString("status") ?: "pending"
                val message = doc.getString("message")

                val dateTime = when (val raw = doc.get("dateTime")) {
                    is com.google.firebase.Timestamp -> raw.toDate()
                    is Long -> Date(raw)
                    is Date -> raw
                    else -> Date()
                }

                val createdAt = when (val raw = doc.get("createdAt")) {
                    is com.google.firebase.Timestamp -> raw.toDate()
                    is Long -> Date(raw)
                    is Date -> raw
                    else -> Date()
                }

                Appointment(
                    id = id,
                    patientId = patientId,
                    patientName = patientName,
                    doctorId = doctorIdValue,
                    doctorName = doctorName,
                    serviceId = serviceId,
                    serviceName = serviceName,
                    dateTime = dateTime,
                    status = status,
                    message = message,
                    createdAt = createdAt
                )
            } catch (e: Exception) {
                Log.e("PatientRepository", "Error deserializing appointment: ${e.message}")
                null
            }
        }
    }
}
