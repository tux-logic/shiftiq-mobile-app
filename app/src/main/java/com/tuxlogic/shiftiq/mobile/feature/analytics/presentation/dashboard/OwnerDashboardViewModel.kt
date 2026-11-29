package com.tuxlogic.shiftiq.mobile.feature.analytics.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuxlogic.shiftiq.mobile.core.common.result.AppResult
import com.tuxlogic.shiftiq.mobile.feature.analytics.application.usecase.GetBranchDailySummaryUseCase
import com.tuxlogic.shiftiq.mobile.feature.analytics.application.usecase.GetBranchFinancialAnalyticsUseCase
import com.tuxlogic.shiftiq.mobile.feature.analytics.application.usecase.GetNetworkAnalyticsSummaryUseCase
import com.tuxlogic.shiftiq.mobile.feature.core.application.usecase.GetBranchByIdUseCase
import com.tuxlogic.shiftiq.mobile.feature.analytics.domain.model.BranchDailySnapshot
import com.tuxlogic.shiftiq.mobile.feature.analytics.domain.model.BranchDailySummary
import com.tuxlogic.shiftiq.mobile.feature.analytics.domain.model.NetworkAnalyticsSummary
import com.tuxlogic.shiftiq.mobile.feature.operations.application.usecase.GetWorkOrdersUseCase
import com.tuxlogic.shiftiq.mobile.feature.operations.domain.model.WorkOrder
import com.tuxlogic.shiftiq.mobile.feature.iot.application.usecase.vehicles.GetVehicleByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class OwnerDashboardUiState(
    val isLoading: Boolean = true,
    val activeBranchName: String = "Sucursal activa",
    val branchSummary: BranchDailySummary? = null,
    val networkSummary: NetworkAnalyticsSummary? = null,
    val financialSnapshots: List<BranchDailySnapshot> = emptyList(),
    val recentWorkOrders: List<OwnerDashboardWorkOrderPreview> = emptyList(),
    val selectedRangeDays: Int = 14,
    val errorMessage: String? = null
)

data class OwnerDashboardWorkOrderPreview(
    val order: WorkOrder,
    val vehicleDisplay: String
)

@HiltViewModel
class OwnerDashboardViewModel @Inject constructor(
    private val getBranchDailySummary: GetBranchDailySummaryUseCase,
    private val getNetworkAnalyticsSummary: GetNetworkAnalyticsSummaryUseCase,
    private val getBranchFinancialAnalytics: GetBranchFinancialAnalyticsUseCase,
    private val getWorkOrders: GetWorkOrdersUseCase,
    private val getBranchById: GetBranchByIdUseCase,
    private val getVehicleById: GetVehicleByIdUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(OwnerDashboardUiState())
    val uiState: StateFlow<OwnerDashboardUiState> = _uiState.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                when (val branchResult = getBranchDailySummary()) {
                    is AppResult.Failure -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = branchResult.error.message
                        )
                    }
                    is AppResult.Success -> {
                        val branch = branchResult.data
                        val rangeDays = _uiState.value.selectedRangeDays

                        // Flutter renders the branch summary as soon as this request completes,
                        // while the network, financial, and work-order sections keep loading.
                        _uiState.value = _uiState.value.copy(
                            isLoading = true,
                            branchSummary = branch,
                            errorMessage = null
                        )

                        val today = LocalDate.now()
                        val data = supervisorScope {
                            val branchName = async {
                                safely {
                                    (getBranchById(branch.branchId.toString()) as? AppResult.Success)
                                        ?.data?.name
                                }
                            }
                            val network = async {
                                safely { getNetworkAnalyticsSummary() }
                            }
                            val financial = async {
                                safely {
                                    getBranchFinancialAnalytics(
                                        branchId = branch.branchId,
                                        startDate = today.minusDays((rangeDays - 1).toLong()).toString(),
                                        endDate = today.toString()
                                    )
                                }
                            }
                            val orders = async {
                                safely { getWorkOrders(branchId = branch.branchId) }
                            }

                            val orderList = (orders.await() as? AppResult.Success)
                                ?.data.orEmpty().take(4)
                            val previews = orderList.map { order ->
                                async {
                                    val vehicleResult = safely { getVehicleById(order.vehicleId) }
                                    val vehicle = (vehicleResult as? AppResult.Success)?.data
                                    val vehicleDisplay = vehicle?.let {
                                        val name = listOf(it.brand, it.model)
                                            .filter(String::isNotBlank).joinToString(" ")
                                        "$name (${it.plateNumber.value})".trim()
                                    } ?: "Vehículo ${order.vehicleId}"
                                    OwnerDashboardWorkOrderPreview(order, vehicleDisplay)
                                }
                            }.awaitAll()

                            DashboardSecondaryData(
                                branchName = branchName.await(),
                                network = network.await(),
                                financial = financial.await(),
                                recentWorkOrders = previews
                            )
                        }

                        val current = _uiState.value
                        _uiState.value = current.copy(
                            isLoading = false,
                            activeBranchName = data.branchName ?: current.activeBranchName,
                            branchSummary = branch,
                            networkSummary = (data.network as? AppResult.Success)?.data,
                            financialSnapshots = if (current.selectedRangeDays == rangeDays) {
                                (data.financial as? AppResult.Success)?.data.orEmpty()
                                    .sortedBy { it.snapshotDate }
                            } else current.financialSnapshots,
                            recentWorkOrders = data.recentWorkOrders,
                            errorMessage = null
                        )
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "No se pudo cargar el panel."
                )
            }
        }
    }

    fun setRangeDays(days: Int) {
        if (days == _uiState.value.selectedRangeDays) return
        _uiState.value = _uiState.value.copy(selectedRangeDays = days)
        val branchId = _uiState.value.branchSummary?.branchId ?: return
        viewModelScope.launch {
            val today = LocalDate.now()
            val result = safely {
                getBranchFinancialAnalytics(
                    branchId = branchId,
                    startDate = today.minusDays((days - 1).toLong()).toString(),
                    endDate = today.toString()
                )
            }
            if (_uiState.value.selectedRangeDays == days &&
                _uiState.value.branchSummary?.branchId == branchId
            ) {
                _uiState.value = _uiState.value.copy(
                    financialSnapshots = (result as? AppResult.Success)?.data.orEmpty()
                        .sortedBy { it.snapshotDate }
                )
            }
        }
    }

    private suspend fun <T> safely(block: suspend () -> T): T? = try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }

    private data class DashboardSecondaryData(
        val branchName: String?,
        val network: AppResult<NetworkAnalyticsSummary>?,
        val financial: AppResult<List<BranchDailySnapshot>>?,
        val recentWorkOrders: List<OwnerDashboardWorkOrderPreview>
    )
}
