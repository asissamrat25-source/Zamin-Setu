package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BiharLandData
import com.example.data.ChecklistItem
import com.example.ui.components.formatDecimal
import com.example.ui.theme.BiharEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.PropertyAmber
import com.example.ui.theme.RoyalNavy
import com.example.viewmodel.DealCardDraft
import com.example.viewmodel.DealIntent
import com.example.viewmodel.LandUnit
import com.example.viewmodel.PropertyCategory
import com.example.viewmodel.ZameenSetuUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyHubScreen(
    uiState: ZameenSetuUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onToggleCheckItem: (String) -> Unit,
    onUpdateDealDraft: ((DealCardDraft) -> DealCardDraft) -> Unit,
    onBuildShareText: () -> String,
    onOpenPortal: (String) -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val hi = uiState.isHindi

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (onNavigateBack != null) 8.dp else 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onNavigateBack != null) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.testTag("property_hub_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (hi) "वापस" else "Back"
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hi) "प्लॉट / घर जांच व डील हब" else "Plot & Home Safe-Buy Hub",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PropertyAmber
                        )
                        Text(
                            text = if (hi) {
                                "सुरक्षित खरीद जांच, डील कार्ड शेयर व दाखिल-खारिज दस्तावेज"
                            } else {
                                "Safe purchase checklist, shareable deal card & mutation documents"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                PrimaryTabRow(selectedTabIndex = selectedSubTab) {
                    Tab(
                        selected = selectedSubTab == 0,
                        onClick = { onSelectSubTab(0) },
                        modifier = Modifier.testTag("property_tab_checklist"),
                        text = { Text(if (hi) "खरीद जांच" else "Buy Guide") },
                        icon = { Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedSubTab == 1,
                        onClick = { onSelectSubTab(1) },
                        modifier = Modifier.testTag("property_tab_dealcard"),
                        text = { Text(if (hi) "डील कार्ड" else "Deal Card") },
                        icon = { Icon(Icons.Filled.CardMembership, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedSubTab == 2,
                        onClick = { onSelectSubTab(2) },
                        modifier = Modifier.testTag("property_tab_mutation"),
                        text = { Text(if (hi) "दस्तावेज" else "Mutation Docs") },
                        icon = { Icon(Icons.Filled.Checklist, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedSubTab) {
                0 -> ChecklistTabContent(
                    isHindi = hi,
                    items = BiharLandData.safeBuyChecklist,
                    checkedItems = uiState.checkedItems,
                    headerTitleHi = "जमीन या घर खरीदने से पहले 6 जरूरी जांच",
                    headerTitleEn = "6 Essential Checks Before Buying in Bihar",
                    headerAccent = BiharEmerald,
                    onToggle = onToggleCheckItem,
                    onOpenPortal = onOpenPortal,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                )
                1 -> DealCardBuilderTab(
                    uiState = uiState,
                    onUpdateDealDraft = onUpdateDealDraft,
                    onBuildShareText = onBuildShareText,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                )
                else -> ChecklistTabContent(
                    isHindi = hi,
                    items = BiharLandData.mutationDocsChecklist,
                    checkedItems = uiState.checkedItems,
                    headerTitleHi = "ऑनलाइन दाखिल-खारिज हेतु आवश्यक दस्तावेज",
                    headerTitleEn = "Documents Required for Online Mutation",
                    headerAccent = RoyalNavy,
                    onToggle = onToggleCheckItem,
                    onOpenPortal = onOpenPortal,
                    footerPortalId = "dakhil_kharij",
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                )
            }
        }
    }
}

@Composable
private fun ChecklistTabContent(
    isHindi: Boolean,
    items: List<ChecklistItem>,
    checkedItems: Set<String>,
    headerTitleHi: String,
    headerTitleEn: String,
    headerAccent: Color,
    onToggle: (String) -> Unit,
    onOpenPortal: (String) -> Unit,
    footerPortalId: String? = null,
    modifier: Modifier = Modifier
) {
    val doneCount = items.count { it.id in checkedItems }
    val progress = if (items.isEmpty()) 0f else doneCount.toFloat() / items.size.toFloat()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = headerAccent.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, headerAccent.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) headerTitleHi else headerTitleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = headerAccent
                        ) {
                            Text(
                                text = "$doneCount / ${items.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = headerAccent
                    )
                }
            }
        }

        items(items, key = { it.id }) { item ->
            val checked = item.id in checkedItems
            Card(
                onClick = { onToggle(item.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checklist_card_${item.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (checked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.dp,
                    if (checked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggle(item.id) }
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isHindi) item.titleHi else item.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHindi) item.detailHi else item.detailEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (item.linkedPortalId != null) {
                                TextButton(
                                    onClick = { onOpenPortal(item.linkedPortalId) },
                                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("checklist_portal_link_${item.id}")
                                ) {
                                    Text(if (isHindi) "पोर्टल पर अभी जांचें" else "Verify on Portal Now")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (footerPortalId != null) {
            item {
                Button(
                    onClick = { onOpenPortal(footerPortalId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("mutation_open_portal_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isHindi) "दाखिल-खारिज पोर्टल खोलें" else "Open Dakhil-Kharij Portal")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DealCardBuilderTab(
    uiState: ZameenSetuUiState,
    onUpdateDealDraft: ((DealCardDraft) -> DealCardDraft) -> Unit,
    onBuildShareText: () -> String,
    modifier: Modifier = Modifier
) {
    val hi = uiState.isHindi
    val draft = uiState.dealDraft
    val context = LocalContext.current
    val districtName = if (hi) uiState.selectedDistrict.nameHi else uiState.selectedDistrict.nameEn

    fun shareDealCard() {
        val text = onBuildShareText()
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(
                sendIntent,
                if (hi) "प्रॉपर्टी डील कार्ड शेयर करें" else "Share Property Deal Card"
            )
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live Branded Preview Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(DeepNavy, RoyalNavy, DeepEmerald)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_bihar_zameen_setu),
                                contentDescription = stringResource(R.string.cd_brand_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hi) draft.intent.labelHi else draft.intent.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MarigoldGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${if (hi) draft.category.labelHi else draft.category.labelEn} • $districtName",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (hi) "स्थान / मौजा" else "Locality / Mauza",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = draft.locality.ifBlank { if (hi) "अपना स्थान लिखें" else "Enter locality" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (hi) "क्षेत्रफल" else "Area",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = "${draft.areaText.ifBlank { "--" }} ${if (hi) draft.areaUnit.labelHi else draft.areaUnit.labelEn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MarigoldGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (hi) "कीमत: ₹${draft.priceText.ifBlank { "चर्चा पर" }}" else "Price: ₹${draft.priceText.ifBlank { "On Request" }}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = "${draft.roadWidthFeet.ifBlank { "--" }} ft • ${draft.facing}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // Form Fields
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (hi) "प्रॉपर्टी विवरण भरें" else "Enter Property Details",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DealIntent.entries.forEach { intent ->
                            FilterChip(
                                selected = draft.intent == intent,
                                onClick = { onUpdateDealDraft { it.copy(intent = intent) } },
                                label = { Text(if (hi) intent.labelHi else intent.labelEn) }
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PropertyCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = draft.category == cat,
                                onClick = { onUpdateDealDraft { it.copy(category = cat) } },
                                label = { Text(if (hi) cat.labelHi else cat.labelEn) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = draft.locality,
                        onValueChange = { v -> onUpdateDealDraft { it.copy(locality = v) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deal_locality_input"),
                        label = { Text(if (hi) "मौजा / मोहल्ला / नजदीकी लैंडमार्क" else "Mauza / Locality / Landmark") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = draft.areaText,
                            onValueChange = { v -> onUpdateDealDraft { it.copy(areaText = v) } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("deal_area_input"),
                            label = { Text(if (hi) "रकबा / क्षेत्रफल" else "Area") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = draft.priceText,
                            onValueChange = { v -> onUpdateDealDraft { it.copy(priceText = v) } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("deal_price_input"),
                            label = { Text(if (hi) "कीमत (जैसे 25 लाख)" else "Asking Price") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    val quickUnits = listOf(LandUnit.KATTHA, LandUnit.DISMIL, LandUnit.SQ_FEET, LandUnit.DHUR, LandUnit.BIGHA)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickUnits) { unit ->
                            FilterChip(
                                selected = draft.areaUnit == unit,
                                onClick = { onUpdateDealDraft { it.copy(areaUnit = unit) } },
                                label = { Text(if (hi) unit.labelHi else unit.labelEn) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = draft.roadWidthFeet,
                            onValueChange = { v -> onUpdateDealDraft { it.copy(roadWidthFeet = v.filter { c -> c.isDigit() }) } },
                            modifier = Modifier.weight(1f),
                            label = { Text(if (hi) "रास्ता (फीट)" else "Road (ft)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = draft.facing,
                            onValueChange = { v -> onUpdateDealDraft { it.copy(facing = v) } },
                            modifier = Modifier.weight(1f),
                            label = { Text(if (hi) "मुख (Facing)" else "Facing") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = draft.contactName,
                            onValueChange = { v -> onUpdateDealDraft { it.copy(contactName = v) } },
                            modifier = Modifier.weight(1f),
                            label = { Text(if (hi) "संपर्क नाम" else "Contact Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = draft.contactPhone,
                            onValueChange = { v -> onUpdateDealDraft { it.copy(contactPhone = v.filter { c -> c.isDigit() || c == '+' }.take(13)) } },
                            modifier = Modifier.weight(1f),
                            label = { Text(if (hi) "मोबाइल नंबर" else "Phone") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    OutlinedTextField(
                        value = draft.note,
                        onValueChange = { v -> onUpdateDealDraft { it.copy(note = v) } },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (hi) "अतिरिक्त जानकारी (जैसे दाखिल-खारिज अपडेट, बाउंड्री)" else "Extra Notes (Mutation updated, boundary, etc.)") },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text(
                        text = if (hi) {
                            "चयनित जिला: $districtName (लग्गी ${formatDecimal(uiState.laggiHaath)} हाथ)"
                        } else {
                            "District: $districtName (Laggi ${formatDecimal(uiState.laggiHaath)} Haath)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { shareDealCard() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("share_deal_card_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BiharEmerald)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.cd_share_card)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hi) "व्हाट्सएप / SMS पर डील कार्ड शेयर करें" else "Share Property Card on WhatsApp / SMS",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
