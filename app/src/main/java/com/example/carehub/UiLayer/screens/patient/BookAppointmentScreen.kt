package com.example.carehub.UiLayer.screens.patient

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.carehub.UiLayer.viewmodels.PatientViewModel
import com.example.carehub.domain.models.Appointment
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookAppointmentScreen(
    patientId: String,
    serviceId: String,
    onAppointmentBooked: () -> Unit,
    viewModel: PatientViewModel = hiltViewModel()
) {
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    var selectedTime by remember { mutableStateOf("09:00") }
    var message by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var isBooking by remember { mutableStateOf(false) }

    // Load service details
    LaunchedEffect(serviceId) {
        Log.d("BookAppointment", "Loading service: $serviceId")
        viewModel.loadServiceById(serviceId)
    }

    val selectedService by viewModel.selectedService.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    // Time slots
    val timeSlots = listOf(
        "09:00", "10:00", "11:00", "12:00",
        "14:00", "15:00", "16:00", "17:00"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Appointment") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Error State
            if (error != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = error ?: "An error occurred",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadServiceById(serviceId) }) {
                        Text("Retry")
                    }
                }
                return@Scaffold
            }

            // Loading State
            if (loading && selectedService == null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Loading service details...")
                }
                return@Scaffold
            }

            // Content
            selectedService?.let { service ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {

                    // =====================
                    // SERVICE INFO CARD
                    // =====================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                service.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Dr. ${service.doctorName}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (service.price > 0) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Price: ${service.price} TND",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // =====================
                    // SELECT DATE
                    // =====================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "Select Date",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.CalendarToday, null)
                                Spacer(Modifier.width(8.dp))
                                Text(selectedDate?.let { dateFormatter.format(it) } ?: "Choose a date")
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // =====================
                    // SELECT TIME
                    // =====================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {

                            Text(
                                "Select Time",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(12.dp))

                            Column {
                                timeSlots.chunked(4).forEach { rowSlots ->
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowSlots.forEach { time ->
                                            FilterChip(
                                                selected = selectedTime == time,
                                                onClick = { selectedTime = time },
                                                label = { Text(time) },
                                                modifier = Modifier.weight(1f),
                                                leadingIcon = if (selectedTime == time) {
                                                    {
                                                        Icon(Icons.Default.Schedule, null, Modifier.size(18.dp))
                                                    }
                                                } else null
                                            )
                                        }

                                        repeat(4 - rowSlots.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // =====================
                    // MESSAGE
                    // =====================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {

                            Text(
                                "Additional Notes (Optional)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(12.dp))

                            OutlinedTextField(
                                value = message,
                                onValueChange = { message = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 120.dp),
                                placeholder = { Text("Describe your symptoms or reason for visit...") },
                                maxLines = 5
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // =====================
                    // BOOK APPOINTMENT BUTTON
                    // =====================
                    Button(
                        onClick = {
                            selectedDate?.let { date ->
                                if (isBooking) return@Button
                                isBooking = true

                                val calendar = Calendar.getInstance()
                                calendar.time = date
                                val (hour, minute) = selectedTime.split(":").map { it.toInt() }
                                calendar.set(Calendar.HOUR_OF_DAY, hour)
                                calendar.set(Calendar.MINUTE, minute)

                                val appointment = Appointment(
                                    patientId = viewModel.currentUserId ?: "",
                                    serviceId = serviceId,
                                    serviceName = service.title,
                                    doctorId = service.doctorId,
                                    doctorName = service.doctorName,
                                    dateTime = calendar.time,
                                    message = message,
                                    status = "pending",
                                    createdAt = Date()
                                )

                                Log.d("BookAppointment", "Creating appointment: $appointment")

                                viewModel.createAppointment(appointment) {
                                    Log.d("BookAppointment", "Appointment created successfully")
                                    isBooking = false
                                    onAppointmentBooked()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = selectedDate != null && !isBooking,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isBooking) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Booking...")
                            }
                        } else {
                            Text(
                                "Book Appointment",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }

        // =====================
        // DATE PICKER DIALOG
        // =====================
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = selectedDate?.time ?: System.currentTimeMillis()
            )

            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let {
                                selectedDate = Date(it)
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}