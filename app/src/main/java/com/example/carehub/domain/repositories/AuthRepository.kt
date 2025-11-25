package com.example.carehub.domain.repositories

import com.example.carehub.domain.models.User

interface AuthRepository {
    suspend fun register(fullName: String, email: String, password: String, role: String): User
    suspend fun login(email: String, password: String): User
    fun signOut()
    fun currentUid(): String?

    suspend fun getCurrentUser(): User?
    suspend fun updateUserProfile(user: User): User


}
