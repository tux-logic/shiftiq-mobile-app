package com.tuxlogic.shiftiq.mobile.feature.fleet.presentation.b2c

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuxlogic.shiftiq.mobile.core.common.result.AppResult
import com.tuxlogic.shiftiq.mobile.core.datastore.SessionDataStore
import com.tuxlogic.shiftiq.mobile.core.model.CustomerId
import com.tuxlogic.shiftiq.mobile.feature.analytics.domain.model.CustomerAnalyticsSummary
import com.tuxlogic.shiftiq.mobile.feature.analytics.domain.repository.AnalyticsRepository
import com.tuxlogic.shiftiq.mobile.feature.billing.domain.model.PaymentPreference
import com.tuxlogic.shiftiq.mobile.feature.billing.domain.model.Quote
import com.tuxlogic.shiftiq.mobile.feature.billing.domain.model.QuoteId
import com.tuxlogic.shiftiq.mobile.feature.billing.domain.model.QuoteStatus
import com.tuxlogic.shiftiq.mobile.feature.billing.domain.repository.BillingRepository
import com.tuxlogic.shiftiq.mobile.feature.analytics.domain.model.CustomerUpcomingAppointment
import com.tuxlogic.shiftiq.mobile.feature.core.domain.model.BranchCatalogItem
import com.tuxlogic.shiftiq.mobile.feature.core.domain.model.CustomerProfile
import com.tuxlogic.shiftiq.mobile.feature.core.domain.model.OperatingHoursDay
import com.tuxlogic.shiftiq.mobile.feature.core.domain.model.OperatingHoursException
import com.tuxlogic.shiftiq.mobile.feature.core.domain.model.OperatingHoursScope
import com.tuxlogic.shiftiq.mobile.feature.core.domain.repository.CoreRepository
import com.tuxlogic.shiftiq.mobile.feature.core.domain.repository.OperatingHoursRepository
import com.tuxlogic.shiftiq.mobile.feature.fleet.domain.repository.FleetRepository
import com.tuxlogic.shiftiq.mobile.feature.iot.domain.model.DtcAlert
import com.tuxlogic.shiftiq.mobile.feature.iot.domain.model.Vehicle
import com.tuxlogic.shiftiq.mobile.feature.iot.domain.model.TelemetrySnapshot
import com.tuxlogic.shiftiq.mobile.feature.iot.domain.repository.IotRepository
import com.tuxlogic.shiftiq.mobile.feature.operations.domain.model.WorkOrder
import com.tuxlogic.shiftiq.mobile.feature.operations.domain.model.WorkOrderStatus
import com.tuxlogic.shiftiq.mobile.feature.operations.domain.repository.WorkOrderRepository
import com.tuxlogic.shiftiq.mobile.feature.shared.domain.repository.MediaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.LocalTime
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

data class CustomerPortalUiState(
    val isLoading: Boolean = true,
    val customer: CustomerProfile? = null,
    val email: String = "",
    val profileImageUrl: String? = null,
    val summary: CustomerAnalyticsSummary? = null,
    val vehicles: List<Vehicle> = emptyList(),
    val alertsByVehicle: Map<String, List<DtcAlert>> = emptyMap(),
    val branches: List<BranchCatalogItem> = emptyList(),
    val branchSchedules: Map<String, CustomerBranchSchedule> = emptyMap(),
    val workOrders: List<WorkOrder> = emptyList(),
    val workOrdersError: String? = null,
    val quotes: List<Quote> = emptyList(),
    val telemetryByVehicle: Map<String, TelemetrySnapshot?> = emptyMap(),
    val loadingTelemetryVehicleIds: Set<String> = emptySet(),
    val isSaving: Boolean = false,
    val busyQuoteId: String? = null,
    val busyQuoteAction: String? = null,
    val errorMessage: String? = null,
    val message: String? = null
) {
    val activeDtcCount: Int
        get() = summary?.activeDtcAlertsCount?.takeIf { it > 0 }
            ?: alertsByVehicle.values.flatten().count { it.status.name != "RESOLVED" }

    val upcomingAppointments: List<CustomerUpcomingAppointment>
        get() = summary?.upcomingAppointments.orEmpty()

    val activeWorkOrders: List<WorkOrder>
        get() = workOrders.filter { it.status != WorkOrderStatus.COMPLETED && it.status != WorkOrderStatus.PAID }

    val pendingQuotes: List<Quote>
        get() = quotes.filter { it.status != QuoteStatus.CANCELED }
}

data class CustomerBranchSchedule(
    val weeklyDays: List<OperatingHoursDay> = emptyList(),
    val exceptions: List<OperatingHoursException> = emptyList()
) {
    fun resolve(date: LocalDate): CustomerEffectiveHours {
        val dateKey = date.toString()
        val exception = exceptions.firstOrNull { it.date == dateKey }
        if (exception != null) {
            return CustomerEffectiveHours(
                open = exception.open,
                openTime = parseTime(exception.openTime),
                closeTime = parseTime(exception.closeTime),
                reason = exception.reason,
                slotDurationMinutes = 60
            )
        }

        val weekday = date.dayOfWeek.name
        val day = weeklyDays.firstOrNull { it.dayOfWeek.equals(weekday, ignoreCase = true) }
            ?: return CustomerEffectiveHours(true, LocalTime.of(8, 30), LocalTime.of(18, 0), slotDurationMinutes = 60)
        return CustomerEffectiveHours(
            open = day.open,
            openTime = parseTime(day.openTime) ?: if (day.open) LocalTime.of(8, 30) else null,
            closeTime = parseTime(day.closeTime) ?: if (day.open) LocalTime.of(18, 0) else null,
            slotDurationMinutes = day.slotDurationMinutes
        )
    }

    private fun parseTime(value: String?): LocalTime? = runCatching {
        value?.takeIf(String::isNotBlank)?.let { LocalTime.parse(it.take(5)) }
    }.getOrNull()
}

data class CustomerEffectiveHours(
    val open: Boolean,
    val openTime: LocalTime?,
    val closeTime: LocalTime?,
    val reason: String? = null,
    val slotDurationMinutes: Int = 60
) {
    val latestStartTime: LocalTime?
        get() = closeTime?.let { close ->
            val candidate = close.minusMinutes(slotDurationMinutes.toLong())
            if (candidate.isBefore(openTime)) close else candidate
        }

    fun isWithinHours(value: LocalDateTime): Boolean = open && openTime != null &&
        latestStartTime != null && !value.toLocalTime().isBefore(openTime) &&
        !value.toLocalTime().isAfter(latestStartTime)

    fun clamp(value: LocalDateTime): LocalDateTime {
        val start = openTime ?: return value
        val end = latestStartTime ?: closeTime ?: return value
        val time = value.toLocalTime().coerceIn(start, end)
        return value.withHour(time.hour).withMinute(time.minute).withSecond(0).withNano(0)
    }
}

private data class CustomerPortalLoadResults(
    val summary: AppResult<CustomerAnalyticsSummary>,
    val vehicles: AppResult<List<Vehicle>>,
    val branches: AppResult<List<BranchCatalogItem>>,
    val orders: AppResult<List<WorkOrder>>,
    val quotes: AppResult<List<Quote>>
)

private fun LocalTime.coerceIn(minimum: LocalTime, maximum: LocalTime): LocalTime =
    when {
        isBefore(minimum) -> minimum
        isAfter(maximum) -> maximum
        else -> this
    }

@HiltViewModel
class CustomerPortalViewModel @Inject constructor(
    private val sessionDataStore: SessionDataStore,
    private val analyticsRepository: AnalyticsRepository,
    private val coreRepository: CoreRepository,
    private val fleetRepository: FleetRepository,
    private val iotRepository: IotRepository,
    private val workOrderRepository: WorkOrderRepository,
    private val billingRepository: BillingRepository,
    private val mediaRepository: MediaRepository,
    private val operatingHoursRepository: OperatingHoursRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CustomerPortalUiState())
    val uiState: StateFlow<CustomerPortalUiState> = _uiState.asStateFlow()
    private val branchScheduleCache = mutableMapOf<String, CustomerBranchSchedule>()

    init {
        load()
    }

    fun load() = load(successMessage = null)

    private fun load(successMessage: String?) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    workOrdersError = null,
                    message = null
                )
            }
            try {
            val userId = sessionDataStore.userId.firstOrNull()?.value?.toString()
            if (userId.isNullOrBlank()) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Your session expired. Sign in again.") }
                return@launch
            }

            val customer = when (val result = coreRepository.getCustomerByUserId(userId)) {
                is AppResult.Success -> result.data
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.error.message) }
                    return@launch
                }
            }
            val customerId = CustomerId(customer.id)
            val profileImageUrl = (coreRepository.getProfileMe() as? AppResult.Success)?.data?.profileImageUrl
            val email = sessionDataStore.userEmail.firstOrNull().orEmpty()
            _uiState.update {
                it.copy(
                    customer = customer,
                    email = email,
                    profileImageUrl = profileImageUrl,
                    isLoading = true
                )
            }

            val results = coroutineScope {
                val summary = async { analyticsRepository.getCustomerAnalyticsSummary() }
                val vehicles = async { iotRepository.getCustomerVehicles(customerId) }
                val branches = async { coreRepository.getBranchCatalog() }
                val orders = async { workOrderRepository.getMyWorkOrders() }
                val quotes = async { billingRepository.getMyQuotes() }
                CustomerPortalLoadResults(
                    summary = summary.await(),
                    vehicles = vehicles.await(),
                    branches = branches.await(),
                    orders = orders.await(),
                    quotes = quotes.await()
                )
            }
            val summaryResult = results.summary
            val vehiclesResult = results.vehicles
            val branchesResult = results.branches
            val ordersResult = results.orders
            val quotesResult = results.quotes
            val summary = (summaryResult as? AppResult.Success)?.data
            val vehicles = (vehiclesResult as? AppResult.Success)?.data.orEmpty()
            val branches = (branchesResult as? AppResult.Success)?.data.orEmpty()
            val orders = (ordersResult as? AppResult.Success)?.data.orEmpty()
            val quotes = (quotesResult as? AppResult.Success)?.data.orEmpty()
            coroutineScope {
                branches.map { branch ->
                    async {
                        if (branch.branchId !in branchScheduleCache) loadBranchSchedule(branch.branchId)
                    }
                }.awaitAll()
            }
            val dtcEntries = coroutineScope {
                vehicles.map { vehicle ->
                    async {
                        val alerts = (iotRepository.getVehicleDtcAlerts(vehicle.id) as? AppResult.Success)
                            ?.data.orEmpty()
                        vehicle.id.toString() to alerts
                    }
                }.awaitAll().toMap()
            }
            val loadingError = listOfNotNull(
                (vehiclesResult as? AppResult.Failure)?.error?.message,
                (quotesResult as? AppResult.Failure)?.error?.message
            ).firstOrNull()
            _uiState.value = CustomerPortalUiState(
                isLoading = false,
                customer = customer,
                email = email,
                profileImageUrl = profileImageUrl,
                summary = summary,
                vehicles = vehicles,
                alertsByVehicle = dtcEntries,
                branches = branches,
                branchSchedules = branchScheduleCache.toMap(),
                workOrders = orders,
                workOrdersError = (ordersResult as? AppResult.Failure)?.error?.message,
                quotes = quotes,
                errorMessage = loadingError,
                message = successMessage
            )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Could not load your customer portal."
                    )
                }
            }
        }
    }

    suspend fun loadBranchSchedule(branchId: String): CustomerBranchSchedule {
        branchScheduleCache[branchId]?.let { return it }
        return try {
            val (weeklyResult, exceptionsResult) = coroutineScope {
                val weekly = async { operatingHoursRepository.getWeekly(OperatingHoursScope.BRANCH, branchId) }
                val exceptions = async { operatingHoursRepository.getExceptions(OperatingHoursScope.BRANCH, branchId) }
                weekly.await() to exceptions.await()
            }
            val weekly = (weeklyResult as? AppResult.Success)?.data.orEmpty()
            val exceptions = (exceptionsResult as? AppResult.Success)?.data.orEmpty()
            CustomerBranchSchedule(weekly, exceptions).also {
                branchScheduleCache[branchId] = it
                _uiState.update { state -> state.copy(branchSchedules = branchScheduleCache.toMap()) }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            CustomerBranchSchedule().also {
                branchScheduleCache[branchId] = it
                _uiState.update { state -> state.copy(branchSchedules = branchScheduleCache.toMap()) }
            }
        }
    }

    fun refreshBranchSchedule(branchId: String) {
        viewModelScope.launch { loadBranchSchedule(branchId) }
    }

    fun loadVehicleTelemetry(vehicle: Vehicle) {
        viewModelScope.launch {
            val vehicleKey = vehicle.id.toString()
            _uiState.update { it.copy(loadingTelemetryVehicleIds = it.loadingTelemetryVehicleIds + vehicleKey) }
            try {
                when (val result = iotRepository.getVehicleTelemetryHistory(vehicle.id, page = 0, size = 1)) {
                    is AppResult.Success -> _uiState.update { state ->
                        state.copy(telemetryByVehicle = state.telemetryByVehicle + (vehicleKey to result.data.maxByOrNull(TelemetrySnapshot::createdAt)))
                    }
                    is AppResult.Failure -> _uiState.update { state ->
                        state.copy(telemetryByVehicle = state.telemetryByVehicle + (vehicleKey to null), errorMessage = result.error.message)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Flutter keeps the customer vehicle page available when sensor history is unavailable.
            } finally {
                _uiState.update { it.copy(loadingTelemetryVehicleIds = it.loadingTelemetryVehicleIds - vehicleKey) }
            }
        }
    }

    suspend fun registerVehicle(
        plate: String,
        brand: String,
        model: String,
        year: Int,
        vin: String,
        photoBytes: ByteArray? = null,
        photoName: String = "vehicle.jpg",
        photoMimeType: String = "image/jpeg"
    ): Boolean {
        val customer = _uiState.value.customer ?: return false
        _uiState.update { it.copy(isSaving = true, errorMessage = null, message = null) }
        return try {
                val photoUrl = if (photoBytes != null) {
                    when (val upload = mediaRepository.uploadImage(photoBytes, photoName, photoMimeType, "uploads")) {
                        is AppResult.Success -> upload.data.url
                        is AppResult.Failure -> {
                            _uiState.update { it.copy(isSaving = false, errorMessage = upload.error.message) }
                            return false
                        }
                    }
                } else null
                when (
                    val result = iotRepository.registerVehicle(
                        plateNumber = com.tuxlogic.shiftiq.mobile.feature.iot.domain.model.PlateNumber(plate),
                        brand = brand.trim(),
                        model = model.trim(),
                        year = year,
                        vin = com.tuxlogic.shiftiq.mobile.feature.iot.domain.model.Vin(vin),
                        photoUrl = photoUrl,
                        customerId = CustomerId(customer.id)
                    )
                ) {
                    is AppResult.Success -> {
                        _uiState.update { it.copy(isSaving = false) }
                        load(successMessage = "Vehicle registered successfully.")
                        true
                    }
                    is AppResult.Failure -> {
                        _uiState.update { it.copy(isSaving = false, errorMessage = result.error.message) }
                        false
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = error.message ?: "Vehicle registration failed.") }
                false
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
    }

    suspend fun scheduleAppointment(branchId: String, vehicleId: String, scheduledAt: LocalDateTime, notes: String): Boolean {
        val customer = _uiState.value.customer ?: return false
        val branchUuid = runCatching { UUID.fromString(branchId) }.getOrNull()
        val vehicleUuid = runCatching { UUID.fromString(vehicleId) }.getOrNull()
        val customerUuid = runCatching { UUID.fromString(customer.id) }.getOrNull()
        if (branchUuid == null || vehicleUuid == null || customerUuid == null || !scheduledAt.isAfter(LocalDateTime.now())) {
            _uiState.update { it.copy(errorMessage = "Choose a valid branch, vehicle, and future date.") }
            return false
        }
        val hours = loadBranchSchedule(branchId).resolve(scheduledAt.toLocalDate())
        if (!hours.open || !hours.isWithinHours(scheduledAt)) {
            _uiState.update {
                it.copy(errorMessage = if (hours.open) "Choose a time within workshop hours." else "This workshop is closed on that date.")
            }
            return false
        }
        _uiState.update { it.copy(isSaving = true, errorMessage = null, message = null) }
        return try {
            when (
                val result = fleetRepository.createAppointment(
                    branchId = branchUuid,
                    customerId = customerUuid,
                    vehicleId = vehicleUuid,
                    scheduledStart = scheduledAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    notes = notes.trim().ifBlank { null }
                )
            ) {
                is AppResult.Success -> {
                    load(successMessage = "Appointment booked successfully.")
                    true
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = result.error.message) }
                    false
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            _uiState.update { it.copy(errorMessage = error.message ?: "Appointment booking failed.") }
            false
        } finally {
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    fun approveQuote(quote: Quote) = updateQuote(quote, approve = true)

    fun rejectQuote(quote: Quote) = updateQuote(quote, approve = false)

    private fun updateQuote(quote: Quote, approve: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyQuoteId = quote.id.toString(), busyQuoteAction = if (approve) "approve" else "reject", errorMessage = null, message = null) }
            val result = try {
                if (approve) billingRepository.approveQuote(quote.id) else billingRepository.cancelQuote(quote.id)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        busyQuoteId = null,
                        busyQuoteAction = null,
                        errorMessage = error.message ?: "Could not update the quote."
                    )
                }
                return@launch
            }
            when (result) {
                is AppResult.Success -> _uiState.update { state ->
                    state.copy(
                        busyQuoteId = null,
                        busyQuoteAction = null,
                        quotes = state.quotes.map { if (it.id == result.data.id) result.data else it },
                        message = if (approve) "Quote approved." else "Quote rejected."
                    )
                }
                is AppResult.Failure -> _uiState.update { it.copy(busyQuoteId = null, busyQuoteAction = null, errorMessage = result.error.message) }
            }
        }
    }

    suspend fun createPaymentSession(quote: Quote): PaymentPreference? {
        _uiState.update { it.copy(busyQuoteId = quote.id.toString(), busyQuoteAction = "pay", errorMessage = null) }
        return try {
            val result = billingRepository.createPaymentSession(QuoteId(quote.id.toString()), "MERCADO_PAGO")
            _uiState.update { it.copy(busyQuoteId = null, busyQuoteAction = null, errorMessage = (result as? AppResult.Failure)?.error?.message) }
            (result as? AppResult.Success)?.data
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            _uiState.update {
                it.copy(
                    busyQuoteId = null,
                    busyQuoteAction = null,
                    errorMessage = error.message ?: "Could not start the Mercado Pago payment."
                )
            }
            null
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null, errorMessage = null) }
    }
}
