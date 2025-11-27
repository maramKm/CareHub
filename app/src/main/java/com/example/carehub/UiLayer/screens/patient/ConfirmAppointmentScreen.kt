package com.example.carehub.UiLayer.screens.patient

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.carehub.UiLayer.viewmodels.PatientViewModel
import com.example.carehub.domain.models.Appointment
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmAppointmentScreen(
    serviceId: String,
    selectedDate: Long,
    message: String,
    onConfirmed: () -> Unit,
    viewModel: PatientViewModel = hiltViewModel()
) {
    // Load the service into ViewModel's selectedService StateFlow
    LaunchedEffect(serviceId) {
        viewModel.loadServiceById(serviceId)
    }

    val selectedService by viewModel.selectedService.collectAsState()
    var isLoading by remember { mutableStateOf(false) }

    val date = Date(selectedDate)

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Confirm Appointment") })
        }
    ) { padding ->

        if (selectedService == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                "Service: ${selectedService!!.title}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text("Doctor: ${selectedService!!.doctorName}")
            Spacer(modifier = Modifier.height(8.dp))

            Text("Date: $date")
            Spacer(modifier = Modifier.height(12.dp))

            if (message.isNotEmpty()) {
                Text(
                    "Message:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(message)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (isLoading) return@Button
                    isLoading = true

                    val appointment = Appointment(
                        patientId = viewModel.currentUserId ?: "",
                        serviceId = serviceId,
                        serviceName = selectedService!!.title,
                        doctorId = selectedService!!.doctorId,
                        doctorName = selectedService!!.doctorName,
                        dateTime = date,
                        message = message,
                        status = "pending",
                        createdAt = Date()
                    )

                    viewModel.createAppointment(appointment) {
                        isLoading = false
                        onConfirmed()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Confirm Appointment")
                }
            }
        }
    }
}