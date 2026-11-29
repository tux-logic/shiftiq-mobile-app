package com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.api

import com.google.gson.JsonElement
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.AppointmentDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.BranchAvailabilityDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.CreateAppointmentRequestDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.CreateCustomerRegistrationRequestDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.CreateEmployeeRegistrationRequestDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.CustomerRegistrationDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.EmployeeRegistrationDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.RejectEmployeeRegistrationRequestDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.RequestEmployeeJoinRequestDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.StaffCareerHistoryDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.UpdateAppointmentRequestDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.UpdateCustomerRegistrationRequestDto
import com.tuxlogic.shiftiq.mobile.feature.fleet.infrastructure.remote.dto.UpdateEmployeeRegistrationRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface FleetApiService {

    // === Appointments ===

    @GET("api/v1/appointments")
    suspend fun getAppointments(
        @Query("branchId") branchId: String? = null,
        @Query("status") status: String? = null,
        @Query("customerId") customerId: String? = null,
        @Query("vehicleId") vehicleId: String? = null
    ): Response<List<AppointmentDto>>

    @GET("api/v1/appointments/{appointmentId}")
    suspend fun getAppointmentById(
        @Path("appointmentId") appointmentId: String
    ): Response<AppointmentDto>

    @POST("api/v1/appointments")
    suspend fun createAppointment(
        @Body request: CreateAppointmentRequestDto
    ): Response<AppointmentDto>

    @PUT("api/v1/appointments/{appointmentId}")
    suspend fun updateAppointment(
        @Path("appointmentId") appointmentId: String,
        @Body request: UpdateAppointmentRequestDto
    ): Response<AppointmentDto>

    @DELETE("api/v1/appointments/{appointmentId}")
    suspend fun deleteAppointment(
        @Path("appointmentId") appointmentId: String
    ): Response<Unit>

    @GET("api/v1/branches/{branchId}/availability")
    suspend fun getBranchAvailability(
        @Path("branchId") branchId: String,
        @Query("date") date: String
    ): Response<BranchAvailabilityDto>

    // === Technical Staff (Employee Registrations) ===

    @GET("api/v1/employee-registrations")
    suspend fun getEmployeeRegistrations(
        @Query("branchId") branchId: String? = null,
        @Query("status") status: String? = null,
        @Query("employeeId") employeeId: String? = null
    ): Response<JsonElement>

    @GET("api/v1/employee-registrations/{id}")
    suspend fun getEmployeeRegistrationById(
        @Path("id") id: String
    ): Response<EmployeeRegistrationDto>

    @POST("api/v1/employee-registrations")
    suspend fun createEmployeeRegistration(
        @Body request: CreateEmployeeRegistrationRequestDto
    ): Response<EmployeeRegistrationDto>

    @POST("api/v1/employee-registrations/request-join")
    suspend fun requestEmployeeJoin(
        @Body request: RequestEmployeeJoinRequestDto
    ): Response<EmployeeRegistrationDto>

    @POST("api/v1/employee-registrations/{id}/approve")
    suspend fun approveEmployeeRegistration(
        @Path("id") id: String
    ): Response<EmployeeRegistrationDto>

    @POST("api/v1/employee-registrations/{id}/reject")
    suspend fun rejectEmployeeRegistration(
        @Path("id") id: String,
        @Body request: RejectEmployeeRegistrationRequestDto
    ): Response<EmployeeRegistrationDto>

    @PUT("api/v1/employee-registrations/{id}")
    suspend fun updateEmployeeRegistration(
        @Path("id") id: String,
        @Body request: UpdateEmployeeRegistrationRequestDto
    ): Response<EmployeeRegistrationDto>

    @DELETE("api/v1/employee-registrations/{id}")
    suspend fun deleteEmployeeRegistration(
        @Path("id") id: String
    ): Response<Unit>

    @GET("api/v1/branches/{branchId}/employees/{employeeId}/history")
    suspend fun getStaffCareerHistory(
        @Path("branchId") branchId: String,
        @Path("employeeId") employeeId: String
    ): Response<List<StaffCareerHistoryDto>>

    // === Linked Customers (Customer Registrations) ===

    @GET("api/v1/customer-registrations")
    suspend fun getCustomerRegistrations(
        @Query("branchId") branchId: String? = null,
        @Query("status") status: String? = null,
        @Query("customerId") customerId: String? = null
    ): Response<List<CustomerRegistrationDto>>

    @GET("api/v1/customer-registrations/{registrationId}")
    suspend fun getCustomerRegistrationById(
        @Path("registrationId") registrationId: String
    ): Response<CustomerRegistrationDto>

    @POST("api/v1/customer-registrations")
    suspend fun createCustomerRegistration(
        @Body request: CreateCustomerRegistrationRequestDto
    ): Response<CustomerRegistrationDto>

    @PUT("api/v1/customer-registrations/{registrationId}")
    suspend fun updateCustomerRegistration(
        @Path("registrationId") registrationId: String,
        @Body request: UpdateCustomerRegistrationRequestDto
    ): Response<CustomerRegistrationDto>

    @DELETE("api/v1/customer-registrations/{registrationId}")
    suspend fun deleteCustomerRegistration(
        @Path("registrationId") registrationId: String
    ): Response<Unit>
}
