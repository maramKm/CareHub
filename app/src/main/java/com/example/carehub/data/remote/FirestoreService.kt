package com.example.carehub.data.remote

import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Doctor
import com.example.carehub.domain.models.Service
import com.example.carehub.domain.models.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreService @Inject constructor(
    private val firestore: FirebaseFirestore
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
            .toObjects(Service::class.java)
    }

    suspend fun getMyAppointments(doctorId: String): List<Appointment> {
        return firestore.collection("appointments")
            .whereEqualTo("doctorId", doctorId)
            .get()
            .await()
            .toObjects(Appointment::class.java)
    }


    // DOCTOR APPOINTMENTS
    suspend fun getAppointmentsForDoctor(doctorId: String): List<Appointment> {
        return try {
            val snapshot = firestore.collection("appointments")
                .whereEqualTo("doctorId", doctorId)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Appointment::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: String): Appointment {
        return try {
            firestore.collection("appointments")
                .document(appointmentId)
                .update("status", status)
                .await()

            val doc = firestore.collection("appointments")
                .document(appointmentId)
                .get()
                .await()

            doc.toObject(Appointment::class.java)?.copy(id = doc.id)
                ?: throw Exception("Appointment not found")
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
            // Get doctor info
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


}
