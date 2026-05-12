package com.example.nammamistri.ui

import android.content.Intent
import android.net.Uri
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.nammamistri.data.EstimateEntity
import com.example.nammamistri.data.LaborEntity
import com.example.nammamistri.data.NammaMistriDao
import com.example.nammamistri.data.RateEntity
import com.example.nammamistri.data.SiteEntity
import com.example.nammamistri.data.SitePhotoEntity
import com.example.nammamistri.data.defaultRates
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

private enum class AppTab(val label: String) {
    Calculator("Calculator"),
    Team("Team"),
    Photos("Photos"),
    Rates("Rates")
}

private data class MaterialResult(
    val wallVolume: Double,
    val bricks: Int,
    val cementBags: Int,
    val sandCubicMeters: Double,
    val estimatedCost: Double
)

@Composable
fun NammaMistriApp(dao: NammaMistriDao) {
    val scope = rememberCoroutineScope()
    val sites by dao.observeSites().collectAsState(initial = emptyList())
    var activeSiteId by rememberSaveable { mutableStateOf(0L) }
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.Calculator) }

    LaunchedEffect(sites) {
        if (sites.isEmpty()) {
            val siteId = dao.insertSite(SiteEntity(name = "House Site", ownerName = "Owner", location = "Village"))
            dao.insertRates(defaultRates(siteId))
            activeSiteId = siteId
        } else if (activeSiteId == 0L || sites.none { it.id == activeSiteId }) {
            activeSiteId = sites.first().id
        }
    }

    val rates by remember(activeSiteId) {
        if (activeSiteId == 0L) emptyFlow() else dao.observeRates(activeSiteId)
    }.collectAsState(initial = emptyList())
    val estimates by remember(activeSiteId) {
        if (activeSiteId == 0L) emptyFlow() else dao.observeEstimates(activeSiteId)
    }.collectAsState(initial = emptyList())
    val labor by remember(activeSiteId) {
        if (activeSiteId == 0L) emptyFlow() else dao.observeLabor(activeSiteId)
    }.collectAsState(initial = emptyList())
    val photos by remember(activeSiteId) {
        if (activeSiteId == 0L) emptyFlow() else dao.observePhotos(activeSiteId)
    }.collectAsState(initial = emptyList())

    val activeSite = sites.firstOrNull { it.id == activeSiteId }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Text(tab.label.take(1), fontWeight = FontWeight.Black) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = Color(0xFFFAF7EF)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Header(
                        sites = sites,
                        activeSiteId = activeSiteId,
                        onSelectSite = { activeSiteId = it },
                        onAddSite = { name, owner, location ->
                            scope.launch {
                                val id = dao.insertSite(SiteEntity(name = name, ownerName = owner, location = location))
                                dao.insertRates(defaultRates(id))
                                activeSiteId = id
                            }
                        }
                    )
                }
                item {
                    when (selectedTab) {
                        AppTab.Calculator -> CalculatorTab(activeSiteId, rates, estimates, dao)
                        AppTab.Team -> LaborTab(activeSiteId, labor, rates, dao)
                        AppTab.Photos -> PhotosTab(activeSiteId, photos, dao)
                        AppTab.Rates -> RatesTab(activeSite, rates, dao)
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(
    sites: List<SiteEntity>,
    activeSiteId: Long,
    onSelectSite: (Long) -> Unit,
    onAddSite: (String, String, String) -> Unit
) {
    var showForm by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var owner by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }

    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Namma-Mistri", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Text("Construction assistant for material estimates, labor wages, site photos, and local rates.")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sites) { site ->
                    FilterChip(
                        selected = site.id == activeSiteId,
                        onClick = { onSelectSite(site.id) },
                        label = { Text(site.name) }
                    )
                }
            }
            OutlinedButton(onClick = { showForm = !showForm }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showForm) "Close site form" else "Add active site")
            }
            if (showForm) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LargeTextField(name, { name = it }, "Site name")
                    LargeTextField(owner, { owner = it }, "Owner name")
                    LargeTextField(location, { location = it }, "Location")
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onAddSite(name.trim(), owner.trim(), location.trim())
                                name = ""
                                owner = ""
                                location = ""
                                showForm = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save site")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalculatorTab(
    siteId: Long,
    rates: List<RateEntity>,
    estimates: List<EstimateEntity>,
    dao: NammaMistriDao
) {
    val scope = rememberCoroutineScope()
    var length by rememberSaveable { mutableStateOf("10") }
    var width by rememberSaveable { mutableStateOf("8") }
    var height by rememberSaveable { mutableStateOf("10") }
    var openings by rememberSaveable { mutableStateOf("0") }
    var thickness by rememberSaveable { mutableStateOf("0.23") }
    var mortarRatio by rememberSaveable { mutableStateOf("6") }
    val result = calculateMaterials(length, width, height, openings, thickness, mortarRatio, rates)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionCard("Material Calc", "Enter room or wall dimensions in meters.") {
            FieldGrid {
                NumberField(length, { length = it }, "Length (m)")
                NumberField(width, { width = it }, "Width (m)")
                NumberField(height, { height = it }, "Height (m)")
                NumberField(openings, { openings = it }, "Doors/windows area (sq m)")
                NumberField(thickness, { thickness = it }, "Wall thickness (m)")
                NumberField(mortarRatio, { mortarRatio = it }, "Mortar ratio 1:x")
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("0.115" to "4.5 inch", "0.23" to "9 inch", "0.345" to "13.5 inch").forEach { option ->
                    AssistChip(onClick = { thickness = option.first }, label = { Text(option.second) })
                }
            }
            Button(
                onClick = {
                    if (siteId != 0L) {
                        scope.launch {
                            dao.insertEstimate(
                                EstimateEntity(
                                    siteId = siteId,
                                    lengthMeters = length.toDoubleOrZero(),
                                    widthMeters = width.toDoubleOrZero(),
                                    heightMeters = height.toDoubleOrZero(),
                                    wallThicknessMeters = thickness.toDoubleOrZero(),
                                    openingsSqm = openings.toDoubleOrZero(),
                                    mortarRatio = mortarRatio.toDoubleOrZero().toInt().coerceAtLeast(1),
                                    wallVolume = result.wallVolume,
                                    bricks = result.bricks,
                                    cementBags = result.cementBags,
                                    sandCubicMeters = result.sandCubicMeters,
                                    estimatedCost = result.estimatedCost
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save estimate")
            }
        }

        ResultCards(result)

        SectionCard("Saved Estimates", "Previous calculations for this active site.") {
            if (estimates.isEmpty()) {
                Text("No saved estimates yet.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    estimates.forEach { estimate ->
                        ListCard(
                            title = "${estimate.bricks} bricks, ${estimate.cementBags} cement bags",
                            subtitle = "${formatDate(estimate.createdAt)} | ${estimate.wallVolume.format2()} m3 wall volume | ${money(estimate.estimatedCost)}",
                            onDelete = { scope.launch { dao.deleteEstimate(estimate.id) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultCards(result: MaterialResult) {
    FieldGrid {
        MetricCard("Bricks", result.bricks.toString())
        MetricCard("Cement bags", result.cementBags.toString())
        MetricCard("Sand", "${result.sandCubicMeters.format2()} m3")
        MetricCard("Estimated cost", money(result.estimatedCost))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LaborTab(siteId: Long, labor: List<LaborEntity>, rates: List<RateEntity>, dao: NammaMistriDao) {
    val scope = rememberCoroutineScope()
    var worker by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("Mason") }
    var days by rememberSaveable { mutableStateOf("1") }
    var wage by rememberSaveable { mutableStateOf(rateValue(rates, "mason", 900.0).toInt().toString()) }
    var advance by rememberSaveable { mutableStateOf("0") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionCard("Labor Diary", "Attendance and advance payment tracker.") {
            FieldGrid {
                LargeTextField(worker, { worker = it }, "Worker name")
                LargeTextField(role, { role = it }, "Role")
                NumberField(days, { days = it }, "Days present")
                NumberField(wage, { wage = it }, "Daily wage")
                NumberField(advance, { advance = it }, "Advance paid")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {
                    role = "Mason"
                    wage = rateValue(rates, "mason", 900.0).toInt().toString()
                }, label = { Text("Mason") })
                AssistChip(onClick = {
                    role = "Helper"
                    wage = rateValue(rates, "helper", 650.0).toInt().toString()
                }, label = { Text("Helper") })
            }
            Button(
                onClick = {
                    if (worker.isNotBlank() && siteId != 0L) {
                        scope.launch {
                            dao.insertLabor(
                                LaborEntity(
                                    siteId = siteId,
                                    workerName = worker.trim(),
                                    role = role.trim(),
                                    daysPresent = days.toDoubleOrZero(),
                                    dailyWage = wage.toDoubleOrZero(),
                                    advancePaid = advance.toDoubleOrZero()
                                )
                            )
                            worker = ""
                            advance = "0"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add worker entry")
            }
        }

        SectionCard("Balance Due", "Automatically calculated for every worker.") {
            if (labor.isEmpty()) {
                Text("No labor entries yet.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    labor.forEach { entry ->
                        ListCard(
                            title = "${entry.workerName} - ${entry.role}",
                            subtitle = "${entry.daysPresent.format2()} days | Earned ${money(entry.earned)} | Advance ${money(entry.advancePaid)} | Due ${money(entry.balanceDue)}",
                            onDelete = { scope.launch { dao.deleteLabor(entry.id) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotosTab(siteId: Long, photos: List<SitePhotoEntity>, dao: NammaMistriDao) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some providers do not offer persistable permissions.
            }
            if (siteId != 0L) {
                scope.launch { dao.insertPhoto(SitePhotoEntity(siteId = siteId, uri = uri.toString())) }
            }
        }
    }

    SectionCard("Site Photos", "Gallery for showing work progress to the owner.") {
        Button(onClick = { picker.launch(arrayOf("image/*")) }, modifier = Modifier.fillMaxWidth()) {
            Text("Add progress photos")
        }
        if (photos.isEmpty()) {
            Text("No photos added yet.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                photos.forEach { photo ->
                    Card {
                        Column {
                            Image(
                                painter = rememberAsyncImagePainter(Uri.parse(photo.uri)),
                                contentDescription = photo.caption,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(formatDate(photo.capturedAt), fontWeight = FontWeight.Bold)
                                OutlinedButton(onClick = { scope.launch { dao.deletePhoto(photo.id) } }) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RatesTab(activeSite: SiteEntity?, rates: List<RateEntity>, dao: NammaMistriDao) {
    val scope = rememberCoroutineScope()
    SectionCard("Standard Rates", "User-updated local material and wage prices.") {
        activeSite?.let {
            Text("${it.name} ${it.location}".trim(), fontWeight = FontWeight.Bold)
        }
        if (rates.isEmpty()) {
            Text("Rates are being prepared.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rates.forEach { rate ->
                    var value by remember(rate.id, rate.value) { mutableStateOf(rate.value.toInt().toString()) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(rate.label, fontWeight = FontWeight.Bold)
                            Text("Per ${rate.unit}", color = Color.DarkGray)
                        }
                        Spacer(Modifier.width(12.dp))
                        OutlinedTextField(
                            value = value,
                            onValueChange = {
                                value = it
                                scope.launch { dao.updateRate(rate.id, it.toDoubleOrZero()) }
                            },
                            modifier = Modifier.width(130.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        activeSite?.let { site ->
                            scope.launch {
                                dao.deleteRatesForSite(site.id)
                                dao.insertRates(defaultRates(site.id))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset standard rates")
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Text(subtitle, color = Color.DarkGray)
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FieldGrid(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
    }
}

@Composable
private fun NumberField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true
    )
}

@Composable
private fun LargeTextField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        singleLine = true
    )
}

@Composable
private fun MetricCard(label: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E8))
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, color = Color.DarkGray, fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun ListCard(title: String, subtitle: String, onDelete: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F1E6))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, fontWeight = FontWeight.Black)
                Text(subtitle, color = Color.DarkGray)
            }
            OutlinedButton(onClick = onDelete) {
                Text("Delete")
            }
        }
    }
}

private fun calculateMaterials(
    length: String,
    width: String,
    height: String,
    openings: String,
    thickness: String,
    mortarRatio: String,
    rates: List<RateEntity>
): MaterialResult {
    val lengthMeters = length.toDoubleOrZero()
    val widthMeters = width.toDoubleOrZero()
    val heightMeters = height.toDoubleOrZero()
    val thicknessMeters = thickness.toDoubleOrZero().coerceAtLeast(0.01)
    val openingsSqm = openings.toDoubleOrZero()
    val ratioSand = mortarRatio.toDoubleOrZero().toInt().coerceAtLeast(1)

    val wallArea = ((2 * (lengthMeters + widthMeters) * heightMeters) - openingsSqm).coerceAtLeast(0.0)
    val wallVolume = wallArea * thicknessMeters
    val bricks = kotlin.math.ceil(wallVolume / (0.2 * 0.1 * 0.1)).toInt()
    val dryMortar = wallVolume * 0.30 * 1.33
    val cementVolume = dryMortar * (1.0 / (1 + ratioSand))
    val sandVolume = dryMortar * (ratioSand.toDouble() / (1 + ratioSand))
    val cementBags = kotlin.math.ceil(cementVolume / 0.035).toInt()
    val cost = bricks * rateValue(rates, "brick", 9.0) +
        cementBags * rateValue(rates, "cement", 430.0) +
        sandVolume * rateValue(rates, "sand", 1700.0) +
        if (wallVolume > 0) rateValue(rates, "transport", 1200.0) else 0.0

    return MaterialResult(wallVolume, bricks, cementBags, sandVolume, cost)
}

private fun rateValue(rates: List<RateEntity>, key: String, fallback: Double): Double =
    rates.firstOrNull { it.rateKey == key }?.value ?: fallback

private fun String.toDoubleOrZero(): Double = toDoubleOrNull() ?: 0.0

private fun Double.format2(): String = String.format(Locale.US, "%.2f", this)

private fun money(value: Double): String =
    NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("en").setRegion("IN").build()).format(value)

private fun formatDate(time: Long): String =
    DateFormat.format("dd MMM yyyy, hh:mm a", time).toString()
