package com.tuxlogic.shiftiq.mobile.feature.iam.presentation.branch

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import com.tuxlogic.shiftiq.mobile.core.localization.LocalizedText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQErrorBanner
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.MapLibreMapController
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
                BranchViewModeToggle(
                    showMap = showMap,
                    onMapSelected = { showMap = true },
                    onListSelected = { showMap = false }
                )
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

        if (showMap) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (uiState.errorMessage != null) {
                    ShiftIQErrorBanner(
                        message = uiState.errorMessage,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    )
                }
                when {
                    uiState.isLoading && uiState.branches.isEmpty() -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                    else -> BranchMapSelection(
                        branches = uiState.branches,
                        selectedBranchId = uiState.selectedBranchId,
                        onSelect = onBranchSelected,
                        onEnter = onConfirmClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (uiState.errorMessage != null) {
                    ShiftIQErrorBanner(
                        message = uiState.errorMessage,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                when {
                    uiState.isLoading && uiState.branches.isEmpty() -> Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                    else -> LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 20.dp,
                            vertical = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.branches) { branch ->
                            BranchCard(
                                branch = branch,
                                isSelected = branch.id == uiState.selectedBranchId,
                                onSelect = { onBranchSelected(branch.id) }
                            )
                        }
                    }
                }

                ShiftIQPrimaryButton(
                    text = "Ingresar a esta Sucursal",
                    onClick = onConfirmClick,
                    isLoading = uiState.isLoading,
                    enabled = uiState.selectedBranchId != null,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun BranchMapSelection(
    branches: List<BranchItemUi>,
    selectedBranchId: String?,
    onSelect: (String) -> Unit,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val geolocated = branches.filter { it.latitude != null && it.longitude != null }
    var mapController by remember { mutableStateOf<MapLibreMapController?>(null) }
    val pins = geolocated.map { ShiftIQMapPin(it.id, it.latitude!!, it.longitude!!) }

    Box(modifier = modifier.fillMaxSize()) {
        if (geolocated.isNotEmpty()) {
            ShiftIQPositronMap(
                pins = pins,
                selectedPinId = selectedBranchId,
                onPinClick = onSelect,
                onMapReady = { mapController = it },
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

        if (geolocated.isNotEmpty()) {
            branches.firstOrNull { it.id == selectedBranchId }?.let { selected ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(14.dp)
                        .clickable(onClick = onEnter),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ShiftIQBorderSlate),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    BranchCardContent(selected, compact = true, onEnter = onEnter)
                }
            }
        }

        if (geolocated.isNotEmpty()) {
            IconButton(
                onClick = { mapController?.recenter(pins) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(BorderStroke(1.dp, ShiftIQBorderSlate), RoundedCornerShape(14.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Center map",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun BranchViewModeToggle(
    showMap: Boolean,
    onMapSelected: () -> Unit,
    onListSelected: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BranchViewModeButton(
            icon = Icons.Default.Map,
            label = "Mapa",
            selected = showMap,
            onClick = onMapSelected
        )
        BranchViewModeButton(
            icon = Icons.AutoMirrored.Filled.ViewList,
            label = "Lista",
            selected = !showMap,
            onClick = onListSelected
        )
    }
}

@Composable
private fun BranchViewModeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color.White.copy(alpha = 0.2f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(17.dp)
        )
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
private fun BranchCardContent(
    branch: BranchItemUi,
    compact: Boolean = false,
    onEnter: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (compact) Modifier.padding(12.dp) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
        Column(
            modifier = Modifier.weight(1f).padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = branch.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (branch.active) "Activa" else "Inactiva",
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            (if (branch.active) Color(0xFF15803D) else Color(0xFFB91C1C))
                                .copy(alpha = 0.12f)
                        )
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    color = if (branch.active) Color(0xFF15803D) else Color(0xFFB91C1C),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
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
        if (onEnter != null) {
            IconButton(
                onClick = onEnter,
                modifier = Modifier
                    .padding(start = 10.dp)
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Ingresar a esta sede",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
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
