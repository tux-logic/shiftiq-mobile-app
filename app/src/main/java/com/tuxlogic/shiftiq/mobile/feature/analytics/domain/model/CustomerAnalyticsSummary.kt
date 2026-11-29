package com.tuxlogic.shiftiq.mobile.feature.analytics.domain.model

data class CustomerAnalyticsSummary(
    val customerId: String,
    val activeVehiclesCount: Int,
    val activeDtcAlertsCount: Int,
    val upcomingAppointmentsCount: Int,
    val activeWorkOrdersCount: Int,
    val pendingQuotesCount: Int,
    val upcomingAppointments: List<CustomerUpcomingAppointment> = emptyList()
)

data class CustomerUpcomingAppointment(
    val appointmentId: String,
    val branchId: String,
    val vehicleId: String,
    val scheduledStart: String?,
    val status: String
)
