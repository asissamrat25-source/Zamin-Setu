package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BiharLandData
import com.example.ui.components.formatDecimal
import com.example.ui.components.formatInr
import com.example.ui.theme.BiharEmerald
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronOrange
import com.example.viewmodel.AreaZone
import com.example.viewmodel.BuyerGender
import com.example.viewmodel.LandUnit
import com.example.viewmodel.ZameenSetuUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorsScreen(
    uiState: ZameenSetuUiState,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onUpdateUnitInput: (String) -> Unit,
    onSelectSourceUnit: (LandUnit) -> Unit,
    onSelectLaggiHaath: (Double) -> Unit,
    onUpdatePropertyValue: (String) -> Unit,
    onSelectBuyerGender: (BuyerGender) -> Unit,
    onSelectAreaZone: (AreaZone) -> Unit,
    onUpdateEmiPrice: (String) -> Unit,
    onUpdateEmiDownPayment: (String) -> Unit,
    onUpdateEmiInterestRate: (Float) -> Unit,
    onUpdateEmiTenureYears: (Int) -> Unit,
    onOpenRegistryPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hi = uiState.isHindi

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = if (hi) "बिहार भूमि कैलकुलेटर" else "Bihar Land Calculators",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (hi) {
                            "${uiState.selectedDistrict.nameHi} • लग्गी ${formatDecimal(uiState.laggiHaath)} हाथ"
                        } else {
                            "${uiState.selectedDistrict.nameEn} • Laggi ${formatDecimal(uiState.laggiHaath)} Haath"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { onSelectTab(0) },
                        modifier = Modifier.testTag("calc_tab_area"),
                        text = { Text(if (hi) "भूमि माप" else "Land Unit") },
                        icon = { Icon(Icons.Filled.SquareFoot, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { onSelectTab(1) },
                        modifier = Modifier.testTag("calc_tab_stamp"),
                        text = { Text(if (hi) "स्टाम्प ड्यूटी" else "Stamp Duty") },
                        icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { onSelectTab(2) },
                        modifier = Modifier.testTag("calc_tab_emi"),
                        text = { Text(if (hi) "EMI बजट" else "Plot EMI") },
                        icon = { Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> LandUnitConverterTab(
                    uiState = uiState,
                    onUpdateUnitInput = onUpdateUnitInput,
                    onSelectSourceUnit = onSelectSourceUnit,
                    onSelectLaggiHaath = onSelectLaggiHaath,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                )
                1 -> StampDutyCalculatorTab(
                    uiState = uiState,
                    onUpdatePropertyValue = onUpdatePropertyValue,
                    onSelectBuyerGender = onSelectBuyerGender,
                    onSelectAreaZone = onSelectAreaZone,
                    onOpenRegistryPortal = onOpenRegistryPortal,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                )
                else -> EmiCalculatorTab(
                    uiState = uiState,
                    onUpdateEmiPrice = onUpdateEmiPrice,
                    onUpdateEmiDownPayment = onUpdateEmiDownPayment,
                    onUpdateEmiInterestRate = onUpdateEmiInterestRate,
                    onUpdateEmiTenureYears = onUpdateEmiTenureYears,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                )
            }
        }
    }
}

@Composable
private fun LandUnitConverterTab(
    uiState: ZameenSetuUiState,
    onUpdateUnitInput: (String) -> Unit,
    onSelectSourceUnit: (LandUnit) -> Unit,
    onSelectLaggiHaath: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val hi = uiState.isHindi
    val result = uiState.landConversion

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Laggi selector card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                        Text(
                            text = if (hi) "लग्गी का मान चुनें (हाथ में)" else "Select Bihar Laggi (in Haath)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "1 ${if (hi) "लग्गी" else "Laggi"} = ${formatDecimal(uiState.laggiHaath * 1.5)} ft",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BiharLandData.laggiOptionsHaath) { haath ->
                            val selected = haath == uiState.laggiHaath
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLaggiHaath(haath) },
                                modifier = Modifier.testTag("laggi_chip_$haath"),
                                label = {
                                    Text("${formatDecimal(haath)} ${if (hi) "हाथ" else "H"}")
                                }
                            )
                        }
                    }

                    Text(
                        text = if (hi) {
                            "मानक: पटना/गया/भागलपुर में 5.5 हाथ (1 कट्ठा = 1361.25 वर्ग फुट) तथा मुजफ्फरपुर/दरभंगा में 6.5 हाथ (1901.25 वर्ग फुट)।"
                        } else {
                            "Standard: 5.5 Haath in Patna/Gaya (1 Kattha = 1361.25 sq.ft) & 6.5 Haath in Muzaffarpur/Darbhanga (1901.25 sq.ft)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Value & Source Unit Input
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
                    OutlinedTextField(
                        value = uiState.unitInputText,
                        onValueChange = onUpdateUnitInput,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("land_unit_input"),
                        label = {
                            Text(
                                if (hi) "क्षेत्रफल दर्ज करें (${uiState.selectedSourceUnit.labelHi})"
                                else "Enter Area (${uiState.selectedSourceUnit.labelEn})"
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp)
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LandUnit.entries) { unit ->
                            FilterChip(
                                selected = unit == uiState.selectedSourceUnit,
                                onClick = { onSelectSourceUnit(unit) },
                                modifier = Modifier.testTag("source_unit_${unit.name}"),
                                label = { Text(if (hi) unit.labelHi else unit.labelEn) }
                            )
                        }
                    }
                }
            }
        }

        // Conversion Result Grid
        item {
            Text(
                text = if (hi) "रूपांतरण परिणाम (Conversion Results)" else "Converted Measurements",
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            val rows = listOf(
                Triple(if (hi) "कट्ठा (Kattha)" else "Kattha", formatDecimal(result.kattha, 4), BiharEmerald),
                Triple(if (hi) "डिसमिल (Dismil)" else "Dismil", formatDecimal(result.dismil, 4), RoyalNavy),
                Triple(if (hi) "धुर (Dhur)" else "Dhur", formatDecimal(result.dhur, 3), SaffronOrange),
                Triple(if (hi) "बीघा (Bigha)" else "Bigha", formatDecimal(result.bigha, 4), BiharEmerald),
                Triple(if (hi) "वर्ग फुट (Sq. Ft)" else "Sq. Feet", formatDecimal(result.sqFeet, 2), RoyalNavy),
                Triple(if (hi) "एकड़ (Acre)" else "Acre", formatDecimal(result.acre, 5), SaffronOrange),
                Triple(if (hi) "वर्ग मीटर (Sq. M)" else "Sq. Meter", formatDecimal(result.sqMeter, 2), RoyalNavy),
                Triple(if (hi) "वर्ग गज (Sq. Gaj)" else "Sq. Gaj", formatDecimal(result.sqGaj, 2), BiharEmerald),
                Triple(if (hi) "हेक्टेयर (Hectare)" else "Hectare", formatDecimal(result.hectare, 5), SaffronOrange)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (i in rows.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ConversionMetricCard(
                            label = rows[i].first,
                            value = rows[i].second,
                            accent = rows[i].third,
                            modifier = Modifier.weight(1f)
                        )
                        if (i + 1 < rows.size) {
                            ConversionMetricCard(
                                label = rows[i + 1].first,
                                value = rows[i + 1].second,
                                accent = rows[i + 1].third,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversionMetricCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StampDutyCalculatorTab(
    uiState: ZameenSetuUiState,
    onUpdatePropertyValue: (String) -> Unit,
    onSelectBuyerGender: (BuyerGender) -> Unit,
    onSelectAreaZone: (AreaZone) -> Unit,
    onOpenRegistryPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hi = uiState.isHindi
    val res = uiState.stampDutyResult

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Total Highlight Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(DeepNavy, RoyalNavy)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (hi) "अनुमानित कुल रजिस्ट्री खर्च (स्टाम्प + निबंधन)" else "Estimated Total Registry Cost",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = formatInr(res.totalRegistryCost),
                            style = MaterialTheme.typography.displayMedium,
                            color = MarigoldGold,
                            modifier = Modifier.testTag("stamp_duty_total_text")
                        )
                        Text(
                            text = if (hi) {
                                "जमीन मूल्य सहित कुल बजट: ${formatInr(res.grandTotalWithLand)}"
                            } else {
                                "Total Budget incl. Property Value: ${formatInr(res.grandTotalWithLand)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Inputs Card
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
                    OutlinedTextField(
                        value = uiState.propertyValueText,
                        onValueChange = onUpdatePropertyValue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stamp_property_value_input"),
                        label = {
                            Text(if (hi) "जमीन / प्रॉपर्टी का मूल्य (₹ में)" else "Property / MVR Value (in ₹)")
                        },
                        prefix = { Text("₹ ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Quick amount chips
                    val presets = listOf(
                        "500000" to (if (hi) "5 लाख" else "5L"),
                        "1000000" to (if (hi) "10 लाख" else "10L"),
                        "1500000" to (if (hi) "15 लाख" else "15L"),
                        "2500000" to (if (hi) "25 लाख" else "25L"),
                        "5000000" to (if (hi) "50 लाख" else "50L")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presets) { (raw, label) ->
                            FilterChip(
                                selected = uiState.propertyValueText == raw,
                                onClick = { onUpdatePropertyValue(raw) },
                                label = { Text("₹$label") }
                            )
                        }
                    }

                    Text(
                        text = if (hi) "क्रेता की श्रेणी (Buyer Category)" else "Buyer Category",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BuyerGender.entries.forEach { gender ->
                            FilterChip(
                                selected = uiState.buyerGender == gender,
                                onClick = { onSelectBuyerGender(gender) },
                                modifier = Modifier.testTag("buyer_gender_${gender.name}"),
                                label = { Text(if (hi) gender.labelHi else gender.labelEn) }
                            )
                        }
                    }

                    Text(
                        text = if (hi) "क्षेत्र का प्रकार (Area Zone)" else "Area Zone",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AreaZone.entries.forEach { zone ->
                            FilterChip(
                                selected = uiState.areaZone == zone,
                                onClick = { onSelectAreaZone(zone) },
                                modifier = Modifier.testTag("area_zone_${zone.name}"),
                                label = { Text(if (hi) zone.labelHi else zone.labelEn) }
                            )
                        }
                    }
                }
            }
        }

        // Breakdown Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (hi) "शुल्क विवरण (Bihar Fee Breakdown)" else "Bihar Fee Breakdown",
                        style = MaterialTheme.typography.titleMedium
                    )
                    BreakdownRow(
                        label = if (hi) "स्टाम्प ड्यूटी (${res.stampDutyRatePercent}%)" else "Base Stamp Duty (${res.stampDutyRatePercent}%)",
                        value = formatInr(res.stampDutyAmount)
                    )
                    BreakdownRow(
                        label = if (hi) "नगर निकाय अधिभार (${res.municipalSurchargePercent}%)" else "Municipal Surcharge (${res.municipalSurchargePercent}%)",
                        value = formatInr(res.municipalSurchargeAmount)
                    )
                    BreakdownRow(
                        label = if (hi) "निबंधन शुल्क (${res.registrationFeePercent}%)" else "Registration Fee (${res.registrationFeePercent}%)",
                        value = formatInr(res.registrationFeeAmount)
                    )
                    HorizontalDivider()
                    BreakdownRow(
                        label = if (hi) "कुल सरकारी शुल्क" else "Total Govt. Fees",
                        value = formatInr(res.totalRegistryCost),
                        bold = true
                    )

                    Text(
                        text = if (hi) {
                            "* नोट: यह अनुमानित गणना है। अंतिम देय राशि भूमि जानकारी (bhumijankari.bihar.gov.in) पर मौजा के MVR दर के अनुसार तय होती है।"
                        } else {
                            "* Note: Indicative estimate. Final payable duty is calculated on the official MVR rate at bhumijankari.bihar.gov.in."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = onOpenRegistryPortal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stamp_open_bhumijankari"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (hi) "भूमि जानकारी (MVR) पोर्टल खोलें" else "Check Official MVR on Bhumi Jankari")
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EmiCalculatorTab(
    uiState: ZameenSetuUiState,
    onUpdateEmiPrice: (String) -> Unit,
    onUpdateEmiDownPayment: (String) -> Unit,
    onUpdateEmiInterestRate: (Float) -> Unit,
    onUpdateEmiTenureYears: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hi = uiState.isHindi
    val emi = uiState.emiResult

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // EMI Hero + Custom Canvas Donut Chart
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    EmiDonutChart(
                        principal = emi.loanAmount,
                        interest = emi.totalInterest,
                        modifier = Modifier.size(116.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (hi) "मासिक किस्त (Monthly EMI)" else "Monthly EMI",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatInr(emi.monthlyEmi),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("emi_monthly_result")
                        )
                        LegendDotRow(
                            color = RoyalNavy,
                            label = if (hi) "ऋण राशि: ${formatInr(emi.loanAmount)}" else "Loan: ${formatInr(emi.loanAmount)}"
                        )
                        LegendDotRow(
                            color = SaffronOrange,
                            label = if (hi) "कुल ब्याज: ${formatInr(emi.totalInterest)}" else "Interest: ${formatInr(emi.totalInterest)}"
                        )
                    }
                }
            }
        }

        // EMI Sliders & Inputs
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.emiPropertyPriceText,
                        onValueChange = onUpdateEmiPrice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("emi_price_input"),
                        label = { Text(if (hi) "प्लॉट / घर की कीमत (₹)" else "Plot / Home Price (₹)") },
                        prefix = { Text("₹ ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = uiState.emiDownPaymentText,
                        onValueChange = onUpdateEmiDownPayment,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("emi_downpayment_input"),
                        label = { Text(if (hi) "डाउन पेमेंट (₹)" else "Down Payment (₹)") },
                        prefix = { Text("₹ ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (hi) "ब्याज दर (Interest Rate)" else "Interest Rate",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${formatDecimal(uiState.emiInterestRate.toDouble(), 2)}% p.a.",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = uiState.emiInterestRate,
                            onValueChange = onUpdateEmiInterestRate,
                            valueRange = 6.0f..15.0f,
                            modifier = Modifier.testTag("emi_rate_slider")
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (hi) "लोन अवधि (Tenure)" else "Loan Tenure",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${uiState.emiTenureYears} ${if (hi) "वर्ष" else "Years"}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = uiState.emiTenureYears.toFloat(),
                            onValueChange = { onUpdateEmiTenureYears(it.toInt()) },
                            valueRange = 1f..30f,
                            steps = 28,
                            modifier = Modifier.testTag("emi_tenure_slider")
                        )
                    }

                    HorizontalDivider()
                    BreakdownRow(
                        label = if (hi) "कुल देय राशि (मूलधन + ब्याज)" else "Total Payable Amount",
                        value = formatInr(emi.totalPayable),
                        bold = true
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDotRow(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmiDonutChart(
    principal: Double,
    interest: Double,
    modifier: Modifier = Modifier
) {
    val total = (principal + interest).coerceAtLeast(1.0)
    val principalSweep = ((principal / total) * 360.0).toFloat()
    val interestSweep = 360f - principalSweep

    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.18f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = RoyalNavy,
            startAngle = -90f,
            sweepAngle = principalSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = SaffronOrange,
            startAngle = -90f + principalSweep,
            sweepAngle = interestSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
    }
}
