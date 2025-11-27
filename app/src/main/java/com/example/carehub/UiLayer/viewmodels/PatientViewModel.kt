package com.example.carehub.UiLayer.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Doctor
import com.example.carehub.domain.models.Service
import com.example.carehub.domain.repositories.PatientRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class PatientViewModel @Inject constructor(
    private val repository: PatientRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    val currentUserId: String?
        get() = auth.currentUser?.uid

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments

    private val _selectedDoctor = MutableStateFlow<Doctor?>(null)
    val selectedDoctor: StateFlow<Doctor?> = _selectedDoctor

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _doctors = MutableStateFlow<List<Doctor>>(emptyList())
    val doctors: StateFlow<List<Doctor>> = _doctors

    private val _selectedService = MutableStateFlow<Service?>(null)
    val selectedService: StateFlow<Service?> = _selectedService


    // Load all available services
    fun loadServices() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _services.value = repository.getAllServices()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            } finally {
                _loading.value = false
            }
        }
    }

    fun getServiceById(serviceId: String) = repository.getServiceByIdAsFlow(serviceId)


    // ✅ FIXED: This function properly loads the service
    fun loadServiceById(serviceId: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val service = repository.getServiceById(serviceId)
                _selectedService.value = service
                _error.value = if (service == null) "Service not found" else null
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to load service"
                _selectedService.value = null
            } finally {
                _loading.value = false
            }
        }
    }


    fun loadDoctorsForService(serviceId: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                _doctors.value = repository.getDoctorsByService(serviceId)
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadAppointments() {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            _loading.value = true
            try {
                _appointments.value = repository.getAppointmentsForPatient(uid)
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            } finally {
                _loading.value = false
            }
        }
    }

    fun selectDoctor(doctorId: String) {
        viewModelScope.launch {
            try {
                _selectedDoctor.value = repository.getDoctorById(doctorId)
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    // ✅ SIMPLIFIED: Removed confirmAppointment - no longer needed
    fun createAppointment(appointment: Appointment, onSuccess: (Appointment) -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val newAppointment = repository.createAppointment(appointment)
                onSuccess(newAppointment)
                loadAppointments() // Refresh appointments list
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to create appointment"
            } finally {
                _loading.value = false
            }
        }
    }

    suspend fun getDoctorById(doctorId: String): Doctor? {
        return try {
            repository.getDoctorById(doctorId)
        } catch (e: Exception) {
            _error.value = e.localizedMessage ?: "Unknown error"
            null
        }
    }

    fun clearError() {
        _error.value = null
    }
}