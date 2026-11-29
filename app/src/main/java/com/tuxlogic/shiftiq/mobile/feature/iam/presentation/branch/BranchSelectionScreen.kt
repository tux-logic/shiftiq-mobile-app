package com.tuxlogic.shiftiq.mobile.feature.iam.presentation.branch

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.TextButton
import com.tuxlogic.shiftiq.mobile.core.localization.LocalizedText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQErrorBanner
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQMapPin
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQPageHeader
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQPositronMap
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.ShiftIQBorderSlate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQPrimaryButton
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.ShiftIQTheme
import coil3.compose.AsyncImage

@Composable
fun BranchSelectionScreen(
    uiState: BranchSelectionUiState,
    onBranchSelected: (String) -> Unit,
    onConfirmClick: () -> Unit,
    onConfirmed: () -> Unit,
    isOwnerAdmin: Boolean = false,
    onManageBranches: (String?) -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onRefresh: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showMap by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(uiState.autoEnterSingleEmployeeBranch, uiState.selectedBranchId) {
        val branchId = uiState.selectedBranchId
        if (!uiState.isLoading && uiState.autoEnterSingleEmployeeBranch && branchId != null) {
            onBranchSelected(branchId)
            onConfirmClick()
        }
    }

    LaunchedEffect(uiState.isConfirmed) {
        if (uiState.isConfirmed) {
            onConfirmed()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ShiftIQPageHeader(
            title = "Seleccionar Sucursal",
            subtitle = "Elige la sede para esta sesión",
            actions = {
                if (isOwnerAdmin) {
                    IconButton(
                        onClick = {
                            val workshopId = uiState.branches
                                .firstOrNull { it.id == uiState.selectedBranchId }
                                ?.workshopId
                                ?.takeIf(String::isNotBlank)
                            onManageBranches(workshopId)
                        }
                    ) {
                        Icon(Icons.Default.AddBusiness, contentDescription = "Administrar sedes", tint = Color.White)
                    }
                }
                IconButton(onClick = onNavigateToProfile) {
                    Icon(Icons.Default.AccountCircle, contentDescription = "Perfil", tint = Color.White)
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar sedes", tint = Color.White)
                }
            }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { showMap = !showMap }) {
                Icon(
                    imageVector = if (showMap) Icons.AutoMirrored.Filled.ViewList else Icons.Default.Map,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (showMap) "Lista" else "Mapa",
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (uiState.errorMessage != null) {
                    ShiftIQErrorBanner(
                        message = uiState.errorMessage,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                when {
                    uiState.isLoading && uiState.branches.isEmpty() -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                    showMap -> BranchMapSelection(
                        branches = uiState.branches,
                        selectedBranchId = uiState.selectedBranchId,
                        onSelect = onBranchSelected
                    )
                    else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.branches) { branch ->
                            BranchCard(
                                branch = branch,
                                isSelected = branch.id == uiState.selectedBranchId,
                                onSelect = { onBranchSelected(branch.id) }
                            )
                        }
                    }
                }
            }

            ShiftIQPrimaryButton(
                text = "Ingresar a esta Sucursal",
                onClick = onConfirmClick,
                isLoading = uiState.isLoading,
                enabled = uiState.selectedBranchId != null,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun BranchMapSelection(
    branches: List<BranchItemUi>,
    selectedBranchId: String?,
    onSelect: (String) -> Unit
) {
    val geolocated = branches.filter { it.latitude != null && it.longitude != null }
    Box(modifier = Modifier.fillMaxSize()) {
        if (geolocated.isNotEmpty()) {
            ShiftIQPositronMap(
                pins = geolocated.map { ShiftIQMapPin(it.id, it.latitude!!, it.longitude!!) },
                selectedPinId = selectedBranchId,
                onPinClick = onSelect,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFFEAF0F8), Color(0xFFF8FAFC)))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay sedes con ubicación en el mapa. Cambia a lista para ver todas.",
                    modifier = Modifier.padding(28.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        branches.firstOrNull { it.id == selectedBranchId }?.let { selected ->
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable { onSelect(selected.id) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, ShiftIQBorderSlate),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                BranchCardContent(selected, compact = true)
            }
        }
    }
}

@Composable
private fun BranchCard(
    branch: BranchItemUi,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else ShiftIQBorderSlate
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary
                )
            )

            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                BranchCardContent(branch)
            }
        }
    }
}

@Composable
private fun BranchCardContent(branch: BranchItemUi, compact: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (branch.coverImageUrl.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .size(if (compact) 54.dp else 48.dp)
                    .background(Color(0xFF1E3A8A), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = branch.code.take(3).ifBlank { branch.name.take(1).uppercase() },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            AsyncImage(
                model = branch.coverImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(if (compact) 54.dp else 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            )
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = branch.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1
                )
                Text(
                    text = if (branch.active) "Activa" else "Inactiva",
                    color = if (branch.active) Color(0xFF15803D) else Color(0xFFB91C1C),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            if (branch.code.isNotBlank()) {
                Text(branch.code, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = listOfNotNull(branch.address.takeIf(String::isNotBlank), branch.district?.takeIf(String::isNotBlank)).joinToString(" · "),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (compact) 1 else 2
                )
            }
            if (!branch.phone.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(branch.phone.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Preview(name = "Branch Selection Screen", showBackground = true)
@Composable
private fun BranchSelectionScreenPreview() {
    ShiftIQTheme {
        BranchSelectionScreen(
            uiState = BranchSelectionUiState(),
            onBranchSelected = {},
            onConfirmClick = {},
            onConfirmed = {}
        )
    }
}
