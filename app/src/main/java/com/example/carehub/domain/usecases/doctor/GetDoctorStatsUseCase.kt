package com.example.carehub.domain.usecases.doctor

import com.example.carehub.domain.models.DoctorStats
import com.example.carehub.domain.repositories.DoctorRepository
import javax.inject.Inject

class GetDoctorStatsUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(doctorId: String): Result<DoctorStats> {
        return try {
            val stats = repository.getDoctorStats(doctorId)
            Result.success(stats)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}