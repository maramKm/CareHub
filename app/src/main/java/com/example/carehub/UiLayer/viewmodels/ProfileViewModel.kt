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
    private val repository: ProfileRepository
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    fun loadUser(uid: String) {
        viewModelScope.launch {
            _user.value = repository.getUserProfile(uid)
        }
    }

    fun updatePatient(user: User, photoBase64: String) {
        viewModelScope.launch {
            repository.updatePatientProfile(
                uid = user.uid,
                displayName = user.displayName,
                age = user.age ?: 0,
                gender = user.gender ?: "",
                medicalHistory = user.medicalHistory ?: emptyList(),
                photoBase64 = photoBase64
            )
            loadUser(user.uid)
        }
    }

    fun updateDoctor(user: User, photoBase64: String) {
        viewModelScope.launch {
            repository.updateDoctorProfile(
                uid = user.uid,
                displayName = user.displayName,
                specialties = user.specialties,
                bio = user.bio,
                phone = user.phone,
                photoBase64 = photoBase64
            )
            loadUser(user.uid)
        }
    }
}
