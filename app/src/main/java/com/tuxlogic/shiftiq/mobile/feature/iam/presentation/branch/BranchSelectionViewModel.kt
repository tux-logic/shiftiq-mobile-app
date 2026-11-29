package com.tuxlogic.shiftiq.mobile.feature.iam.presentation.branch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuxlogic.shiftiq.mobile.core.common.result.AppResult
import com.tuxlogic.shiftiq.mobile.core.common.result.onFailure
import com.tuxlogic.shiftiq.mobile.core.common.result.onSuccess
import com.tuxlogic.shiftiq.mobile.core.datastore.SessionDataStore
import com.tuxlogic.shiftiq.mobile.core.model.BranchId
import com.tuxlogic.shiftiq.mobile.feature.core.application.usecase.GetBranchesUseCase
import com.tuxlogic.shiftiq.mobile.feature.core.application.usecase.GetBranchByIdUseCase
import com.tuxlogic.shiftiq.mobile.feature.core.application.usecase.GetWorkshopsUseCase
import com.tuxlogic.shiftiq.mobile.feature.core.application.usecase.GetUnifiedProfileUseCase
import com.tuxlogic.shiftiq.mobile.feature.fleet.application.usecase.GetEmployeeRegistrationsUseCase
import com.tuxlogic.shiftiq.mobile.feature.fleet.domain.model.EmployeeRegistration
import com.tuxlogic.shiftiq.mobile.feature.iam.application.usecase.SelectBranchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class BranchItemUi(
    val id: String,
    val name: String,
    val address: String,
    val workshopId: String = "",
    val code: String = "",
    val phone: String? = null,
    val district: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val coverImageUrl: String? = null,
    val active: Boolean = true
)

data class BranchSelectionUiState(
    val branches: List<BranchItemUi> = emptyList(),
    val selectedBranchId: String? = null,
    val isLoading: Boolean = true,
    val isConfirmed: Boolean = false,
    val autoEnterSingleEmployeeBranch: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class BranchSelectionViewModel @Inject constructor(
    private val selectBranchUseCase: SelectBranchUseCase,
    private val sessionDataStore: SessionDataStore,
    private val getUnifiedProfileUseCase: GetUnifiedProfileUseCase,
    private val getWorkshopsUseCase: GetWorkshopsUseCase,
    private val getBranchesUseCase: GetBranchesUseCase,
    private val getBranchByIdUseCase: GetBranchByIdUseCase,
    private val getEmployeeRegistrationsUseCase: GetEmployeeRegistrationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BranchSelectionUiState())
    val uiState: StateFlow<BranchSelectionUiState> = _uiState.asStateFlow()

    init {
        loadBranches()
    }

    fun loadBranches() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, autoEnterSingleEmployeeBranch = false)
            }
            val loadResult = runCatching { loadAccessibleBranches() }
            val branches = loadResult.getOrNull()
            if (branches == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = loadResult.exceptionOrNull()?.message
                            ?: "No se pudieron cargar las sucursales."
                    )
                }
                return@launch
            }

            val activeBranchId = sessionDataStore.activeBranchId.firstOrNull()?.value?.toString()
            val selectedId = branches.firstOrNull { it.id == activeBranchId }?.id
                ?: branches.firstOrNull()?.id
            val autoEnterSingleEmployeeBranch =
                sessionDataStore.sessionState.firstOrNull()?.userRole == com.tuxlogic.shiftiq.mobile.core.model.Role.ROLE_EMPLOYEE &&
                    branches.size == 1

            _uiState.update {
                it.copy(
                    isLoading = false,
                    branches = branches,
                    selectedBranchId = selectedId,
                    autoEnterSingleEmployeeBranch = autoEnterSingleEmployeeBranch,
                    errorMessage = if (branches.isEmpty()) {
                        "No se encontraron sucursales asignadas a esta cuenta."
                    } else null
                )
            }
        }
    }

    private suspend fun loadAccessibleBranches(): List<BranchItemUi> {
        val profile = when (val result = getUnifiedProfileUseCase()) {
            is AppResult.Success -> result.data
            is AppResult.Failure -> throw IllegalStateException(result.error.message)
        }

        val branches = linkedMapOf<String, BranchItemUi>()
        var lastError: String? = null

        profile.owner?.let { owner ->
            when (val workshops = getWorkshopsUseCase(owner.id)) {
                is AppResult.Failure -> lastError = workshops.error.message
                is AppResult.Success -> workshops.data.forEach { workshop ->
                    when (val result = getBranchesUseCase(workshop.id)) {
                        is AppResult.Failure -> lastError = result.error.message
                        is AppResult.Success -> result.data.forEach { branch ->
                            branches[branch.id.value.toString()] = BranchItemUi(
                                id = branch.id.value.toString(),
                                name = branch.name,
                                address = branch.address,
                                workshopId = branch.workshopId,
                                code = branch.code,
                                phone = branch.phone,
                                district = branch.district,
                                latitude = branch.latitude,
                                longitude = branch.longitude,
                                coverImageUrl = branch.coverImageUrl,
                                active = branch.active
                            )
                        }
                    }
                }
            }
        }

        profile.employee?.let { employee ->
            val workshopId = employee.workshopId?.takeIf(String::isNotBlank)
            if (workshopId != null) {
                when (val result = getBranchesUseCase(workshopId)) {
                    is AppResult.Failure -> lastError = result.error.message
                    is AppResult.Success -> result.data.forEach { branch ->
                        branches[branch.id.value.toString()] = BranchItemUi(
                            id = branch.id.value.toString(),
                            name = branch.name,
                            address = branch.address,
                            workshopId = branch.workshopId,
                            code = branch.code,
                            phone = branch.phone,
                            district = branch.district,
                            latitude = branch.latitude,
                            longitude = branch.longitude,
                            coverImageUrl = branch.coverImageUrl,
                            active = branch.active
                        )
                    }
                }
            }

            if (branches.isEmpty()) {
                val employeeId = runCatching { UUID.fromString(employee.employeeId) }.getOrNull()
                if (employeeId == null) {
                    lastError = "El perfil del empleado no contiene un identificador válido."
                } else {
                    when (val registrations = getEmployeeRegistrationsUseCase(employeeId = employeeId)) {
                        is AppResult.Failure -> lastError = registrations.error.message
                        is AppResult.Success -> registrations.data
                            .filter { it.status.equals("ACTIVE", ignoreCase = true) || it.status.equals("APPROVED", ignoreCase = true) }
                            .map(EmployeeRegistration::branchId)
                            .distinct()
                            .forEach { branchId ->
                                when (val result = getBranchByIdUseCase(branchId.toString())) {
                                    is AppResult.Failure -> lastError = result.error.message
                                    is AppResult.Success -> {
                                        val branch = result.data
                                        branches[branch.id.value.toString()] = BranchItemUi(
                                            id = branch.id.value.toString(),
                                            name = branch.name,
                                            address = branch.address,
                                            workshopId = branch.workshopId,
                                            code = branch.code,
                                            phone = branch.phone,
                                            district = branch.district,
                                            latitude = branch.latitude,
                                            longitude = branch.longitude,
                                            coverImageUrl = branch.coverImageUrl,
                                            active = branch.active
                                        )
                                    }
                                }
                            }
                    }
                }
            }
        }

        if (branches.isEmpty() && lastError != null) {
            throw IllegalStateException(lastError)
        }
        return branches.values.toList()
    }

    fun onBranchSelected(branchId: String) {
        _uiState.update { it.copy(selectedBranchId = branchId, errorMessage = null) }
    }

    fun confirmBranchSelection() {
        val selectedId = _uiState.value.selectedBranchId ?: return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = runCatching { selectBranchUseCase(BranchId(selectedId)) }.getOrElse { error ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = error.message ?: "No se pudo seleccionar la sucursal.")
                }
                return@launch
            }
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isConfirmed = true) }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
        }
    }
}
