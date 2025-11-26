package com.example.carehub.UiLayer.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carehub.data.remote.FirestoreService
import com.example.carehub.domain.models.User
import com.example.carehub.domain.repositories.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val authRepository: com.example.carehub.domain.repositories.AuthRepository
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    fun loadUser(uid: String) {
        viewModelScope.launch {
            try {
                val loaded = repository.getUserProfile(uid)
                // defensive: if repository returned object without uid, set it
                val userWithUid = if (loaded?.uid.isNullOrBlank()) {
                    loaded?.copy(uid = uid)
                } else loaded

                _user.value = userWithUid
                android.util.Log.d("ProfileViewModel", "loadUser: loaded uid=${userWithUid?.uid}")
            } catch (e: Exception) {
                android.util.Log.e("ProfileViewModel", "loadUser error", e)
                _user.value = null
            }
        }
    }

    fun updatePatient(user: User, photoBase64: String) {
        viewModelScope.launch {
            val uidToUse = user.uid.takeIf { it.isNotBlank() } ?: authRepository.currentUid()
            if (uidToUse.isNullOrBlank()) {
                android.util.Log.e("ProfileViewModel", "updatePatient: User UID is BLANK")
                return@launch
            }

            repository.updatePatientProfile(
                uid = uidToUse,
                displayName = user.displayName,
                age = user.age ?: 0,
                gender = user.gender ?: "",
                medicalHistory = user.medicalHistory ?: emptyList(),
                photoBase64 = photoBase64
            )
            loadUser(uidToUse)
        }
    }

    fun updateDoctor(user: User, photoBase64: String) {
        viewModelScope.launch {
            val uidToUse = user.uid.takeIf { it.isNotBlank() } ?: authRepository.currentUid()
            if (uidToUse.isNullOrBlank()) {
                android.util.Log.e("ProfileViewModel", "updateDoctor: User UID is BLANK")
                return@launch
            }

            repository.updateDoctorProfile(
                uid = uidToUse,
                displayName = user.displayName,
                specialties = user.specialties,
                bio = user.bio,
                phone = user.phone,
                photoBase64 = photoBase64
            )
            loadUser(uidToUse)
        }
    }
}
