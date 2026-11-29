package com.tuxlogic.shiftiq.mobile.feature.fleet.presentation.b2c

import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.HistoryToggleOff
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberDatePickerState
import com.tuxlogic.shiftiq.mobile.core.localization.LocalizedText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQBottomNavBar
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQNavItemData
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQPageHeader
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQErrorBanner
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQEmptyStateIcon
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQLoadingScreen
import com.tuxlogic.shiftiq.mobile.core.designsystem.components.ShiftIQSkeletonBox
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.PrimaryBlue
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.ShiftIQBorderSlate
import com.tuxlogic.shiftiq.mobile.core.designsystem.theme.SeverityCrimson
import coil3.compose.AsyncImage
import com.tuxlogic.shiftiq.mobile.feature.billing.domain.model.Quote
import com.tuxlogic.shiftiq.mobile.feature.billing.domain.model.QuoteStatus
import com.tuxlogic.shiftiq.mobile.feature.core.domain.model.BranchCatalogItem
import com.tuxlogic.shiftiq.mobile.feature.core.presentation.profile.ProfileRoute
import com.tuxlogic.shiftiq.mobile.feature.iot.domain.model.DtcAlert
import com.tuxlogic.shiftiq.mobile.feature.iot.domain.model.DtcSeverity
import com.tuxlogic.shiftiq.mobile.feature.iot.domain.model.TelemetrySnapshot
import com.tuxlogic.shiftiq.mobile.feature.iot.domain.model.Vehicle
import com.tuxlogic.shiftiq.mobile.feature.operations.domain.model.TaskStatus
import com.tuxlogic.shiftiq.mobile.feature.operations.domain.model.WorkOrder
import com.tuxlogic.shiftiq.mobile.feature.operations.domain.model.WorkOrderStatus
import com.tuxlogic.shiftiq.mobile.feature.operations.presentation.workorder.LiveWorkOrderRoute
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.atan2
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

private val CustomerNavItems = listOf(
    ShiftIQNavItemData("Resumen", Icons.Default.Dashboard),
    ShiftIQNavItemData("Vehículos", Icons.Default.DirectionsCar),
    ShiftIQNavItemData("Citas", Icons.Default.CalendarMonth),
    ShiftIQNavItemData("Órdenes", Icons.Default.Build),
    ShiftIQNavItemData("Pagos", Icons.AutoMirrored.Filled.ReceiptLong)
)

private val PageBackground = Color(0xFFF7F9FC)
private val Ink = Color(0xFF172033)
private val Muted = Color(0xFF64748B)
private val Good = Color(0xFF16835D)

@Composable
fun CustomerPortalRoute(
    onNavigateToLogin: () -> Unit,
    viewModel: CustomerPortalViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CustomerPortalScreen(
        state = state,
        viewModel = viewModel,
        onNavigateToLogin = onNavigateToLogin
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerPortalScreen(
    state: CustomerPortalUiState,
    viewModel: CustomerPortalViewModel,
    onNavigateToLogin: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(0) }
    var route by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedVehicle by remember { mutableStateOf<Vehicle?>(null) }
    var showAddVehicle by remember { mutableStateOf(false) }
    var showSchedule by remember { mutableStateOf(false) }
    var checkoutFallback by remember { mutableStateOf<Pair<String, String>?>(null) }
    var paymentLaunched by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && paymentLaunched) {
                paymentLaunched = false
                viewModel.load()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val onPayQuote: (Quote) -> Unit = { quote -> scope.launch {
        val session = viewModel.createPaymentSession(quote)
        val url = session?.initPoint?.ifBlank { session.sandboxInitPoint }.orEmpty()
        if (session == null) {
            state.errorMessage?.let { snackbarHostState.showSnackbar(it) }
        } else if (url.isBlank()) {
            checkoutFallback = "${session.currency} ${session.amount.amount}" to ""
        } else {
            paymentLaunched = true
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (_: Exception) {
                paymentLaunched = false
                checkoutFallback = "${session.currency} ${session.amount.amount}" to url
            }
        }
    } }

    LaunchedEffect(state.message, state.errorMessage) {
        val notice = state.message ?: state.errorMessage
        if (!notice.isNullOrBlank()) {
            snackbarHostState.showSnackbar(notice)
            viewModel.clearMessage()
        }
    }

    when {
        route == "profile" -> ProfileRoute(onNavigateBack = { route = null }, onLogout = onNavigateToLogin)
        route?.startsWith("order:") == true -> LiveWorkOrderRoute(
            workOrderId = route!!.removePrefix("order:"),
            onNavigateBack = { route = null },
            isOwnerAdmin = false,
            canExecuteTasks = false,
            isCustomerView = true
        )
        selectedVehicle != null -> CustomerTelemetryPage(
            vehicle = selectedVehicle!!,
            state = state,
            onBack = { selectedVehicle = null },
            onRefresh = { viewModel.loadVehicleTelemetry(selectedVehicle!!) }
        )
        else -> {
            val titles = listOf("ShiftIQ Cliente", "Mis Vehículos", "Citas", "Órdenes y Cotizaciones", "Cotizaciones & Pagos")
            val subtitles = listOf(state.email, "Tus vehículos y diagnóstico OBD-II", "Agenda y consulta tus próximas visitas", "Seguimiento de órdenes en taller", "Aprobación de presupuestos y pagos")
            Scaffold(
                containerColor = PageBackground,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    ShiftIQBottomNavBar(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it },
                        items = CustomerNavItems
                    )
                },
                floatingActionButton = {
                    when (selectedTab) {
                        1 -> Button(onClick = { showAddVehicle = true }, shape = RoundedCornerShape(28.dp)) {
                            Icon(Icons.Default.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Agregar vehículo", fontWeight = FontWeight.Bold)
                        }
                        2 -> if (state.branches.isNotEmpty()) Button(onClick = {
                            if (state.vehicles.isEmpty()) {
                                scope.launch { snackbarHostState.showSnackbar("Agrega un vehículo antes de reservar una cita.") }
                            } else showSchedule = true
                        }, shape = RoundedCornerShape(28.dp)) {
                            Icon(Icons.Default.CalendarMonth, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Agendar cita", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    ShiftIQPageHeader(
                        title = titles[selectedTab],
                        subtitle = subtitles[selectedTab].takeIf(String::isNotBlank),
                        actions = {
                            IconButton(onClick = { route = "profile" }) {
                                if (!state.profileImageUrl.isNullOrBlank()) {
                                    AsyncImage(model = state.profileImageUrl, contentDescription = "Perfil", contentScale = ContentScale.Crop, modifier = Modifier.size(36.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = .7f), CircleShape))
                                } else {
                                    Surface(shape = CircleShape, color = Color.White.copy(alpha = .16f)) {
                                        Icon(Icons.Default.Person, contentDescription = "Perfil", tint = Color.White, modifier = Modifier.padding(7.dp).size(21.dp))
                                    }
                                }
                            }
                        }
                    )
                    androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                        isRefreshing = state.isLoading,
                        onRefresh = viewModel::load,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (state.isLoading && state.customer == null) {
                            ShiftIQLoadingScreen()
                        } else if (state.customer == null) {
                            val sessionExpired = state.errorMessage?.contains("session expired", ignoreCase = true) == true
                            Box(Modifier.fillMaxSize().padding(18.dp), contentAlignment = Alignment.Center) {
                                EmptyCard(
                                    title = "No se pudo cargar tu cuenta",
                                    subtitle = state.errorMessage ?: "Vuelve a intentarlo para cargar tu información.",
                                    actionLabel = if (sessionExpired) "Iniciar sesión" else "Reintentar",
                                    onAction = if (sessionExpired) onNavigateToLogin else viewModel::load
                                )
                            }
                        } else {
                            AnimatedContent(targetState = selectedTab, label = "customer-tab") { tab ->
                                when (tab) {
                                    1 -> VehiclesTab(state, onAddVehicle = { showAddVehicle = true }, onOpenSensors = { vehicle ->
                                        selectedVehicle = vehicle
                                        viewModel.loadVehicleTelemetry(vehicle)
                                    })
                                    2 -> AppointmentsTab(state)
                                    3 -> OrdersTab(state, onOpen = { route = "order:${it.id}" }, onRetry = viewModel::load)
                                    4 -> PaymentsTab(
                                        state = state,
                                        onApprove = viewModel::approveQuote,
                                        onReject = viewModel::rejectQuote,
                                        onPay = onPayQuote
                                    )
                                    else -> SummaryTab(state, onOpenVehicleTab = { selectedTab = 1 }, onOpenOrder = { route = "order:${it.id}" }, onApprove = viewModel::approveQuote, onReject = viewModel::rejectQuote, onPay = { quote ->
                                        onPayQuote(quote)
                                    })
                                }
                            }
                        }
                    }
                }
            }
            if (showAddVehicle) AddVehicleSheet(
                isSaving = state.isSaving,
                error = state.errorMessage,
                onDismiss = { showAddVehicle = false },
                onSave = { plate, brand, model, year, vin, bytes, name, mime -> scope.launch {
                    if (viewModel.registerVehicle(plate, brand, model, year, vin, bytes, name, mime)) showAddVehicle = false
                } }
            )
            if (showSchedule) AppointmentSheet(
                state = state,
                isSaving = state.isSaving,
                onDismiss = { showSchedule = false },
                onLoadSchedule = viewModel::loadBranchSchedule,
                onBook = { branchId, vehicleId, dateTime, notes -> scope.launch {
                    if (viewModel.scheduleAppointment(branchId, vehicleId, dateTime, notes)) showSchedule = false
                } }
            )
            checkoutFallback?.let { (amount, url) ->
                AlertDialog(
                    onDismissRequest = { checkoutFallback = null },
                    title = { Text("Pago con Mercado Pago", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Monto a pagar: $amount", fontWeight = FontWeight.Bold)
                            Text("Copia el enlace oficial de Mercado Pago para completar el pago desde tu navegador.", color = Muted)
                            if (url.isNotBlank()) Text(url, color = PrimaryBlue, style = MaterialTheme.typography.bodySmall)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (url.isNotBlank()) {
                                (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                                    .setPrimaryClip(ClipData.newPlainText("Mercado Pago", url))
                                scope.launch { snackbarHostState.showSnackbar("Enlace copiado") }
                            }
                            checkoutFallback = null
                        }) { Text(if (url.isBlank()) "Cerrar" else "Copiar enlace") }
                    },
                    dismissButton = { if (url.isNotBlank()) TextButton(onClick = { checkoutFallback = null }) { Text("Cerrar") } }
                )
            }
        }
    }
}

@Composable
private fun SummaryTab(
    state: CustomerPortalUiState,
    onOpenVehicleTab: () -> Unit,
    onOpenOrder: (WorkOrder) -> Unit,
    onApprove: (Quote) -> Unit,
    onReject: (Quote) -> Unit,
    onPay: (Quote) -> Unit
) {
    val vehicleCount = state.summary?.activeVehiclesCount ?: state.vehicles.size
    val dtcCount = state.activeDtcCount
    val activeOrders = state.activeWorkOrders
    val pendingQuotes = state.quotes.filter { quote ->
        quote.status == QuoteStatus.DRAFT || state.canPay(quote)
    }
    val health = if (vehicleCount == 0) 1f else (1f - dtcCount.toFloat() / vehicleCount).coerceIn(0f, 1f)
    val healthPercent = (health * 100).roundToInt()
    val healthColor = if (dtcCount > 0) Color(0xFFD97706) else Color(0xFF0F9D84)
    LazyColumn(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0F172A), PrimaryBlue)))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF14B8A6).copy(alpha = .18f),
                        border = BorderStroke(1.dp, Color(0xFF14B8A6).copy(alpha = .48f))
                    ) {
                        Text("CUENTA CLIENTE", color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = .4.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("Salud $healthPercent%", color = healthColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(14.dp))
                Text("Tu taller conectado", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                if (state.email.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(state.email, color = Color.White.copy(alpha = .7f), style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(14.dp))
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { health },
                    modifier = Modifier.fillMaxWidth().clip(CircleShape),
                    color = healthColor,
                    trackColor = Color.White.copy(alpha = .13f)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (dtcCount == 0) "Tus vehículos operan sin alertas OBD-II activas."
                    else "Se detectaron $dtcCount alerta(s) DTC. Revisa la pestaña Vehículos.",
                    color = Color.White.copy(alpha = .76f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        if (dtcCount > 0) item {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenVehicleTab),
                shape = RoundedCornerShape(18.dp), color = Color(0xFFFFF1F2), border = BorderStroke(1.dp, Color(0xFFFECACA))
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WarningAmber, null, tint = SeverityCrimson)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Alertas de diagnóstico", color = Ink, fontWeight = FontWeight.Bold)
                        Text("Tienes $dtcCount alertas activas. Revisa el diagnóstico del vehículo.", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Ver", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (state.isLoading && state.workOrders.isEmpty() && state.summary == null) {
            items(2) { CustomerCardSkeleton() }
        } else {
            item {
                FleetHealthChart(
                    activeVehicles = vehicleCount,
                    activeDtcAlerts = dtcCount,
                    activeWorkOrders = state.summary?.activeWorkOrdersCount ?: activeOrders.size,
                    pendingQuotes = state.summary?.pendingQuotesCount ?: pendingQuotes.size
                )
            }
            if (state.workOrders.isNotEmpty()) item { SpendingCard(state.workOrders) }
            if (activeOrders.isNotEmpty()) item { SectionLabel("PROGRESO EN TALLER") }
            items(activeOrders.take(2), key = { "summary-order-${it.id}" }) { order -> ActiveProgressCard(order, onOpenOrder) }
            if (pendingQuotes.isNotEmpty()) item { SectionLabel("ACCIONES PENDIENTES") }
            items(pendingQuotes, key = { "summary-quote-${it.id}" }) { quote -> QuoteCard(state, quote, onApprove, onReject, onPay) }
        }
    }
}

@Composable
private fun VehiclesTab(state: CustomerPortalUiState, onAddVehicle: () -> Unit, onOpenSensors: (Vehicle) -> Unit) {
    LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp, 16.dp, 18.dp, 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.isLoading && state.vehicles.isEmpty()) {
            items(2) { CustomerCardSkeleton() }
        } else if (state.vehicles.isEmpty()) item {
            EmptyCard("Sin vehículos registrados", "Registra tu vehículo para ver aquí su telemetría OBD-II, alertas DTC e historial en taller.", "Agregar vehículo", onAddVehicle)
        }
        items(state.vehicles, key = { it.id.toString() }) { vehicle ->
            CustomerCard {
                Box(Modifier.fillMaxWidth().height(116.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1E3A8A))) {
                    if (!vehicle.photoUrl.isNullOrBlank()) {
                        AsyncImage(model = vehicle.photoUrl, contentDescription = "${vehicle.brand} ${vehicle.model}", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.DirectionsCar, null, tint = Color.White.copy(alpha = .72f), modifier = Modifier.size(44.dp))
                            Text("ShiftIQ", color = Color.White.copy(alpha = .72f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(vehicle.plateNumber.value, Color(0xFF0F172A))
                        val activeCount = state.alertsByVehicle[vehicle.id.toString()].orEmpty().count { it.status.name != "RESOLVED" }
                        StatusPill(if (activeCount == 0) "Sin alertas" else "$activeCount DTC", if (activeCount == 0) Good else SeverityCrimson)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFEAF0FF)) {
                        Icon(Icons.Default.DirectionsCar, null, tint = PrimaryBlue, modifier = Modifier.padding(12.dp).size(26.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${vehicle.brand} ${vehicle.model} (${vehicle.year})", color = Ink, fontWeight = FontWeight.ExtraBold)
                        Text("Placa ${vehicle.plateNumber.value} · VIN ${vehicle.vin.value.ifBlank { "-" }}", color = Muted, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
                val alerts = state.alertsByVehicle[vehicle.id.toString()].orEmpty().filter { it.status.name != "RESOLVED" }
                if (alerts.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        alerts.take(3).forEach { alert ->
                            val tint = alert.severity.customerTint()
                            Surface(shape = RoundedCornerShape(10.dp), color = tint.copy(alpha = .12f), border = BorderStroke(1.dp, tint.copy(alpha = .25f))) {
                                Text("${alert.dtcCode} · ${alert.severity.customerLabel()}", color = tint, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = { onOpenSensors(vehicle) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Sensors, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ver sensores OBD-II")
                }
            }
        }
    }
}

@Composable
private fun AppointmentsTab(state: CustomerPortalUiState) {
    val appointments = state.upcomingAppointments
    LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp, 16.dp, 18.dp, 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.isLoading && state.summary == null) {
            items(3) { CustomerCardSkeleton() }
        } else if (appointments.isEmpty()) item {
            EmptyCard("Citas", "No tienes citas programadas próximamente.")
        } else item { SectionLabel("PRÓXIMAS CITAS") }
        items(appointments, key = { it.appointmentId }) { appointment ->
            val branch = state.branches.firstOrNull { it.branchId == appointment.branchId }
            val vehicle = state.vehicles.firstOrNull { it.id.toString() == appointment.vehicleId }
            val branchLabel = branch?.let {
                val title = it.workshopBrandName.takeIf(String::isNotBlank) ?: it.branchName
                "$title · ${it.branchName}"
            } ?: "Sede asignada"
            val vehicleLabel = vehicle?.let { "${it.brand} ${it.model} (${it.year}) (${it.plateNumber.value})" } ?: "Vehículo registrado"
            CustomerCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(12.dp), color = PrimaryBlue.copy(alpha = .1f)) {
                        Icon(Icons.Default.EventAvailable, null, tint = PrimaryBlue, modifier = Modifier.padding(10.dp).size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(formatDateTime(appointment.scheduledStart), color = Ink, fontWeight = FontWeight.ExtraBold)
                        Text(branchLabel, color = Color(0xFF475569), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(vehicleLabel, color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    StatusPill(appointment.status, PrimaryBlue)
                }
            }
        }
    }
}

@Composable
private fun OrdersTab(state: CustomerPortalUiState, onOpen: (WorkOrder) -> Unit, onRetry: () -> Unit) {
    LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp, 16.dp, 18.dp, 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.isLoading && state.workOrders.isEmpty()) {
            items(2) { CustomerCardSkeleton() }
        } else if (state.workOrders.isEmpty() && state.workOrdersError != null) item {
            EmptyCard("No se pudieron cargar tus órdenes", state.workOrdersError, "Reintentar", onRetry)
        } else if (state.workOrders.isEmpty()) item {
            EmptyCard("Sin órdenes de trabajo registradas", "Cuando tu vehículo ingrese al taller podrás seguir aquí su diagnóstico, tareas y evidencias.")
        }
        items(state.workOrders, key = { it.id.toString() }) { OrderCard(it, onOpen) }
    }
}

@Composable
private fun PaymentsTab(
    state: CustomerPortalUiState,
    onApprove: (Quote) -> Unit,
    onReject: (Quote) -> Unit,
    onPay: (Quote) -> Unit
) {
    LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp, 16.dp, 18.dp, 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.isLoading && state.quotes.isEmpty()) {
            items(2) { CustomerCardSkeleton() }
        } else if (state.quotes.isEmpty()) item {
            EmptyCard("Sin cotizaciones registradas", "Cuando el taller genere una cotización para tu vehículo podrás aprobarla y pagarla aquí.")
        }
        items(state.quotes, key = { it.id.toString() }) { QuoteCard(state, it, onApprove, onReject, onPay) }
    }
}

@Composable
private fun OrderCard(order: WorkOrder, onOpen: (WorkOrder) -> Unit) {
    CustomerCard(modifier = Modifier.clickable { onOpen(order) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF172033)) {
                Text(order.vehiclePlate, color = Color.White, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, letterSpacing = .8.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(order.vehicleModel, color = Ink, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
            StatusPill(order.status.customerLabel(), order.status.customerTint())
        }
        Spacer(Modifier.height(10.dp))
        Text(order.diagnosticSummary, color = Color(0xFF475569), style = MaterialTheme.typography.bodySmall, maxLines = 2)
        Spacer(Modifier.height(12.dp))
        val completedTasks = order.tasks.count { it.status == TaskStatus.COMPLETED }
        val totalTasks = order.tasks.size
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(order.formattedNumber, color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            if (totalTasks > 0) {
                Spacer(Modifier.width(12.dp))
                Icon(Icons.Default.CheckCircle, null, tint = PrimaryBlue, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("$completedTasks/$totalTasks tareas", color = PrimaryBlue, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.weight(1f))
            Text(order.totalAmount.formatted(), color = Ink, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ActiveProgressCard(order: WorkOrder, onOpen: (WorkOrder) -> Unit) {
    val completedTasks = order.tasks.count { it.status == TaskStatus.COMPLETED }
    val totalTasks = order.tasks.size
    val tint = order.status.customerTint()
    CustomerCard(modifier = Modifier.clickable { onOpen(order) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${order.vehiclePlate} · ${order.formattedNumber}", color = Ink, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            StatusPill(order.status.customerLabel(), tint)
        }
        Spacer(Modifier.height(10.dp))
        androidx.compose.material3.LinearProgressIndicator(
            progress = { if (totalTasks > 0) completedTasks.toFloat() / totalTasks else .15f },
            modifier = Modifier.fillMaxWidth().clip(CircleShape).height(7.dp),
            color = tint,
            trackColor = Color(0xFFE2E8F0)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (totalTasks > 0) "$completedTasks de $totalTasks tareas completadas" else order.diagnosticSummary,
            color = Muted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1
        )
    }
}

@Composable
private fun QuoteCard(state: CustomerPortalUiState, quote: Quote, onApprove: (Quote) -> Unit, onReject: (Quote) -> Unit, onPay: (Quote) -> Unit) {
    val paid = state.isPaid(quote)
    val relatedOrder = state.workOrders.firstOrNull { it.id.toString() == quote.workOrderId.toString() }
    val canPay = quote.status == QuoteStatus.APPROVED && !paid && (relatedOrder == null || relatedOrder.status == WorkOrderStatus.COMPLETED || relatedOrder.status == WorkOrderStatus.PAID)
    val busy = state.busyQuoteId == quote.id.toString()
    CustomerCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(quote.vehiclePlate.takeIf(String::isNotBlank) ?: relatedOrder?.vehiclePlate?.takeIf(String::isNotBlank) ?: "COT", PrimaryBlue)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(quote.vehicleModel.takeIf(String::isNotBlank) ?: relatedOrder?.vehicleModel?.takeIf(String::isNotBlank) ?: "Cotización de servicio", color = Ink, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
            val status = when {
                paid -> "Pagado"
                quote.status == QuoteStatus.APPROVED -> "Aprobado"
                quote.status == QuoteStatus.CANCELED -> "Cancelado"
                else -> "Borrador"
            }
            StatusPill(status, when {
                paid -> PrimaryBlue
                quote.status == QuoteStatus.APPROVED -> Good
                quote.status == QuoteStatus.CANCELED -> SeverityCrimson
                else -> Color(0xFFD97706)
            })
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${quote.items.size} ítems", color = Muted, style = MaterialTheme.typography.bodySmall)
            Text(quote.totalAmount.formatted(), color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
        if (paid) {
            Spacer(Modifier.height(10.dp))
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = Color(0xFFEAF0FF), border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = .22f))) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pagado · Comprobante registrado", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            }
        } else if (quote.status == QuoteStatus.DRAFT) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onReject(quote) }, enabled = !busy, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = SeverityCrimson)) {
                    if (busy && state.busyQuoteAction == "reject") {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("Rechazando...")
                    } else Text("Rechazar")
                }
                Button(onClick = { onApprove(quote) }, enabled = !busy, modifier = Modifier.weight(1.4f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A))) {
                    if (busy && state.busyQuoteAction == "approve") {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("Aprobando...")
                    } else {
                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Aprobar cotización")
                    }
                }
            }
        } else if (canPay) {
            Spacer(Modifier.height(10.dp))
            Button(onClick = { onPay(quote) }, enabled = !busy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009EE3))) {
                if (busy && state.busyQuoteAction == "pay") {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text("Generando enlace...")
                } else {
                    Icon(Icons.Default.Payment, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pagar con Mercado Pago")
                }
            }
        } else if (quote.status == QuoteStatus.APPROVED) {
            Spacer(Modifier.height(8.dp))
            Text("Aprobada · El pago se habilitará cuando el taller complete la orden.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SpendingCard(orders: List<WorkOrder>) {
    val recentOrders = orders.take(5).reversed()
    val amounts = recentOrders.map { it.totalAmount.amount.toFloat() }
    val maxAmount = amounts.maxOrNull()?.coerceAtLeast(100f) ?: 100f
    val totalSpent = amounts.sum()
    var selectedIndex by remember(recentOrders) { mutableStateOf(-1) }
    CustomerCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Historial de Servicios", color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text("Monto por orden de trabajo (S/)", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            Surface(shape = RoundedCornerShape(10.dp), color = PrimaryBlue.copy(alpha = .1f)) {
                Text("S/ ${totalSpent.roundToInt()}", color = PrimaryBlue, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().height(142.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            recentOrders.forEachIndexed { index, order ->
                val amount = amounts[index]
                val barColor = when (order.status) {
                    WorkOrderStatus.PENDING -> Color(0xFFD97706)
                    WorkOrderStatus.IN_PROGRESS -> Color(0xFF14B8A6)
                    WorkOrderStatus.COMPLETED -> Good
                    WorkOrderStatus.PAID -> PrimaryBlue
                    WorkOrderStatus.DELETED, WorkOrderStatus.CANCELLED -> SeverityCrimson
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.weight(1f).fillMaxWidth().clickable { selectedIndex = if (selectedIndex == index) -1 else index }, contentAlignment = Alignment.BottomCenter) {
                        Box(Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)).background(Color(0xFFF1F5F9)))
                        Box(Modifier.fillMaxWidth(.64f).height((104f * amount / maxAmount * .86f).coerceAtLeast(7f).dp).clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)).background(if (selectedIndex == index) PrimaryBlue else barColor))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(order.vehiclePlate, color = if (selectedIndex == index) PrimaryBlue else Muted, style = MaterialTheme.typography.labelSmall, fontWeight = if (selectedIndex == index) FontWeight.ExtraBold else FontWeight.Medium, maxLines = 1)
                }
            }
        }
        if (selectedIndex in recentOrders.indices) {
            val order = recentOrders[selectedIndex]
            Text("${order.formattedNumber} · S/ ${amounts[selectedIndex].toBigDecimal().setScale(2, java.math.RoundingMode.HALF_UP)}", color = Ink, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

private data class FleetHealthSegment(val label: String, val count: Int, val color: Color)

@Composable
private fun FleetHealthChart(activeVehicles: Int, activeDtcAlerts: Int, activeWorkOrders: Int, pendingQuotes: Int) {
    val healthyVehicles = (activeVehicles - activeDtcAlerts.coerceAtMost(activeVehicles)).coerceAtLeast(0)
    val segments = buildList {
        if (healthyVehicles > 0) add(FleetHealthSegment("Vehículos OK", healthyVehicles, Color(0xFF14B8A6)))
        if (activeDtcAlerts > 0) add(FleetHealthSegment("Alertas DTC", activeDtcAlerts, SeverityCrimson))
        if (activeWorkOrders > 0) add(FleetHealthSegment("Órdenes activas", activeWorkOrders, PrimaryBlue))
        if (pendingQuotes > 0) add(FleetHealthSegment("Cotizaciones", pendingQuotes, Color(0xFFD97706)))
    }
    val healthRatio = if (activeVehicles == 0) 1f else (healthyVehicles.toFloat() / activeVehicles).coerceIn(0f, 1f)
    val totalSignals = healthyVehicles + activeDtcAlerts + activeWorkOrders + pendingQuotes
    var selectedIndex by remember(segments) { mutableStateOf(-1) }

    CustomerCard {
        Text("Estado de tu Flota y Servicios", color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        Text(
            if (totalSignals == 0) "Sin actividad reciente registrada" else "$activeVehicles vehículos · $activeWorkOrders órdenes en taller",
            color = Muted,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(124.dp).pointerInput(segments) {
                    detectTapGestures { tap ->
                        val center = size.width / 2f
                        val dx = tap.x - center
                        val dy = tap.y - center
                        val distance = sqrt(dx * dx + dy * dy)
                        if (distance !in (center * .52f)..(center * .88f) || segments.isEmpty()) {
                            selectedIndex = -1
                        } else {
                            val rawAngle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            val angle = ((rawAngle + 90f) % 360f + 360f) % 360f
                            val total = segments.sumOf { it.count }
                            var cursor = 0f
                            selectedIndex = segments.indexOfFirst { segment ->
                                val sweep = 360f * segment.count / total
                                val hit = angle >= cursor && angle < cursor + sweep
                                cursor += sweep
                                hit
                            }
                        }
                    }
                },
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = if (selectedIndex >= 0) 19.dp.toPx() else 15.dp.toPx()
                    val radius = (size.minDimension - stroke) / 2f
                    val arcSize = Size(radius * 2f, radius * 2f)
                    val topLeft = Offset((size.width - arcSize.width) / 2f, (size.height - arcSize.height) / 2f)
                    if (segments.isEmpty()) {
                        drawArc(Color(0xFFE2E8F0), -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
                    } else {
                        val total = segments.sumOf { it.count }
                        var startAngle = -90f
                        segments.forEachIndexed { index, segment ->
                            val sweep = 360f * segment.count / total
                            val gap = if (segments.size > 1) 3f else 0f
                            val segmentStroke = if (selectedIndex == index) 19.dp.toPx() else 15.dp.toPx()
                            val segmentRadius = (size.minDimension - segmentStroke) / 2f
                            val segmentSize = Size(segmentRadius * 2f, segmentRadius * 2f)
                            val segmentTopLeft = Offset((size.width - segmentSize.width) / 2f, (size.height - segmentSize.height) / 2f)
                            drawArc(segment.color, startAngle + gap / 2f, (sweep - gap).coerceAtLeast(0f), false, segmentTopLeft, segmentSize, style = Stroke(segmentStroke, cap = StrokeCap.Butt))
                            startAngle += sweep
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${(healthRatio * 100).roundToInt()}%", color = Ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text("salud", color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (segments.isEmpty()) {
                    Text("Sin métricas activas aún", color = Muted, style = MaterialTheme.typography.bodySmall)
                } else {
                    segments.forEachIndexed { index, segment ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(segment.color))
                            Spacer(Modifier.width(8.dp))
                            Text(segment.label, color = if (selectedIndex == index) Ink else Color(0xFF475569), style = MaterialTheme.typography.labelSmall, fontWeight = if (selectedIndex == index) FontWeight.ExtraBold else FontWeight.Medium, modifier = Modifier.weight(1f))
                            Text(segment.count.toString(), color = Ink, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerTelemetryPage(vehicle: Vehicle, state: CustomerPortalUiState, onBack: () -> Unit, onRefresh: () -> Unit) {
    val key = vehicle.id.toString()
    val snapshot = state.telemetryByVehicle[key]
    val isLoading = key in state.loadingTelemetryVehicleIds
    Column(Modifier.fillMaxSize().background(PageBackground)) {
        ShiftIQPageHeader(title = "Último snapshot", subtitle = "Vehículo ${vehicle.plateNumber.value} · última lectura registrada", showBackButton = true, onBackPressed = onBack)
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            when {
                snapshot == null && isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                snapshot == null -> Box(Modifier.fillMaxSize().padding(18.dp), contentAlignment = Alignment.Center) {
                    EmptyCard("Sin snapshots registrados", "Desliza hacia abajo para consultar lecturas.")
                }
                else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = Color.White, border = BorderStroke(1.dp, ShiftIQBorderSlate)) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.HistoryToggleOff, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Última lectura sincronizada", color = Ink, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("Desliza para actualizar", color = Muted, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text("Lecturas del último snapshot", color = Muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, letterSpacing = .5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SensorGaugeCard("Engine RPM", snapshot.rpm.toDouble(), "rpm", 650.0, 3500.0, Icons.Default.Speed, Modifier.weight(1f))
                    SensorGaugeCard("Coolant Temperature", snapshot.temperature.toDouble(), "°C", 80.0, 102.0, Icons.Default.Thermostat, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SensorGaugeCard("Vehicle Speed (VSS)", snapshot.speedKmh, "km/h", 0.0, 140.0, Icons.Default.Navigation, Modifier.weight(1f))
                    SensorGaugeCard("Odometer", snapshot.odometerKm, "km", 0.0, 500000.0, Icons.Default.Route, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SensorGaugeCard("Fuel Tank Level", snapshot.fuelLevelPercent, "%", 15.0, 100.0, Icons.Default.LocalGasStation, Modifier.weight(1f))
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
}

@Composable
private fun SensorGaugeCard(label: String, value: Double, unit: String, minimum: Double, maximum: Double, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    val isWarning = value < minimum || value > maximum
    val isDanger = value > maximum * 1.15 || (minimum > 0 && value < minimum * .85)
    val tint = when {
        isDanger -> SeverityCrimson
        isWarning -> Color(0xFFD97706)
        else -> Good
    }
    Card(modifier.fillMaxWidth().height(126.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(if (isWarning) 1.5.dp else 1.dp, if (isWarning) tint.copy(alpha = .48f) else ShiftIQBorderSlate)) {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(8.dp), color = tint.copy(alpha = .1f)) {
                    Icon(icon, null, tint = tint, modifier = Modifier.padding(6.dp).size(17.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(label, color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
            Text("${value.formattedSensorValue()} $unit", color = tint, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            androidx.compose.material3.LinearProgressIndicator(
                progress = { if (maximum > 0) (value / maximum).toFloat().coerceIn(0f, 1f) else .5f },
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).height(4.dp),
                color = tint,
                trackColor = Color(0xFFE8EDF4)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Mín: ${minimum.toInt()} $unit", color = Color(0xFF94A3B8), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                Text("Máx: ${maximum.toInt()} $unit", color = Color(0xFF94A3B8), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddVehicleSheet(
    isSaving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, String, ByteArray?, String, String) -> Unit
) {
    val context = LocalContext.current
    var plate by rememberSaveable { mutableStateOf("") }
    var brand by rememberSaveable { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf(LocalDate.now().year.toString()) }
    var vin by rememberSaveable { mutableStateOf("") }
    var photoBytes by remember { mutableStateOf<ByteArray?>(null) }
    var photoName by remember { mutableStateOf("vehicle.jpg") }
    var photoMime by remember { mutableStateOf("image/jpeg") }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) runCatching {
            context.contentResolver.openInputStream(uri)?.use { input -> photoBytes = input.readBytes() }
            photoName = uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "vehicle.jpg" } ?: "vehicle.jpg"
            photoMime = context.contentResolver.getType(uri) ?: "image/jpeg"
            photoBitmap = context.contentResolver.openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream) }
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            photoBitmap = bitmap
            val output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, output)
            photoBytes = output.toByteArray()
            photoName = "vehicle.jpg"
            photoMime = "image/jpeg"
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Color.White) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Agregar vehículo", color = Ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF172554)), contentAlignment = Alignment.Center) {
                if (photoBitmap != null) {
                    androidx.compose.foundation.Image(photoBitmap!!.asImageBitmap(), contentDescription = "Foto del vehículo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Default.DirectionsCar, null, tint = Color.White.copy(alpha = .65f), modifier = Modifier.size(48.dp))
                }
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .28f)))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { galleryLauncher.launch("image/*") }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) { Text("Galería") }
                    OutlinedButton(onClick = { cameraLauncher.launch(null) }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) { Text("Cámara") }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(plate, { plate = it.uppercase().take(10) }, label = { Text("Placa") }, modifier = Modifier.weight(2f), singleLine = true, placeholder = { Text("ABC-123") })
                OutlinedTextField(year, { year = it.filter(Char::isDigit).take(4) }, label = { Text("Año") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(brand, { brand = it }, label = { Text("Marca") }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("Toyota") })
                OutlinedTextField(model, { model = it }, label = { Text("Modelo") }, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("Corolla") })
            }
            OutlinedTextField(vin, { vin = it.uppercase().take(17) }, label = { Text("VIN") }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("9BRBL3HE2P0123456") }, supportingText = { Text("${vin.length}/17") })
            if (!error.isNullOrBlank()) ShiftIQErrorBanner(error)
            Button(onClick = {
                val parsedYear = year.toIntOrNull() ?: return@Button
                if (plate.isBlank() || brand.isBlank() || model.isBlank() || vin.length != 17 || parsedYear !in 1900..(LocalDate.now().year + 1)) return@Button
                onSave(plate.trim(), brand.trim(), model.trim(), parsedYear, vin.trim(), photoBytes, photoName, photoMime)
            }, enabled = !isSaving && plate.isNotBlank() && brand.isNotBlank() && model.isNotBlank() && vin.length == 17 && ((year.toIntOrNull() ?: 0) in 1900..(LocalDate.now().year + 1)), modifier = Modifier.fillMaxWidth()) {
                if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Guardar vehículo")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppointmentSheet(
    state: CustomerPortalUiState,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onLoadSchedule: suspend (String) -> CustomerBranchSchedule,
    onBook: (String, String, LocalDateTime, String) -> Unit
) {
    val context = LocalContext.current
    var branchId by rememberSaveable { mutableStateOf(state.branches.firstOrNull()?.branchId.orEmpty()) }
    var vehicleId by rememberSaveable { mutableStateOf(state.vehicles.firstOrNull()?.id?.toString().orEmpty()) }
    var selectedAt by remember { mutableStateOf(LocalDate.now().plusDays(1).atTime(9, 0)) }
    var notes by rememberSaveable { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val schedule = state.branchSchedules[branchId] ?: CustomerBranchSchedule()
    val hours = schedule.resolve(selectedAt.toLocalDate())
    val dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    LaunchedEffect(branchId) {
        if (branchId.isNotBlank()) {
            val loadedSchedule = onLoadSchedule(branchId)
            val effectiveHours = loadedSchedule.resolve(selectedAt.toLocalDate())
            if (effectiveHours.open) selectedAt = effectiveHours.clamp(selectedAt)
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Color.White) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Agendar cita", color = Ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            SectionLabel("SELECCIONA UNA SEDE")
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.branches.forEach { branch ->
                    SelectableBranchCard(branch, branch.branchId == branchId) { branchId = branch.branchId }
                }
            }
            SectionLabel("SELECCIONA TU VEHÍCULO")
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.vehicles.forEach { vehicle ->
                    SelectableAppointmentVehicleCard(
                        vehicle = vehicle,
                        selected = vehicle.id.toString() == vehicleId,
                        width = if (state.vehicles.size == 1) 290.dp else 228.dp,
                        onClick = { vehicleId = vehicle.id.toString() }
                    )
                }
            }
            SectionLabel("FECHA Y HORA DE LA CITA")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppointmentDateTimeTile(
                    icon = Icons.Default.CalendarToday,
                    label = "Fecha",
                    value = selectedAt.format(dateFmt),
                    modifier = Modifier.weight(1f),
                    onClick = { showDatePicker = true }
                )
                AppointmentDateTimeTile(
                    icon = Icons.Default.AccessTime,
                    label = "Hora",
                    value = selectedAt.format(timeFmt),
                    modifier = Modifier.weight(1f),
                    enabled = hours.open,
                    onClick = { showTimePicker = true }
                )
            }
            Surface(color = if (hours.open) Color(0xFFEFF6FF) else Color(0xFFFFF1F2), shape = RoundedCornerShape(12.dp)) {
                Text(
                    text = if (!hours.open) "Taller cerrado para esta fecha${hours.reason?.let { " · $it" }.orEmpty()}" else "Horario de atención: ${hours.openTime} – ${hours.closeTime}${hours.reason?.let { " · $it" }.orEmpty()}",
                    color = if (hours.open) PrimaryBlue else SeverityCrimson,
                    modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold
                )
            }
            OutlinedTextField(notes, { notes = it.take(500) }, modifier = Modifier.fillMaxWidth(), label = { Text("Notas para el taller") }, minLines = 2, maxLines = 3)
            if (!state.errorMessage.isNullOrBlank()) ShiftIQErrorBanner(state.errorMessage)
            Button(onClick = { onBook(branchId, vehicleId, selectedAt, notes) }, enabled = !isSaving && branchId.isNotBlank() && vehicleId.isNotBlank() && selectedAt.isAfter(LocalDateTime.now()) && hours.isWithinHours(selectedAt), modifier = Modifier.fillMaxWidth()) {
                if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Confirmar cita")
            }
        }
    }
    if (showDatePicker) {
        val today = remember { LocalDate.now() }
        val lastDay = remember(today) { today.plusDays(90) }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedAt.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = remember(today, lastDay) {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        val date = java.time.Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate()
                        return !date.isBefore(today) && !date.isAfter(lastDay)
                    }
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val date = java.time.Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        val next = date.atTime(selectedAt.toLocalTime())
                        val dayHours = schedule.resolve(date)
                        selectedAt = if (dayHours.open) dayHours.clamp(next) else next
                    }
                    showDatePicker = false
                }, enabled = pickerState.selectedDateMillis != null) { Text("Confirmar") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = pickerState) }
    }
    if (showTimePicker) {
        CustomerTimePickerSheet(
            initialTime = selectedAt.toLocalTime(),
            minimumTime = hours.openTime ?: LocalTime.MIN,
            maximumTime = hours.latestStartTime ?: LocalTime.MAX,
            onDismiss = { showTimePicker = false },
            onConfirm = { time ->
                selectedAt = hours.clamp(selectedAt.withHour(time.hour).withMinute(time.minute))
                showTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun CustomerTimePickerSheet(
    initialTime: LocalTime,
    minimumTime: LocalTime,
    maximumTime: LocalTime,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit
) {
    val first = minOf(minimumTime, maximumTime)
    val last = maxOf(minimumTime, maximumTime)
    val options = remember(first, last) {
        val minuteCount = java.time.Duration.between(first, last).toMinutes().toInt().coerceAtLeast(0)
        (0..minuteCount).map { first.plusMinutes(it.toLong()) }
    }
    val initialIndex = remember(options, initialTime) {
        options.indices.minByOrNull { index -> abs(java.time.Duration.between(options[index], initialTime).toMinutes()) } ?: 0
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val centeredIndex by remember(listState, options) {
        derivedStateOf {
            val layout = listState.layoutInfo
            val center = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
            layout.visibleItemsInfo.minByOrNull { item -> abs(item.offset + item.size / 2 - center) }?.index ?: initialIndex
        }
    }
    val safeIndex = centeredIndex.coerceIn(options.indices)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp).width(40.dp).height(4.dp).clip(CircleShape).background(ShiftIQBorderSlate))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Seleccionar hora", color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
            Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                LazyColumn(
                    state = listState,
                    flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 66.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(options) { index, time ->
                        Box(
                            Modifier.fillMaxWidth().height(48.dp).clickable { scope.launch { listState.animateScrollToItem(index) } },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                time.format(DateTimeFormatter.ofPattern("HH:mm")),
                                color = if (index == safeIndex) Ink else Muted.copy(alpha = .65f),
                                style = if (index == safeIndex) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                                fontWeight = if (index == safeIndex) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(48.dp).border(1.dp, PrimaryBlue.copy(alpha = .18f), RoundedCornerShape(10.dp)))
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { onConfirm(options[safeIndex]) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Text("Confirmar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SelectableBranchCard(branch: BranchCatalogItem, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = Modifier.width(248.dp).height(88.dp).clip(shape).clickable(onClick = onClick),
        shape = shape,
        color = if (selected) PrimaryBlue.copy(alpha = .06f) else Color(0xFFF8FAFC),
        border = BorderStroke(if (selected) 1.6.dp else 1.dp, if (selected) PrimaryBlue else ShiftIQBorderSlate)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(10.dp), color = if (selected) PrimaryBlue.copy(alpha = .12f) else Color.White) {
                Icon(Icons.Default.Place, null, tint = if (selected) PrimaryBlue else Muted, modifier = Modifier.padding(9.dp).size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(branch.displayName, color = Ink, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Text(branch.branchName, color = Color(0xFF475569), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                if (branch.address.isNotBlank()) Text(branch.address, color = Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            if (selected) Icon(Icons.Default.CheckCircle, null, tint = PrimaryBlue, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun SelectableAppointmentVehicleCard(
    vehicle: Vehicle,
    selected: Boolean,
    width: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = Modifier.width(width).height(80.dp).clip(shape).clickable(onClick = onClick),
        shape = shape,
        color = if (selected) PrimaryBlue.copy(alpha = .06f) else Color(0xFFF8FAFC),
        border = BorderStroke(if (selected) 1.6.dp else 1.dp, if (selected) PrimaryBlue else ShiftIQBorderSlate)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF1E3A8A)), contentAlignment = Alignment.Center) {
                if (!vehicle.photoUrl.isNullOrBlank()) {
                    AsyncImage(model = vehicle.photoUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Default.DirectionsCar, null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text("${vehicle.brand} ${vehicle.model}", color = Ink, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                Spacer(Modifier.height(3.dp))
                StatusPill(vehicle.plateNumber.value, Color(0xFF172033))
            }
            if (selected) Icon(Icons.Default.CheckCircle, null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun AppointmentDateTimeTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier.clip(shape).clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = if (enabled) Color(0xFFF8FAFC) else Color(0xFFF1F5F9),
        border = BorderStroke(1.dp, ShiftIQBorderSlate)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(10.dp), color = PrimaryBlue.copy(alpha = .1f)) {
                Icon(icon, null, tint = PrimaryBlue, modifier = Modifier.padding(8.dp).size(17.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, color = Muted, style = MaterialTheme.typography.labelSmall)
                Text(value, color = Ink, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun CustomerCard(modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ShiftIQBorderSlate),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp), content = content) }
}

@Composable
private fun CustomerCardSkeleton() {
    CustomerCard {
        ShiftIQSkeletonBox(height = 16.dp, widthFraction = .48f)
        ShiftIQSkeletonBox(height = 14.dp, widthFraction = .82f)
        ShiftIQSkeletonBox(height = 14.dp, widthFraction = .64f)
    }
}

@Composable
private fun EmptyCard(title: String, subtitle: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    CustomerCard {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ShiftIQEmptyStateIcon()
            Spacer(Modifier.height(14.dp))
            Text(title, color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onAction, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(actionLabel) }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, tint: Color = PrimaryBlue) {
    CustomerCard(modifier) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(21.dp))
        Text(value, color = Ink, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified)
}

@Composable
private fun StatusPill(text: String, tint: Color) {
    Surface(shape = RoundedCornerShape(10.dp), color = tint.copy(alpha = .1f)) {
        Text(text, color = tint, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun DtcRow(alert: DtcAlert) {
    val tint = alert.severity.customerTint()
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.WarningAmber, null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(7.dp))
        Text("${alert.dtcCode} · ${alert.severity.customerLabel()}", color = Ink, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 2)
    }
}

private fun CustomerPortalUiState.isPaid(quote: Quote): Boolean =
    workOrders.any {
        it.id.toString() == quote.workOrderId.toString() && it.status == WorkOrderStatus.PAID
    }

private fun CustomerPortalUiState.canPay(quote: Quote): Boolean {
    if (quote.status != QuoteStatus.APPROVED || isPaid(quote)) return false
    val workOrderId = quote.workOrderId.toString()
    if (workOrderId.isBlank()) return true
    val matchingOrder = workOrders.firstOrNull { it.id.toString() == workOrderId } ?: return true
    return matchingOrder.status == WorkOrderStatus.COMPLETED
}

private fun WorkOrderStatus.customerLabel(): String = when (this) {
    WorkOrderStatus.PENDING -> "Pendiente"
    WorkOrderStatus.IN_PROGRESS -> "En Progreso"
    WorkOrderStatus.COMPLETED -> "Completada"
    WorkOrderStatus.PAID -> "Pagada"
    WorkOrderStatus.DELETED, WorkOrderStatus.CANCELLED -> "Cancelada"
}

private fun WorkOrderStatus.customerTint(): Color = when (this) {
    WorkOrderStatus.PENDING -> Color(0xFFD97706)
    WorkOrderStatus.IN_PROGRESS -> Color(0xFF14B8A6)
    WorkOrderStatus.COMPLETED -> Good
    WorkOrderStatus.PAID -> PrimaryBlue
    WorkOrderStatus.DELETED, WorkOrderStatus.CANCELLED -> SeverityCrimson
}

private fun Double.formattedSensorValue(): String =
    if (this == toLong().toDouble()) toLong().toString() else String.format(java.util.Locale.US, "%.1f", this)

private fun DtcSeverity.customerLabel(): String = when (this) {
    DtcSeverity.LOW -> "Baja"
    DtcSeverity.MEDIUM -> "Media"
    DtcSeverity.HIGH -> "Alta"
    DtcSeverity.CRITICAL -> "Crítica"
}

private fun DtcSeverity.customerTint(): Color = when (this) {
    DtcSeverity.LOW -> Color(0xFF16835D)
    DtcSeverity.MEDIUM -> Color(0xFFD97706)
    DtcSeverity.HIGH, DtcSeverity.CRITICAL -> SeverityCrimson
}

private fun formatDateTime(value: String?): String {
    if (value.isNullOrBlank()) return "-"
    val localDateTime = runCatching {
        OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
    }.getOrElse {
        runCatching { LocalDateTime.parse(value.take(19)) }.getOrNull()
    }
    return localDateTime?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm")) ?: "-"
}

