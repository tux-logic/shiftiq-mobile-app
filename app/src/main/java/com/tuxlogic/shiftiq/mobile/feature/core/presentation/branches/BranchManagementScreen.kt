package com.tuxlogic.shiftiq.mobile.feature.core.presentation.branches

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.tuxlogic.shiftiq.mobile.core.localization.LocalizedText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQMapPin
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQPositronMap
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQButton
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQPageHeader
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.PrimaryBlue
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.ShiftIQBorderSlate
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.ShiftIQTheme
import com.tuxlogic.shiftiq.mobile.core.model.BranchId
import com.tuxlogic.shiftiq.mobile.feature.core.domain.model.Branch
import kotlinx.coroutines.launch

@Composable
fun BranchManagementScreen(
    workshopId: String,
    viewModel: BranchManagementViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCreateBranch: (workshopId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(workshopId) {
        viewModel.loadBranches(workshopId)
    }

    val uiState by viewModel.uiState.collectAsState()

    BranchManagementContent(
        uiState = uiState,
        onRefresh = { viewModel.loadBranches(workshopId) },
        onSelectActiveBranch = viewModel::selectActiveBranch,
        onEditBranch = viewModel::updateBranch,
        onUploadCoverImage = viewModel::uploadBranchCoverImage,
        onNavigateBack = onNavigateBack,
        onNavigateToCreateBranch = { onNavigateToCreateBranch(workshopId) },
        modifier = modifier
    )
}

@Composable
fun BranchManagementContent(
    uiState: BranchManagementUiState,
    onRefresh: () -> Unit,
    onSelectActiveBranch: (BranchId) -> Unit,
    onEditBranch: (Branch, String, String, String, String, String?, Double?, Double?, (Boolean) -> Unit) -> Unit,
    onUploadCoverImage: (ByteArray, String, String, (String?) -> Unit) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToCreateBranch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMap by rememberSaveable { mutableStateOf(true) }
    var selectedMapBranchId by rememberSaveable { mutableStateOf("") }
    var editingBranch by remember { mutableStateOf<Branch?>(null) }
    val geolocatedBranches = uiState.branches.filter { it.latitude != null && it.longitude != null }
    LaunchedEffect(uiState.branches, uiState.activeBranchId) {
        val exists = uiState.branches.any { it.id.value.toString() == selectedMapBranchId }
        if (!exists) {
            selectedMapBranchId = (uiState.branches.firstOrNull { it.id == uiState.activeBranchId }
                ?: geolocatedBranches.firstOrNull()
                ?: uiState.branches.firstOrNull())?.id?.value?.toString().orEmpty()
        }
    }
    val selectedMapBranch = uiState.branches.firstOrNull { it.id.value.toString() == selectedMapBranchId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ShiftIQPageHeader(
            title = "Sedes del Taller",
            subtitle = "Sedes",
            showBackButton = true,
            onBackPressed = onNavigateBack,
            actions = {
                TextButton(onClick = { showMap = !showMap }) {
                    Text(if (showMap) "Lista" else "Mapa", color = Color.White)
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = Color.White)
                }
                IconButton(onClick = onNavigateToCreateBranch) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Nueva Sede",
                        tint = Color.White
                    )
                }
            }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 32.dp)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = PrimaryBlue
                    )
                }
                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        ShiftIQButton(
                            text = "Reintentar",
                            onClick = onRefresh
                        )
                    }
                }
                uiState.branches.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Este taller no tiene sedes registradas",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Cada taller necesita al menos una sede física con dirección y teléfono para atender órdenes de trabajo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        ShiftIQButton(
                            text = "Registrar Primera Sede",
                            onClick = onNavigateToCreateBranch
                        )
                    }
                }
                else -> {
                    if (showMap) {
                        Box(Modifier.fillMaxSize()) {
                            if (geolocatedBranches.isNotEmpty()) {
                                val pins = geolocatedBranches.map { branch ->
                                    ShiftIQMapPin(
                                        id = branch.id.value.toString(),
                                        latitude = branch.latitude!!,
                                        longitude = branch.longitude!!
                                    )
                                }
                                ShiftIQPositronMap(
                                    pins = pins,
                                    selectedPinId = selectedMapBranchId,
                                    onPinClick = { selectedMapBranchId = it },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Column(
                                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(36.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("No hay sedes con ubicación en el mapa", fontWeight = FontWeight.SemiBold)
                                    Text("Edita una sede y marca su ubicación para verla aquí.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            selectedMapBranch?.let { branch ->
                                BranchCard(
                                    branch = branch,
                                    isActive = uiState.activeBranchId == branch.id,
                                    isSelecting = uiState.selectingBranchId == branch.id,
                                    onSelectActive = { onSelectActiveBranch(branch.id) },
                                    onEdit = { editingBranch = branch },
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.branches) { branch ->
                                BranchCard(
                                    branch = branch,
                                    isActive = uiState.activeBranchId == branch.id,
                                    isSelecting = uiState.selectingBranchId == branch.id,
                                    onSelectActive = { onSelectActiveBranch(branch.id) },
                                    onEdit = { editingBranch = branch }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingBranch?.let { branch ->
        BranchEditSheet(
            branch = branch,
            errorMessage = uiState.errorMessage,
            isSaving = uiState.isSavingBranch,
            isUploadingCover = uiState.isUploadingCover,
            onDismiss = { editingBranch = null },
            onUploadCoverImage = onUploadCoverImage,
            onSave = { code, name, address, phone, cover, latitude, longitude, done ->
                onEditBranch(branch, code, name, address, phone, cover, latitude, longitude, done)
            }
        )
    }
}

@Composable
fun BranchCard(
    branch: Branch,
    isActive: Boolean,
    isSelecting: Boolean = false,
    onSelectActive: () -> Unit,
    onEdit: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ShiftIQBorderSlate),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = branch.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Código: ${branch.code}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryBlue
                    )
                }

                onEdit?.let { edit ->
                    IconButton(onClick = edit) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar sede", tint = PrimaryBlue)
                    }
                }

                if (isActive) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PrimaryBlue
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Activa",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (branch.address.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = branch.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (!branch.phone.isNullOrBlank()) Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = branch.phone.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!isActive || isSelecting) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onSelectActive,
                    enabled = !isSelecting,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    if (isSelecting) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Text("Seleccionar Sede")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BranchManagementScreenPreview() {
    ShiftIQTheme {
        BranchManagementContent(
            uiState = BranchManagementUiState(
                branches = listOf(
                    Branch(
                        id = BranchId("b1"),
                        workshopId = "w1",
                        code = "SEDE-LIMA-01",
                        name = "Sede Central San Isidro",
                        address = "Av. Javier Prado Este 1234, Lima",
                        phone = "+5114223344"
                    ),
                    Branch(
                        id = BranchId("b2"),
                        workshopId = "w1",
                        code = "SEDE-LIMA-02",
                        name = "Sede Norte Los Olivos",
                        address = "Av. Antúnez de Mayolo 567, Lima",
                        phone = "+5115228899"
                    )
                ),
                activeBranchId = BranchId("b1")
            ),
            onRefresh = {},
            onSelectActiveBranch = {},
            onEditBranch = { _, _, _, _, _, _, _, _, complete -> complete(false) },
            onUploadCoverImage = { _, _, _, complete -> complete(null) },
            onNavigateBack = {},
            onNavigateToCreateBranch = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BranchEditSheet(
    branch: Branch,
    errorMessage: String?,
    isSaving: Boolean,
    isUploadingCover: Boolean,
    onDismiss: () -> Unit,
    onUploadCoverImage: (ByteArray, String, String, (String?) -> Unit) -> Unit,
    onSave: (String, String, String, String, String?, Double?, Double?, (Boolean) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var code by remember(branch.id) { mutableStateOf(branch.code) }
    var name by remember(branch.id) { mutableStateOf(branch.name) }
    var address by remember(branch.id) { mutableStateOf(branch.address) }
    var phone by remember(branch.id) { mutableStateOf(branch.phone.orEmpty()) }
    var coverUrl by remember(branch.id) { mutableStateOf(branch.coverImageUrl) }
    var latitude by remember(branch.id) { mutableStateOf(branch.latitude) }
    var longitude by remember(branch.id) { mutableStateOf(branch.longitude) }
    var validationError by remember(branch.id) { mutableStateOf<String?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val bytes = requireNotNull(context.contentResolver.openInputStream(uri)?.use { it.readBytes() })
                require(bytes.isNotEmpty())
                onUploadCoverImage(bytes, "branch-cover-${System.currentTimeMillis()}.jpg", context.contentResolver.getType(uri) ?: "image/jpeg") { uploaded ->
                    if (uploaded != null) coverUrl = uploaded
                }
            }.onFailure { error -> validationError = error.localizedMessage ?: "No se pudo leer la imagen." }
        }
    }
    val pins = if (latitude != null && longitude != null) {
        listOf(ShiftIQMapPin("branch-location", latitude!!, longitude!!))
    } else emptyList()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(max = 720.dp).verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Editar sede", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onDismiss) { Text("Cerrar") }
            }
            coverUrl?.takeIf(String::isNotBlank)?.let { url ->
                AsyncImage(model = url, contentDescription = "Portada de ${branch.name}", modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(14.dp)))
            }
            Button(onClick = { imagePicker.launch("image/*") }, enabled = !isUploadingCover) {
                if (isUploadingCover) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Cambiar portada")
            }
            OutlinedTextField(value = code, onValueChange = { code = it.uppercase(); validationError = null }, label = { Text("Código de sede") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = name, onValueChange = { name = it; validationError = null }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = address, onValueChange = { address = it; validationError = null }, label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it; validationError = null }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Text("Ubicación en el mapa", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Card(modifier = Modifier.fillMaxWidth().height(190.dp), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, ShiftIQBorderSlate)) {
                ShiftIQPositronMap(
                    pins = pins,
                    selectedPinId = pins.firstOrNull()?.id,
                    onCoordinateClick = { lat, lon -> latitude = lat; longitude = lon },
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (latitude != null && longitude != null) {
                Text("${"%.5f".format(latitude)}, ${"%.5f".format(longitude)}", style = MaterialTheme.typography.labelSmall)
            }
            (validationError ?: errorMessage)?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            ShiftIQButton(
                text = if (isSaving) "Guardando…" else "Guardar cambios",
                onClick = {
                    if (code.isBlank() || name.isBlank() || address.isBlank()) {
                        validationError = "Completa el código, el nombre y la dirección."
                    } else {
                        validationError = null
                        onSave(code.trim(), name.trim(), address.trim(), phone.trim(), coverUrl, latitude, longitude) { success ->
                            if (success) scope.launch { sheetState.hide(); onDismiss() }
                        }
                    }
                },
                enabled = !isSaving && !isUploadingCover
            )
        }
    }
}
