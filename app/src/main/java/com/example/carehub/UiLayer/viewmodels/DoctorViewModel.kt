package com.example.carehub.UiLayer.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carehub.domain.models.Appointment
import com.example.carehub.domain.models.Service
import com.example.carehub.domain.repositories.DoctorRepository
import com.example.carehub.domain.models.DoctorStats
import com.example.carehub.domain.models.User
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DoctorViewModel @Inject constructor(
    private val repository: DoctorRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    val currentUserId: String?
        get() = auth.currentUser?.uid

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services

    private val _stats = MutableStateFlow(DoctorStats())
    val stats: StateFlow<DoctorStats> = _stats

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    private val _selectedPatient = MutableStateFlow<User?>(null)
    val selectedPatient: StateFlow<User?> = _selectedPatient

    fun loadDoctorData() {
        val doctorId = currentUserId ?: return
        viewModelScope.launch {
            _loading.value = true
            try {
                _appointments.value = repository.getAppointmentsForDoctor(doctorId)
                _services.value = repository.getServicesForDoctor(doctorId)
                _stats.value = repository.getDoctorStats(doctorId)
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to load data"
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadAppointments() {
        val doctorId = currentUserId ?: return
        viewModelScope.launch {
            _loading.value = true
            try {
                _appointments.value = repository.getAppointmentsForDoctor(doctorId)
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to load appointments"
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadServices() {
        val doctorId = currentUserId ?: return
        viewModelScope.launch {
            _loading.value = true
            try {
                _services.value = repository.getServicesForDoctor(doctorId)
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to load services"
            } finally {
                _loading.value = false
            }
        }
    }

    fun updateAppointmentStatus(appointmentId: String, status: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                repository.updateAppointmentStatus(appointmentId, status)
                _successMessage.value = "Appointment ${status} successfully"
                loadAppointments()
                loadStats()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to update appointment"
            } finally {
                _loading.value = false
            }
        }
    }

    fun createService(service: Service, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                repository.createService(service)
                _successMessage.value = "Service created successfully"
                loadServices()
                loadStats()
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to create service"
            } finally {
                _loading.value = false
            }
        }
    }

    fun updateService(service: Service, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                repository.updateService(service)
                _successMessage.value = "Service updated successfully"
                loadServices()
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to update service"
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteService(serviceId: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                repository.deleteService(serviceId)
                _successMessage.value = "Service deleted successfully"
                loadServices()
                loadStats()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to delete service"
            } finally {
                _loading.value = false
            }
        }
    }

    private fun loadStats() {
        val doctorId = currentUserId ?: return
        viewModelScope.launch {
            try {
                _stats.value = repository.getDoctorStats(doctorId)
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to load stats"
            }
        }
    }

    fun loadPatientById(id: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            val result = repository.getPatientById(id)
            _selectedPatient.value = result
            if (result == null) _error.value = "Patient not found"
            _loading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearSuccessMessage() {
        _successMessage.value = null
    }
}