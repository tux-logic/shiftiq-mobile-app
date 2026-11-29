package com.tuxlogic.shiftiq.mobile.feature.core.presentation.branches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuxlogic.shiftiq.mobile.core.common.result.onFailure
import com.tuxlogic.shiftiq.mobile.core.common.result.onSuccess
import com.tuxlogic.shiftiq.mobile.core.datastore.SessionDataStore
import com.tuxlogic.shiftiq.mobile.core.model.BranchId
import com.tuxlogic.shiftiq.mobile.feature.core.domain.model.Branch
import com.tuxlogic.shiftiq.mobile.feature.core.application.usecase.GetBranchesUseCase
import com.tuxlogic.shiftiq.mobile.feature.core.application.usecase.SetActiveBranchUseCase
import com.tuxlogic.shiftiq.mobile.feature.core.application.usecase.UpdateBranchUseCase
import com.tuxlogic.shiftiq.mobile.feature.shared.application.usecase.UploadImageUseCase
import com.tuxlogic.shiftiq.mobile.core.common.result.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BranchManagementUiState(
    val workshopId: String = "",
    val isLoading: Boolean = false,
    val branches: List<Branch> = emptyList(),
    val activeBranchId: BranchId? = null,
    val selectingBranchId: BranchId? = null,
    val isSavingBranch: Boolean = false,
    val isUploadingCover: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class BranchManagementViewModel @Inject constructor(
    private val getBranchesUseCase: GetBranchesUseCase,
    private val setActiveBranchUseCase: SetActiveBranchUseCase,
    private val sessionDataStore: SessionDataStore,
    private val updateBranchUseCase: UpdateBranchUseCase,
    private val uploadImageUseCase: UploadImageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BranchManagementUiState())
    val uiState: StateFlow<BranchManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionDataStore.sessionState.collect { session ->
                _uiState.update { it.copy(activeBranchId = session.activeBranchId) }
            }
        }
    }

    fun loadBranches(workshopId: String) {
        _uiState.update { it.copy(workshopId = workshopId, isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = runCatching { getBranchesUseCase(workshopId) }.getOrElse { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "No se pudieron cargar las sedes.") }
                return@launch
            }
            result.onSuccess { list ->
                _uiState.update { it.copy(isLoading = false, branches = list) }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
        }
    }

    fun selectActiveBranch(branchId: BranchId) {
        _uiState.update { it.copy(selectingBranchId = branchId, errorMessage = null) }
        viewModelScope.launch {
            val result = runCatching { setActiveBranchUseCase(branchId) }.getOrElse { error ->
                _uiState.update { it.copy(selectingBranchId = null, errorMessage = error.message ?: "No se pudo cambiar la sede activa.") }
                return@launch
            }
            when (result) {
                is AppResult.Success -> _uiState.update {
                    it.copy(activeBranchId = branchId, selectingBranchId = null)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(selectingBranchId = null, errorMessage = result.error.message)
                }
            }
        }
    }

    fun updateBranch(
        branch: Branch,
        code: String,
        name: String,
        address: String,
        phone: String,
        coverImageUrl: String?,
        latitude: Double?,
        longitude: Double?,
        onComplete: (Boolean) -> Unit
    ) {
        _uiState.update { it.copy(isSavingBranch = true, errorMessage = null) }
        viewModelScope.launch {
            val result = runCatching { updateBranchUseCase(
                branchId = branch.id.value.toString(),
                code = code,
                name = name,
                address = address,
                phone = phone,
                coverImageUrl = coverImageUrl,
                latitude = latitude,
                longitude = longitude
            ) }.getOrElse { error ->
                _uiState.update { it.copy(isSavingBranch = false, errorMessage = error.message ?: "No se pudo guardar la sede.") }
                onComplete(false)
                return@launch
            }
            when (result) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isSavingBranch = false,
                            branches = state.branches.map { if (it.id == branch.id) result.data else it }
                        )
                    }
                    onComplete(true)
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isSavingBranch = false, errorMessage = result.error.message) }
                    onComplete(false)
                }
            }
        }
    }

    fun uploadBranchCoverImage(
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
        onComplete: (String?) -> Unit
    ) {
        _uiState.update { it.copy(isUploadingCover = true, errorMessage = null) }
        viewModelScope.launch {
            val result = runCatching { uploadImageUseCase(bytes, fileName, mimeType, "uploads") }.getOrElse { error ->
                _uiState.update { it.copy(isUploadingCover = false, errorMessage = error.message ?: "No se pudo subir la portada.") }
                onComplete(null)
                return@launch
            }
            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isUploadingCover = false) }
                    onComplete(result.data.url)
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isUploadingCover = false, errorMessage = result.error.message) }
                    onComplete(null)
                }
            }
        }
    }
}
