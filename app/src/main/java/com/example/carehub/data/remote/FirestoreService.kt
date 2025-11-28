package com.example.carehub.data.remote

import android.util.Log
import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Service
import com.example.carehub.domain.models.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreService @Inject constructor(
    private val firestore: FirebaseFirestore,
) {

    suspend fun saveUser(user: User) {
        firestore.collection("users")
            .document(user.uid)
            .set(user)
            .await()
    }

    suspend fun getUser(uid: String): User? {
        return firestore.collection("users")
            .document(uid)
            .get()
            .await()
            .toObject(User::class.java)
    }

    suspend fun updateDoctor(
        uid: String,
        displayName: String,
        specialties: List<String>,
        bio: String,
        phone: String,
        photoBase64: String
    ) {
        firestore.collection("users")
            .document(uid)
            .update(
                mapOf(
                    "displayName" to displayName,
                    "specialties" to specialties,
                    "bio" to bio,
                    "phone" to phone,
                    "photoBase64" to photoBase64
                )
            )
            .await()
    }

    suspend fun updatePatient(
        uid: String,
        displayName: String,
        age: Int,
        gender: String,
        medicalHistory: List<String>,
        photoBase64: String
    ) {
        firestore.collection("users")
            .document(uid)
            .update(
                mapOf(
                    "displayName" to displayName,
                    "age" to age,
                    "gender" to gender,
                    "medicalHistory" to medicalHistory,
                    "photoBase64" to photoBase64
                )
            )
            .await()
    }

    suspend fun getMyServices(doctorId: String): List<Service> {
        return firestore.collection("services")
            .whereEqualTo("doctorId", doctorId)
            .get()
            .await()
            .documents.mapNotNull { doc ->
                doc.toObject(Service::class.java)?.copy(id = doc.id)
            }
    }

    suspend fun getMyAppointments(doctorId: String): List<Appointment> {
        return getAppointmentsForDoctor(doctorId)
    }


    // DOCTOR APPOINTMENTS
    suspend fun getAppointmentsForDoctor(doctorId: String): List<Appointment> {
        return try {
            val snapshot = firestore.collection("appointments")
                .whereEqualTo("doctorId", doctorId)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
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
                    Log.e("FirestoreService", "Error deserializing appointment: ${e.message}")
                    null
                }
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: String): Appointment {
        return try {
            // Update status
            firestore.collection("appointments")
                .document(appointmentId)
                .update("status", status)
                .await()

            // Get updated appointment
            val doc = firestore.collection("appointments")
                .document(appointmentId)
                .get()
                .await()

            val appointment = try {
                val id = doc.id
                val patientId = doc.getString("patientId") ?: ""
                val patientName = doc.getString("patientName") ?: ""
                val doctorId = doc.getString("doctorId") ?: ""
                val doctorName = doc.getString("doctorName") ?: ""
                val serviceId = doc.getString("serviceId") ?: ""
                val serviceName = doc.getString("serviceName") ?: ""
                val statusValue = doc.getString("status") ?: "pending"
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
                    doctorId = doctorId,
                    doctorName = doctorName,
                    serviceId = serviceId,
                    serviceName = serviceName,
                    dateTime = dateTime,
                    status = statusValue,
                    message = message,
                    createdAt = createdAt
                )
            } catch (e: Exception) {
                throw Exception("Failed to parse appointment")
            }

            appointment
        } catch (e: Exception) {
            throw e
        }
    }

    // DOCTOR SERVICES
    suspend fun getServicesForDoctor(doctorId: String): List<Service> {
        return try {
            val snapshot = firestore.collection("services")
                .whereEqualTo("doctorId", doctorId)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Service::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun createService(service: Service): Service {
        return try {
            val doctorDoc = firestore.collection("users")
                .document(service.doctorId)
                .get()
                .await()

            val doctorName = doctorDoc.getString("displayName") ?: ""

            val serviceWithDoctor = service.copy(
                doctorId = service.doctorId,
                doctorName = doctorName,
                createdAt = System.currentTimeMillis()
            )

            val docRef = firestore.collection("services")
                .add(serviceWithDoctor)
                .await()

            serviceWithDoctor.copy(id = docRef.id)
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun updateService(service: Service): Service {
        return try {
            firestore.collection("services")
                .document(service.id)
                .update(
                    "title", service.title,
                    "description", service.description,
                    "category", service.category,
                    "price", service.price,
                    "imageBase64", service.imageBase64 ?: "",
                    "doctorId", service.doctorId
                )
                .await()

            service
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun deleteService(serviceId: String): Boolean {
        return try {
            firestore.collection("services")
                .document(serviceId)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            throw e
        }
    }
    suspend fun getPatientById(patientId: String): User? {
        return try {
            val doc = firestore.collection("users")
                .document(patientId)
                .get()
                .await()

            if (!doc.exists()) return null
            doc.toObject(User::class.java)?.copy(uid = patientId)
        } catch (e: Exception) {
            Log.e("FirestoreService", "Error getting patient: ${e.message}")
            null
        }
    }
}