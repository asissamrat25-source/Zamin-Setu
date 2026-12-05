package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BiharDistrict
import com.example.data.BiharLandData
import com.example.data.MarketplaceConstants
import com.example.data.PropertyListing
import com.example.data.UserProfile
import com.example.ui.components.DistrictPickerBottomSheet
import com.example.ui.theme.BiharEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.PropertyAmber
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronOrange

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SellLandScreen(
    isHindi: Boolean,
    isAdmin: Boolean,
    isBusy: Boolean,
    selectedDistrict: BiharDistrict,
    userDisplayName: String,
    userProfile: UserProfile?,
    onOpenProfile: () -> Unit,
    onSubmitListing: (PropertyListing, Boolean, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    // Section 1: Basic Info & Location
    var title by rememberSaveable { mutableStateOf("") }
    var propertyType by rememberSaveable { mutableStateOf(MarketplaceConstants.propertyTypes.first()) }
    var facing by rememberSaveable { mutableStateOf(MarketplaceConstants.facingOptions.first()) }
    var districtNameHi by rememberSaveable { mutableStateOf(userProfile?.district?.ifBlank { selectedDistrict.nameHi } ?: selectedDistrict.nameHi) }
    var subdivision by rememberSaveable { mutableStateOf("") }
    var block by rememberSaveable { mutableStateOf("") }
    var mauja by rememberSaveable { mutableStateOf("") }
    var khata by rememberSaveable { mutableStateOf("") }
    var khesra by rememberSaveable { mutableStateOf("") }
    var areaText by rememberSaveable { mutableStateOf("") }
    var priceText by rememberSaveable { mutableStateOf("") }
    var negotiable by rememberSaveable { mutableStateOf(true) }

    // Section 2: Road & Amenities
    var roadDistance by rememberSaveable { mutableStateOf("") }
    var roadType by rememberSaveable { mutableStateOf(MarketplaceConstants.roadTypes.first()) }
    var roadWidth by rememberSaveable { mutableStateOf("") }
    var pathAccess by rememberSaveable { mutableStateOf(MarketplaceConstants.pathAccessOptions.first()) }
    var landmark by rememberSaveable { mutableStateOf("") }
    val selectedAmenities = remember { mutableStateListOf<String>() }

    // Section 3: Chauhaddi & Notes
    var boundaryNorth by rememberSaveable { mutableStateOf("") }
    var boundarySouth by rememberSaveable { mutableStateOf("") }
    var boundaryEast by rememberSaveable { mutableStateOf("") }
    var boundaryWest by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    // Section 4: Google Maps link
    var mapLink by rememberSaveable { mutableStateOf("") }

    // Section 5: Seller Info & Declaration
    var sellerName by rememberSaveable { mutableStateOf(userProfile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName) }
    var sellerPhone by rememberSaveable { mutableStateOf(userProfile?.phone.orEmpty()) }
    var declarationAccepted by rememberSaveable { mutableStateOf(false) }
    var publishVerifiedIfAdmin by rememberSaveable { mutableStateOf(false) }

    var validationError by remember { mutableStateOf<String?>(null) }
    var showDistrictSheet by remember { mutableStateOf(false) }

    // Sync seller autofill once userProfile arrives if user hasn't typed yet
    LaunchedEffect(userProfile?.fullName, userProfile?.phone, userProfile?.district) {
        if (userProfile != null) {
            if (sellerName.isBlank() && userProfile.fullName.isNotBlank()) {
                sellerName = userProfile.fullName
            }
            if (sellerPhone.isBlank() && userProfile.phone.isNotBlank()) {
                sellerPhone = userProfile.phone
            }
        }
    }

    val subdivisions = remember(districtNameHi) {
        MarketplaceConstants.subdivisionsFor(districtNameHi)
    }
    LaunchedEffect(districtNameHi, subdivisions) {
        if (subdivision !in subdivisions) {
            subdivision = subdivisions.firstOrNull().orEmpty()
        }
    }

    val blocks = remember(districtNameHi, subdivision) {
        MarketplaceConstants.blocksFor(districtNameHi, subdivision)
    }
    LaunchedEffect(districtNameHi, subdivision, blocks) {
        if (block !in blocks) {
            block = blocks.firstOrNull().orEmpty()
        }
    }

    val currentDistrictObj = remember(districtNameHi) {
        BiharLandData.biharDistricts.firstOrNull { it.nameHi == districtNameHi } ?: selectedDistrict
    }

    fun resetForm() {
        title = ""
        mauja = ""
        khata = ""
        khesra = ""
        areaText = ""
        priceText = ""
        roadDistance = ""
        roadWidth = ""
        landmark = ""
        selectedAmenities.clear()
        boundaryNorth = ""
        boundarySouth = ""
        boundaryEast = ""
        boundaryWest = ""
        notes = ""
        mapLink = ""
        declarationAccepted = false
        validationError = null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Header
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(DeepNavy, RoyalNavy, DeepEmerald)
                                )
                            )
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MarigoldGold.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, MarigoldGold.copy(alpha = 0.5f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddLocationAlt,
                                        contentDescription = null,
                                        tint = MarigoldGold,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isHindi) "अपनी ज़मीन बेचने के लिए लिस्ट करें" else "List Your Land for Sale",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MarigoldGold
                                    )
                                    Text(
                                        text = if (isHindi) {
                                            "सत्यापन के बाद आपकी प्रॉपर्टी 'ज़मीन खरीदें' मार्केटप्लेस में लाइव दिखेगी।"
                                        } else {
                                            "Once verified, your listing goes live in the Buy Land marketplace."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().height(4.dp)) {
                        Box(modifier = Modifier.weight(1f).height(4.dp).background(SaffronOrange))
                        Box(modifier = Modifier.weight(1f).height(4.dp).background(MarigoldGold))
                        Box(modifier = Modifier.weight(1f).height(4.dp).background(BiharEmerald))
                    }
                }
            }

            // Helpful banner if profile is incomplete
            if (userProfile == null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = PropertyAmber.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PropertyAmber.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = PropertyAmber,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) "प्रोफाइल सेव करें (वैकल्पिक)" else "Complete Seller Profile (Optional)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isHindi) {
                                        "प्रोफाइल बनाने पर नाम, फोन व जिला अपने-आप भर जाएंगे।"
                                    } else {
                                        "Saving your profile auto-fills your name, phone, and district."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("sell_goto_profile_button")
                            ) {
                                Text(if (isHindi) "प्रोफाइल" else "Profile")
                            }
                        }
                    }
                }
            }

            // SECTION 1: Basic Info & Bihar Location
            item {
                SellSectionCard(
                    title = if (isHindi) "1. ज़मीन का मूल विवरण व स्थान" else "1. Basic Plot Details & Location",
                    icon = Icons.Filled.HomeWork,
                    accent = RoyalNavy
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 160) title = it },
                        label = { Text(if (isHindi) "शीर्षक (वैकल्पिक — खाली छोड़ने पर स्वतः बनेगा)" else "Title (optional — auto-generated)") },
                        placeholder = { Text(if (isHindi) "जैसे: दानापुर मेन रोड के पास 2 कट्ठा आवासीय प्लॉट" else "e.g., 2 Kattha Residential Plot near Danapur") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sell_title_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text(
                        text = if (isHindi) "ज़मीन / प्रॉपर्टी का प्रकार *" else "Property Type *",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MarketplaceConstants.propertyTypes.forEach { type ->
                            FilterChip(
                                selected = propertyType == type,
                                onClick = { propertyType = type },
                                label = { Text(type) },
                                modifier = Modifier.testTag("sell_type_$type")
                            )
                        }
                    }

                    Text(
                        text = if (isHindi) "प्लॉट का मुख (Facing)" else "Plot Facing",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MarketplaceConstants.facingOptions.forEach { option ->
                            FilterChip(
                                selected = facing == option,
                                onClick = { facing = option },
                                label = { Text(option) }
                            )
                        }
                    }

                    // District Picker Row
                    Surface(
                        onClick = { showDistrictSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sell_district_selector")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = RoyalNavy
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) "जिला (38 बिहार जिले) *" else "District (38 Bihar Districts) *",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${currentDistrictObj.nameHi} (${currentDistrictObj.nameEn})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Icon(Icons.Filled.ExpandMore, contentDescription = null)
                        }
                    }

                    // Cascading Subdivision Chips
                    Text(
                        text = if (isHindi) "अनुमंडल (Subdivision)" else "Subdivision",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        subdivisions.forEach { sub ->
                            FilterChip(
                                selected = subdivision == sub,
                                onClick = { subdivision = sub },
                                label = { Text(sub) }
                            )
                        }
                    }

                    // Cascading Block Chips
                    Text(
                        text = if (isHindi) "प्रखंड / अंचल (Block / Circle)" else "Block / Anchal",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        blocks.forEach { blk ->
                            FilterChip(
                                selected = block == blk,
                                onClick = { block = blk },
                                label = { Text(blk) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = mauja,
                        onValueChange = { if (it.length <= 80) mauja = it },
                        label = { Text(if (isHindi) "मौजा / गाँव / मोहल्ला" else "Mauza / Village / Locality") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sell_mauja_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = khata,
                            onValueChange = { if (it.length <= 40) khata = it },
                            label = { Text(if (isHindi) "खाता सं." else "Khata No.") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sell_khata_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = khesra,
                            onValueChange = { if (it.length <= 40) khesra = it },
                            label = { Text(if (isHindi) "खेसरा / प्लॉट सं." else "Khesra / Plot No.") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sell_khesra_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = areaText,
                            onValueChange = { if (it.length <= 60) areaText = it },
                            label = { Text(if (isHindi) "कुल क्षेत्रफल *" else "Total Area *") },
                            placeholder = { Text(if (isHindi) "जैसे: 2 कट्ठा / 6 डिसमिल" else "e.g., 2 Kattha / 1500 sq.ft") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sell_area_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { if (it.length <= 40) priceText = it },
                            label = { Text(if (isHindi) "अपेक्षित कीमत (₹) *" else "Asking Price (₹) *") },
                            placeholder = { Text(if (isHindi) "जैसे: ₹25,00,000" else "e.g., ₹25,00,000") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sell_price_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { negotiable = !negotiable }
                            .padding(vertical = 2.dp)
                    ) {
                        Checkbox(
                            checked = negotiable,
                            onCheckedChange = { negotiable = it },
                            modifier = Modifier.testTag("sell_negotiable_checkbox")
                        )
                        Text(
                            text = if (isHindi) "कीमत में बातचीत संभव है (Negotiable)" else "Price is Negotiable",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // SECTION 2: Road Connectivity & Amenities
            item {
                SellSectionCard(
                    title = if (isHindi) "2. सड़क, रास्ता व उपलब्ध सुविधाएँ" else "2. Road Connectivity & Amenities",
                    icon = Icons.Filled.Route,
                    accent = BiharEmerald
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = roadDistance,
                            onValueChange = { if (it.length <= 80) roadDistance = it },
                            label = { Text(if (isHindi) "मुख्य सड़क से दूरी" else "Main Road Distance") },
                            placeholder = { Text(if (isHindi) "जैसे: 200 मीटर / ऑन रोड" else "e.g., 200m / On Road") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = roadWidth,
                            onValueChange = { if (it.length <= 40) roadWidth = it },
                            label = { Text(if (isHindi) "सड़क की चौड़ाई" else "Road Width") },
                            placeholder = { Text(if (isHindi) "जैसे: 16 फीट" else "e.g., 16 ft") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Text(
                        text = if (isHindi) "सड़क का प्रकार" else "Road Type",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MarketplaceConstants.roadTypes.forEach { rt ->
                            FilterChip(
                                selected = roadType == rt,
                                onClick = { roadType = rt },
                                label = { Text(rt) }
                            )
                        }
                    }

                    Text(
                        text = if (isHindi) "प्लॉट तक रास्ता (Access)" else "Path Access",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MarketplaceConstants.pathAccessOptions.forEach { access ->
                            FilterChip(
                                selected = pathAccess == access,
                                onClick = { pathAccess = access },
                                label = { Text(access) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = landmark,
                        onValueChange = { if (it.length <= 160) landmark = it },
                        label = { Text(if (isHindi) "नज़दीकी लैंडमार्क (स्कूल / चौक / अस्पताल)" else "Nearby Landmark") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text(
                        text = if (isHindi) "उपलब्ध सुविधाएँ चुनें (Amenities)" else "Available Amenities",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MarketplaceConstants.amenityOptions.forEach { amenity ->
                            val isSelected = amenity in selectedAmenities
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) selectedAmenities.remove(amenity)
                                    else selectedAmenities.add(amenity)
                                },
                                label = { Text(amenity) }
                            )
                        }
                    }
                }
            }

            // SECTION 3: Chauhaddi & Description
            item {
                SellSectionCard(
                    title = if (isHindi) "3. चौहद्दी (Chauhaddi) व विशेष जानकारी" else "3. Plot Boundaries (Chauhaddi) & Notes",
                    icon = Icons.Filled.CompassCalibration,
                    accent = PropertyAmber
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = boundaryNorth,
                            onValueChange = { if (it.length <= 80) boundaryNorth = it },
                            label = { Text(if (isHindi) "उत्तर (North)" else "North") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = boundarySouth,
                            onValueChange = { if (it.length <= 80) boundarySouth = it },
                            label = { Text(if (isHindi) "दक्षिण (South)" else "South") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = boundaryEast,
                            onValueChange = { if (it.length <= 80) boundaryEast = it },
                            label = { Text(if (isHindi) "पूरब (East)" else "East") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = boundaryWest,
                            onValueChange = { if (it.length <= 80) boundaryWest = it },
                            label = { Text(if (isHindi) "पश्चिम (West)" else "West") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { if (it.length <= 500) notes = it },
                        label = { Text(if (isHindi) "अतिरिक्त विवरण (जैसे: दाख़िल-ख़ारिज अप-टू-डेट है)" else "Additional Notes (mutation status, highlights)") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // SECTION 4: Google Maps Link
            item {
                SellSectionCard(
                    title = if (isHindi) "4. Google Maps लोकेशन लिंक (वैकल्पिक)" else "4. Google Maps Location Link (Optional)",
                    icon = Icons.Filled.Map,
                    accent = RoyalNavy
                ) {
                    OutlinedTextField(
                        value = mapLink,
                        onValueChange = { if (it.length <= 300) mapLink = it },
                        label = { Text(if (isHindi) "Google Maps शेयर लिंक पेस्ट करें" else "Paste Google Maps share URL") },
                        placeholder = { Text("https://maps.google.com/...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sell_map_link_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Text(
                        text = if (isHindi) {
                            "लोकेशन लिंक देने से खरीदार को प्लॉट की जगह और नज़दीकी सड़क देखने में आसानी होती है।"
                        } else {
                            "Adding a Google Maps link helps buyers locate your plot easily."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // SECTION 5: Seller Contact & Submit
            item {
                SellSectionCard(
                    title = if (isHindi) "5. विक्रेता संपर्क व घोषणा" else "5. Seller Contact & Declaration",
                    icon = Icons.Filled.Person,
                    accent = DeepEmerald
                ) {
                    OutlinedTextField(
                        value = sellerName,
                        onValueChange = { if (it.length <= 80) sellerName = it },
                        label = { Text(if (isHindi) "विक्रेता / मालिक का नाम *" else "Seller / Owner Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sell_seller_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = sellerPhone,
                        onValueChange = { if (it.length <= 20) sellerPhone = it },
                        label = { Text(if (isHindi) "मोबाइल / व्हाट्सएप नंबर *" else "Mobile / WhatsApp Number *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sell_seller_phone_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { declarationAccepted = !declarationAccepted }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = declarationAccepted,
                                onCheckedChange = { declarationAccepted = it },
                                modifier = Modifier.testTag("sell_declaration_checkbox")
                            )
                            Text(
                                text = if (isHindi) {
                                    "मैं प्रमाणित करता/करती हूँ कि दी गई भूमि की जानकारी सत्य है और मैं इसे बेचने के लिए अधिकृत हूँ।"
                                } else {
                                    "I confirm that the land details provided above are accurate and I am authorized to list this property."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }

                    if (isAdmin) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BiharEmerald.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, BiharEmerald.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        tint = BiharEmerald
                                    )
                                    Text(
                                        text = if (isHindi) "एडमिन: सीधे सत्यापित (Live) प्रकाशित करें" else "Admin: Publish directly as Verified (Live)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BiharEmerald
                                    )
                                }
                                Switch(
                                    checked = publishVerifiedIfAdmin,
                                    onCheckedChange = { publishVerifiedIfAdmin = it },
                                    modifier = Modifier.testTag("sell_admin_direct_live_switch")
                                )
                            }
                        }
                    }

                    if (validationError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = validationError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val trimmedMap = mapLink.trim()
                            val cleanDigits = sellerPhone.filter { it.isDigit() }
                            validationError = when {
                                areaText.isBlank() -> if (isHindi) "कृपया कुल क्षेत्रफल दर्ज करें।" else "Please enter total area."
                                priceText.isBlank() -> if (isHindi) "कृपया अपेक्षित कीमत दर्ज करें।" else "Please enter asking price."
                                sellerName.isBlank() -> if (isHindi) "कृपया विक्रेता का नाम दर्ज करें।" else "Please enter seller name."
                                cleanDigits.length < 7 -> if (isHindi) "कृपया मान्य मोबाइल नंबर दर्ज करें।" else "Please enter a valid phone number."
                                trimmedMap.isNotEmpty() && !trimmedMap.startsWith("http://") && !trimmedMap.startsWith("https://") ->
                                    if (isHindi) "Google Maps लिंक https:// से शुरू होना चाहिए।" else "Map link must start with https://"
                                !declarationAccepted -> if (isHindi) "कृपया घोषणा चेकबॉक्स चुनें।" else "Please accept the seller declaration."
                                else -> null
                            }

                            if (validationError == null) {
                                val draft = PropertyListing(
                                    title = title.trim(),
                                    propertyType = propertyType,
                                    facing = facing,
                                    district = districtNameHi,
                                    subdivision = subdivision,
                                    block = block,
                                    mauja = mauja.trim(),
                                    khata = khata.trim(),
                                    khesra = khesra.trim(),
                                    areaText = areaText.trim(),
                                    priceText = priceText.trim(),
                                    negotiable = negotiable,
                                    roadDistance = roadDistance.trim(),
                                    roadType = roadType,
                                    roadWidth = roadWidth.trim(),
                                    pathAccess = pathAccess,
                                    landmark = landmark.trim(),
                                    amenities = selectedAmenities.toList(),
                                    boundaryNorth = boundaryNorth.trim(),
                                    boundarySouth = boundarySouth.trim(),
                                    boundaryEast = boundaryEast.trim(),
                                    boundaryWest = boundaryWest.trim(),
                                    notes = notes.trim(),
                                    mapLink = trimmedMap,
                                    sellerName = sellerName.trim(),
                                    sellerPhone = sellerPhone.trim()
                                )
                                onSubmitListing(draft, publishVerifiedIfAdmin) {
                                    resetForm()
                                }
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("sell_submit_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BiharEmerald)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (isHindi) {
                                if (publishVerifiedIfAdmin && isAdmin) "सीधे लाइव प्रकाशित करें" else "सत्यापन हेतु ज़मीन जमा करें"
                            } else {
                                if (publishVerifiedIfAdmin && isAdmin) "Publish Live Now" else "Submit Land for Verification"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showDistrictSheet) {
        DistrictPickerBottomSheet(
            isHindi = isHindi,
            selectedDistrict = currentDistrictObj,
            onSelect = { picked ->
                districtNameHi = picked.nameHi
            },
            onDismiss = { showDistrictSheet = false }
        )
    }
}

@Composable
private fun SellSectionCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.13f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}
