package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BiharDistrict
import com.example.data.BiharLandData
import com.example.data.MarketplaceConstants
import com.example.data.PropertyListing
import com.example.data.SavedProperty
import com.example.data.UserProfile
import com.example.ui.components.DistrictPickerBottomSheet
import com.example.ui.theme.BiharEmerald
import com.example.ui.theme.PropertyAmber
import com.example.ui.theme.RoyalNavy
import com.example.viewmodel.CloudUiState
import com.example.viewmodel.MarketSortOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyLandScreen(
    isHindi: Boolean,
    propertiesState: CloudUiState<List<PropertyListing>>,
    savedProperties: List<SavedProperty>,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onToggleSave: (PropertyListing, Boolean) -> Unit,
    onSubmitLead: (PropertyListing, String, String, String, () -> Unit) -> Unit,
    onOpenSellLand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedDistrictFilter by remember { mutableStateOf<String?>(null) }
    var selectedTypeFilter by remember { mutableStateOf<String?>(null) }
    var sortOption by remember { mutableStateOf(MarketSortOption.NEWEST) }
    var showDistrictPicker by remember { mutableStateOf(false) }
    var selectedDetailProperty by remember { mutableStateOf<PropertyListing?>(null) }
    var leadDialogProperty by remember { mutableStateOf<PropertyListing?>(null) }

    val savedIds = remember(savedProperties) { savedProperties.map { it.propertyId }.toSet() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header + Search + Filters
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "ज़मीन खरीदें (सत्यापित प्लॉट)" else "Buy Verified Land & Plots",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isHindi) "बिहार के 38 जिलों की सत्यापित प्रॉपर्टी देखें" else "Browse verified plots & homes across 38 Bihar districts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onOpenSellLand,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PropertyAmber),
                        modifier = Modifier.testTag("buy_screen_sell_cta")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isHindi) "बेचें" else "Sell", style = MaterialTheme.typography.labelLarge)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("buy_land_search_input"),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = {
                        Text(if (isHindi) "प्लॉट, मौजा, प्रखंड या लैंडमार्क खोजें..." else "Search plot, mauza, block, or landmark...")
                    },
                    shape = RoundedCornerShape(14.dp)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedDistrictFilter != null,
                            onClick = {
                                if (selectedDistrictFilter != null) selectedDistrictFilter = null
                                else showDistrictPicker = true
                            },
                            modifier = Modifier.testTag("buy_filter_district"),
                            label = {
                                Text(
                                    selectedDistrictFilter ?: if (isHindi) "सभी 38 ज़िले" else "All 38 Districts"
                                )
                            },
                            leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    items(MarketplaceConstants.propertyTypes) { type ->
                        FilterChip(
                            selected = selectedTypeFilter == type,
                            onClick = { selectedTypeFilter = if (selectedTypeFilter == type) null else type },
                            label = { Text(type) }
                        )
                    }
                    items(MarketSortOption.entries) { opt ->
                        FilterChip(
                            selected = sortOption == opt,
                            onClick = { sortOption = opt },
                            label = { Text(if (isHindi) opt.labelHi else opt.labelEn) }
                        )
                    }
                }
            }
        }

        // Listings Content
        Box(modifier = Modifier.fillMaxSize()) {
            when (propertiesState) {
                is CloudUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is CloudUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = propertiesState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                is CloudUiState.Success -> {
                    val filtered = remember(propertiesState.data, searchQuery, selectedDistrictFilter, selectedTypeFilter, sortOption) {
                        val q = searchQuery.trim().lowercase()
                        val list = propertiesState.data.filter { p ->
                            val matchesDist = selectedDistrictFilter == null || p.district == selectedDistrictFilter
                            val matchesType = selectedTypeFilter == null || p.propertyType == selectedTypeFilter
                            val matchesQ = q.isEmpty() || listOf(
                                p.title, p.district, p.block, p.mauja, p.khesra, p.landmark
                            ).any { it.lowercase().contains(q) }
                            matchesDist && matchesType && matchesQ
                        }
                        when (sortOption) {
                            MarketSortOption.NEWEST -> list
                            MarketSortOption.PRICE_LOW -> list.sortedBy { it.priceNumeric }
                            MarketSortOption.PRICE_HIGH -> list.sortedByDescending { it.priceNumeric }
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.HomeWork,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = if (isHindi) "अभी इस फ़िल्टर में कोई सत्यापित ज़मीन नहीं मिली" else "No verified land listings match this filter yet",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = if (isHindi) {
                                            "आप फ़िल्टर हटा सकते हैं या अपनी ज़मीन बेचने के लिए सबसे पहले लिस्ट कर सकते हैं।"
                                        } else {
                                            "Try clearing filters or be the first to list a property for sale."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = onOpenSellLand,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BiharEmerald)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isHindi) "अपनी ज़मीन बेचने के लिए डालें" else "List Your Land Now")
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp)
                                .align(Alignment.TopCenter),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { prop ->
                                val isSaved = prop.id in savedIds
                                PropertyMarketCard(
                                    property = prop,
                                    isHindi = isHindi,
                                    isSaved = isSaved,
                                    onToggleSave = { onToggleSave(prop, isSaved) },
                                    onOpenDetails = { selectedDetailProperty = prop },
                                    onOpenMaps = {
                                        openPropertyInMaps(context, prop)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDistrictPicker) {
        val currentDist: BiharDistrict = BiharLandData.biharDistricts.firstOrNull { it.nameHi == selectedDistrictFilter }
            ?: BiharLandData.biharDistricts.first()
        DistrictPickerBottomSheet(
            isHindi = isHindi,
            selectedDistrict = currentDist,
            onSelect = { selectedDistrictFilter = it.nameHi },
            onDismiss = { showDistrictPicker = false }
        )
    }

    selectedDetailProperty?.let { prop ->
        PropertyDetailSheet(
            property = prop,
            isHindi = isHindi,
            onDismiss = { selectedDetailProperty = null },
            onRequestCallback = {
                selectedDetailProperty = null
                leadDialogProperty = prop
            }
        )
    }

    leadDialogProperty?.let { prop ->
        BuyerInquiryDialog(
            property = prop,
            userProfile = userProfile,
            isHindi = isHindi,
            isBusy = isBusy,
            onDismiss = { leadDialogProperty = null },
            onSubmit = { name, phone, msg ->
                onSubmitLead(prop, name, phone, msg) {
                    leadDialogProperty = null
                }
            }
        )
    }
}

@Composable
private fun PropertyMarketCard(
    property: PropertyListing,
    isHindi: Boolean,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onOpenDetails: () -> Unit,
    onOpenMaps: () -> Unit
) {
    Card(
        onClick = onOpenDetails,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("market_property_card_${property.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BiharEmerald.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = BiharEmerald, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (isHindi) "सत्यापित" else "Verified",
                                style = MaterialTheme.typography.labelSmall,
                                color = BiharEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PropertyAmber.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = property.propertyType,
                            style = MaterialTheme.typography.labelSmall,
                            color = PropertyAmber,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("save_property_btn_${property.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isHindi) "सेव करें" else "Save",
                        tint = if (isSaved) Color(0xFFD81B60) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = property.priceText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = BiharEmerald,
                    fontWeight = FontWeight.Bold
                )
                if (property.negotiable) {
                    Text(
                        text = if (isHindi) "(बातचीत संभव)" else "(Negotiable)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = property.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(property.district, property.block, property.mauja.takeIf { it.isNotBlank() }?.let { "मौजा: $it" })
                        .filterNotNull()
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Key Plot Specs Row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SpecCell(label = if (isHindi) "रकबा" else "Area", value = property.areaText)
                    SpecCell(label = if (isHindi) "खाता" else "Khata", value = property.khata.ifBlank { "—" })
                    SpecCell(label = if (isHindi) "खेसरा" else "Khesra", value = property.khesra.ifBlank { "—" })
                }
            }

            if (property.roadDistance.isNotBlank() || property.roadType.isNotBlank()) {
                Text(
                    text = "🛣️ ${listOf(property.roadDistance, property.roadType, property.roadWidth).filter { it.isNotBlank() }.joinToString(" • ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenDetails,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy)
                ) {
                    Text(if (isHindi) "पूरा विवरण व संपर्क" else "Details & Contact", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenMaps,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Maps")
                }
            }
        }
    }
}

@Composable
private fun SpecCell(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PropertyDetailSheet(
    property: PropertyListing,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onRequestCallback: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BiharEmerald.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (isHindi) "✔ सत्यापित (${property.verifiedChecksCount}/6 जाँच)" else "✔ Verified (${property.verifiedChecksCount}/6 checks)",
                        style = MaterialTheme.typography.labelSmall,
                        color = BiharEmerald,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PropertyAmber.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = property.propertyType,
                        style = MaterialTheme.typography.labelSmall,
                        color = PropertyAmber,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(property.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = property.priceText + if (property.negotiable) (if (isHindi) " (बातचीत संभव)" else " (Negotiable)") else "",
                style = MaterialTheme.typography.headlineSmall,
                color = BiharEmerald,
                fontWeight = FontWeight.Bold
            )

            OutlinedButton(
                onClick = { openPropertyInMaps(context, property) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isHindi) "Google Maps में लोकेशन व रास्ता देखें" else "Open Location & Directions in Google Maps")
            }

            HorizontalDivider()

            DetailRow(if (isHindi) "ज़िला / अनुमंडल / प्रखंड" else "District / Block", listOf(property.district, property.subdivision, property.block).filter { it.isNotBlank() }.joinToString(" • "))
            DetailRow(if (isHindi) "मौजा / खाता / खेसरा" else "Mauza / Khata / Khesra", "${property.mauja.ifBlank { "—" }} / ${property.khata.ifBlank { "—" }} / ${property.khesra.ifBlank { "—" }}")
            DetailRow(if (isHindi) "कुल रकबा" else "Total Area", property.areaText)
            DetailRow(if (isHindi) "प्लॉट दिशा" else "Facing", property.facing)
            DetailRow(if (isHindi) "मेन रोड से दूरी" else "Main Road Distance", property.roadDistance)
            DetailRow(if (isHindi) "सड़क का प्रकार" else "Road Type", property.roadType)
            DetailRow(if (isHindi) "रास्ते की चौड़ाई" else "Road Width", property.roadWidth)
            DetailRow(if (isHindi) "प्लॉट तक रास्ता" else "Access Path", property.pathAccess)
            DetailRow(if (isHindi) "नजदीकी स्थान" else "Nearby Landmark", property.landmark)
            DetailRow(if (isHindi) "उत्तर में (North)" else "North", property.boundaryNorth)
            DetailRow(if (isHindi) "दक्षिण में (South)" else "South", property.boundarySouth)
            DetailRow(if (isHindi) "पूरब में (East)" else "East", property.boundaryEast)
            DetailRow(if (isHindi) "पश्चिम में (West)" else "West", property.boundaryWest)
            DetailRow(if (isHindi) "विक्रेता" else "Seller", property.sellerName)

            if (property.amenities.isNotEmpty()) {
                Text(if (isHindi) "उपलब्ध सुविधाएँ" else "Amenities", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    property.amenities.forEach { amenity ->
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Text(amenity, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                }
            }

            if (property.notes.isNotBlank()) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
                    Text(
                        text = property.notes,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRequestCallback,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_request_callback_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BiharEmerald)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "कॉल बैक / रुचि भेजें" else "Send Inquiry")
                }

                OutlinedButton(
                    onClick = {
                        val shareText = "${property.title} — ${property.priceText}, ${property.areaText}, ${property.district}\n${property.mapLink}"
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText.trim())
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Plot"))
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BuyerInquiryDialog(
    property: PropertyListing,
    userProfile: UserProfile?,
    isHindi: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(userProfile?.fullName ?: "") }
    var phone by remember { mutableStateOf(userProfile?.phone ?: "") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isHindi) "खरीदार पूछताछ / कॉल-बैक भेजें" else "Send Buyer Inquiry")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = property.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text(if (isHindi) "आपका नाम *" else "Your Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("inquiry_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' }.take(15) },
                    label = { Text(if (isHindi) "मोबाइल / WhatsApp *" else "Phone / WhatsApp *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("inquiry_phone_input")
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it.take(300) },
                    label = { Text(if (isHindi) "संदेश (वैकल्पिक)" else "Message (Optional)") },
                    placeholder = { Text(if (isHindi) "जैसे: रविवार को प्लॉट देखना है" else "e.g. Want to visit plot on Sunday") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(name, phone, message) },
                enabled = !isBusy && name.trim().isNotEmpty() && phone.trim().length >= 7,
                modifier = Modifier.testTag("inquiry_submit_button")
            ) {
                Text(if (isHindi) "अनुरोध भेजें" else "Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "रद्द करें" else "Cancel")
            }
        }
    )
}

private fun openPropertyInMaps(context: android.content.Context, property: PropertyListing) {
    val uriString = if (property.mapLink.startsWith("http://") || property.mapLink.startsWith("https://")) {
        property.mapLink
    } else {
        val query = listOf(property.mauja, property.block, property.district, "Bihar")
            .filter { it.isNotBlank() }
            .joinToString(" ")
        "https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}"
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uriString)))
    }
}
