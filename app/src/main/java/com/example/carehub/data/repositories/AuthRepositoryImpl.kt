package com.example.carehub.data.repositories

import com.example.carehub.domain.models.User
import com.example.carehub.domain.repositories.AuthRepository
import com.example.carehub.data.datasources.FirebaseAuthDataSource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authDs: FirebaseAuthDataSource,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override fun currentUid(): String? = authDs.getCurrentUid()

    override fun signOut() = authDs.signOut()

    override suspend fun register(fullName: String,email: String, password: String, role: String): User {
        // Vérifier que le rôle est valide
        val allowedRoles = listOf("Patient", "Doctor")

        if (role !in allowedRoles) {
            throw Exception("Invalid role. Allowed roles: Patient, Doctor")
        }

        // Firebase Auth
        val authRes = authDs.register(email, password).user ?: throw Exception("Register failed")
        val uid = authRes.uid

        // Map utilisateur Firestore
        val map = mapOf(
            "email" to email,
            "displayName" to fullName,
            "role" to role,              // ici le rôle est sûr
            "isActive" to true,
            "bio" to "",
            "phone" to "",
            "specialties" to emptyList<String>(),
            "createdAt" to FieldValue.serverTimestamp()
        )

        firestore.collection("users").document(uid).set(map).await()

        val snap = firestore.collection("users").document(uid).get().await()
        return snap.toObject(User::class.java)!!.copy(uid = uid)
    }


    override suspend fun login(email: String, password: String): User {
        val authRes = authDs.login(email, password).user ?: throw Exception("Login failed")
        val uid = authRes.uid

        val snap = firestore.collection("users").document(uid).get().await()

        if (!snap.exists()) throw Exception("User not found")

        val user = snap.toObject(User::class.java)!!.copy(uid = uid)

        if (!user.isActive) {
            authDs.signOut()
            throw Exception("Your account is disabled")
        }

        return user
    }

    override suspend fun getCurrentUser(): User? {
        val uid = authDs.getCurrentUid() ?: return null

        val snap = firestore.collection("users").document(uid).get().await()

        return snap.toObject(User::class.java)?.copy(uid = uid)
    }

    override suspend fun updateUserProfile(user: User): User {
        val uid = user.uid.takeIf { it.isNotEmpty() } ?: authDs.getCurrentUid()
        ?: throw Exception("User not logged in")

        val map = mapOf(
            "displayName" to user.displayName,
            "email" to user.email,
            "role" to user.role,
            "isActive" to user.isActive,
            "bio" to user.bio,
            "phone" to user.phone,
            "specialties" to user.specialties
        )

        firestore.collection("users")
            .document(uid)
            .update(map)
            .await()

        val snap = firestore.collection("users").document(uid).get().await()
        return snap.toObject(User::class.java)!!.copy(uid = uid)
    }
}
