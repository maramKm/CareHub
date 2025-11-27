package com.example.carehub.data.datasources

import android.util.Log
import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Doctor
import com.example.carehub.domain.models.Service
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PatientDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val servicesCollection = firestore.collection("services")


    fun getServiceByIdAsFlow(serviceId: String) = callbackFlow {
        val sub = servicesCollection.document(serviceId)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snap != null && snap.exists()) {
                    val service = snap.toObject(Service::class.java)?.copy(id = snap.id)
                    trySend(service)
                } else {
                    trySend(null)
                }
            }

        awaitClose { sub.remove() }
    }

    suspend fun getAllServices(): List<Service> {
        val snap = firestore.collection("services").get().await()
        return snap.documents.mapNotNull { doc ->
            doc.toObject(Service::class.java)?.copy(id = doc.id)
        }
    }

    suspend fun getServiceById(serviceId: String): Service? {
        val snap = firestore.collection("services").document(serviceId).get().await()
        if (!snap.exists()) return null
        return snap.toObject(Service::class.java)?.copy(id = serviceId)
    }

    suspend fun getDoctorById(doctorId: String): Doctor? {
        val snap = firestore.collection("users").document(doctorId).get().await()
        return snap.toObject(Doctor::class.java)?.copy(id = snap.id)
    }

    suspend fun createAppointment(appointment: Appointment): Appointment {

        var patientName = appointment.patientName
        if (patientName.isNullOrEmpty()) {
            val userSnap = firestore.collection("users")
                .document(appointment.patientId)
                .get()
                .await()

            patientName = userSnap.getString("displayName") ?: ""
        }

        val docRef = firestore.collection("appointments").document()

        val map = mapOf(
            "patientId" to appointment.patientId,
            "patientName" to patientName,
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

        val createdAt = when (val raw = snap.get("createdAt")) {
            is com.google.firebase.Timestamp -> raw.toDate()
            is Long -> Date(raw)
            else -> Date()
        }

        return appointment.copy(
            id = docRef.id,
            createdAt = createdAt,
            patientName = patientName
        )
    }


    suspend fun getAppointmentsForPatient(patientId: String): List<Appointment> {
        val snap = firestore.collection("appointments")
            .whereEqualTo("patientId", patientId)
            .get()
            .await()

        return snap.documents.mapNotNull { doc ->
            try {
                // ✅ Manual deserialization
                val id = doc.id
                val patientIdValue = doc.getString("patientId") ?: ""
                val patientName = doc.getString("patientName") ?: ""
                val doctorId = doc.getString("doctorId") ?: ""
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
                    doctorId = doctorId,
                    doctorName = doctorName,
                    serviceId = serviceId,
                    serviceName = serviceName,
                    dateTime = dateTime,
                    status = status,
                    message = message,
                    createdAt = createdAt
                )
            } catch (e: Exception) {
                Log.e("PatientDataSource", "Error deserializing appointment: ${e.message}")
                null
            }
        }
    }


    suspend fun getAppointmentsForDoctor(doctorId: String): List<Appointment> {
        val snap = firestore.collection("appointments")
            .whereEqualTo("doctorId", doctorId)
            .get()
            .await()

        return snap.documents.mapNotNull { doc ->
            try {
                // ✅ Manual deserialization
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
                Log.e("PatientDataSource", "Error deserializing appointment: ${e.message}")
                null
            }
        }
    }

}