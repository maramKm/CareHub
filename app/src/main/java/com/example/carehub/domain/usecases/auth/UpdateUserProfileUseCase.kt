package com.example.carehub.domain.usecases.auth

import com.example.carehub.domain.models.User
import com.example.carehub.domain.repositories.AuthRepository
import javax.inject.Inject

class UpdateUserProfileUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(user: User): User {
        return authRepository.updateUserProfile(user)
    }
}
