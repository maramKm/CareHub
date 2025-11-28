package com.example.carehub.UiLayer.navigation

sealed class Route(val route: String) {
    object Login : Route("login")
    object Register : Route("register")
    object splash : Route("splash")

    // Patient
    object PatientHome : Route("patient_home")
    object Appointments : Route("appointments")
    object DoctorDetail : Route("doctor_detail/{doctorId}") {
        fun createRoute(doctorId: String) = "doctor_detail/$doctorId"
    }
    object BookAppointment : Route("book_appointment/{serviceId}") {
        fun createRoute(serviceId: String) = "book_appointment/$serviceId"
    }
    object PatientProfile : Route("patient_profile/{patientId}") {
        fun createRoute(patientId: String) = "patient_profile/$patientId"
    }

    // Doctor (future)
    object DoctorHome : Route("doctor_home")
}

