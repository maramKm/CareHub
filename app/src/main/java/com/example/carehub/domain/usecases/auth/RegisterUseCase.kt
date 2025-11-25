package com.example.carehub.domain.usecases.auth

import com.example.carehub.domain.repositories.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(fullName: String, email: String, password: String, role: String) =
        authRepository.register(fullName, email, password, role)
}


