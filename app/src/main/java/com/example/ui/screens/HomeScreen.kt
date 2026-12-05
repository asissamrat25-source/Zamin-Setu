package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BiharDistrict
import com.example.data.BiharLandData
import com.example.data.PortalService
import com.example.data.ServiceKind
import com.example.ui.components.DistrictPickerBottomSheet
import com.example.ui.components.formatDecimal
import com.example.ui.components.serviceIcon
import com.example.ui.theme.BiharEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.PropertyAmber
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronOrange
import com.example.viewmodel.ZameenSetuUiState

@Composable
fun HomeScreen(
    uiState: ZameenSetuUiState,
    onToggleLanguage: () -> Unit,
    onShowDisclaimer: () -> Unit,
    onSelectDistrict: (BiharDistrict) -> Unit,
    onOpenPortal: (String) -> Unit,
    onOpenBuyLand: () -> Unit,
    onOpenSellLand: () -> Unit,
    onOpenPropertyHub: () -> Unit,
    onOpenDirectory: () -> Unit,
    onOpenCalculatorTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hi = uiState.isHindi
    var showDistrictSheet by remember { mutableStateOf(false) }

    val coreFourGrid = remember {
        BiharLandData.primaryFiveServices.filter { it.kind != ServiceKind.PLOT_BUY_SELL }
    }
    val plotService = remember {
        BiharLandData.primaryFiveServices.first { it.kind == ServiceKind.PLOT_BUY_SELL }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Signature Brand Hero Banner featuring the user's Bihar Zameen Setu logo
            item {
                HeroBrandHeader(
                    isHindi = hi,
                    selectedDistrict = uiState.selectedDistrict,
                    laggiHaath = uiState.laggiHaath,
                    onToggleLanguage = onToggleLanguage,
                    onShowDisclaimer = onShowDisclaimer,
                    onDistrictClick = { showDistrictSheet = true }
                )
            }

            // 1b. Direct Marketplace Action Buttons: Buy Land & Sell Land
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onOpenBuyLand,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("home_cta_buy_land"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (hi) "ज़मीन खरीदें" else "Buy Land",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onOpenSellLand,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("home_cta_sell_land"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BiharEmerald)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddLocationAlt,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (hi) "+ ज़मीन बेचें" else "+ Sell Land",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 2. Primary 5 Services Section (exact match to the 5 services on the user's logo)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (hi) "प्रमुख भूमि सेवाएं" else "Core Land Services",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = if (hi) "5 मुख्य सेवाएं" else "5 Core Portals",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // 2x2 Grid for Panji-II, Apna Khata, Dakhil-Kharij, Registry Online
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (rowIndex in coreFourGrid.indices step 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PrimaryServiceCard(
                                    service = coreFourGrid[rowIndex],
                                    isHindi = hi,
                                    onClick = { onOpenPortal(coreFourGrid[rowIndex].id) },
                                    modifier = Modifier.weight(1f)
                                )
                                if (rowIndex + 1 < coreFourGrid.size) {
                                    PrimaryServiceCard(
                                        service = coreFourGrid[rowIndex + 1],
                                        isHindi = hi,
                                        onClick = { onOpenPortal(coreFourGrid[rowIndex + 1].id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // 5th Logo Service: Highlighted Buy & Sell Plot / Home Banner Card
                    PlotBuySellFeatureBanner(
                        service = plotService,
                        isHindi = hi,
                        onClick = onOpenBuyLand
                    )

                    // Quick Utilities Row: Safe-Buy Checklist/Deal Card & 38 Districts Glossary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickCalcTile(
                            icon = Icons.Filled.VerifiedUser,
                            title = if (hi) "खरीद जांच व डील कार्ड" else "Safe-Buy & Deal Card",
                            subtitle = if (hi) "RERA व दस्तावेज़ गाइड" else "Checklist & Share Card",
                            tint = PropertyAmber,
                            testTag = "home_open_property_hub",
                            onClick = onOpenPropertyHub,
                            modifier = Modifier.weight(1f)
                        )
                        QuickCalcTile(
                            icon = Icons.Filled.LocationCity,
                            title = if (hi) "38 जिले व शब्दावली" else "38 Districts & Guide",
                            subtitle = if (hi) "लग्गी व भूमि शब्दकोश" else "Laggi & Land Glossary",
                            tint = RoyalNavy,
                            testTag = "home_open_directory",
                            onClick = onOpenDirectory,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Smart Bihar Land Calculators Quick Strip
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (hi) "त्वरित भूमि कैलकुलेटर" else "Instant Land Calculators",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickCalcTile(
                            icon = Icons.Filled.SquareFoot,
                            title = if (hi) "कट्ठा-डिसमिल" else "Area & Laggi",
                            subtitle = "${formatDecimal(uiState.laggiHaath)} ${if (hi) "हाथ" else "Haath"}",
                            tint = BiharEmerald,
                            testTag = "quick_calc_area",
                            onClick = { onOpenCalculatorTab(0) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickCalcTile(
                            icon = Icons.Filled.ReceiptLong,
                            title = if (hi) "स्टाम्प ड्यूटी" else "Stamp Duty",
                            subtitle = if (hi) "बिहार निबंधन" else "Bihar Registry",
                            tint = SaffronOrange,
                            testTag = "quick_calc_stamp",
                            onClick = { onOpenCalculatorTab(1) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickCalcTile(
                            icon = Icons.Filled.Calculate,
                            title = if (hi) "EMI व बजट" else "Plot EMI",
                            subtitle = if (hi) "मासिक किस्त" else "Loan Planner",
                            tint = RoyalNavy,
                            testTag = "quick_calc_emi",
                            onClick = { onOpenCalculatorTab(2) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. Additional Official Bihar Bhumi Services
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (hi) "अन्य उपयोगी बिहार भूमि पोर्टल" else "More Bihar Land Utilities",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(BiharLandData.additionalServices, key = { it.id }) { service ->
                            SecondaryPortalChipCard(
                                service = service,
                                isHindi = hi,
                                onClick = { onOpenPortal(service.id) }
                            )
                        }
                    }
                }
            }

            // 5. Transparent Citizen Disclaimer Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = onShowDisclaimer)
                        .testTag("home_disclaimer_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = stringResource(R.string.cd_disclaimer_info),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hi) "नागरिक सूचना (अस्वीकरण)" else "Citizen Utility Disclaimer",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (hi) {
                                    "यह एक स्वतंत्र मार्गदर्शक ऐप है, बिहार सरकार का आधिकारिक ऐप नहीं। सभी लिंक आधिकारिक .bihar.gov.in पोर्टलों पर खुलते हैं।"
                                } else {
                                    "Independent citizen utility app — not affiliated with the Government of Bihar. Official portals open directly from .bihar.gov.in."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDistrictSheet) {
        DistrictPickerBottomSheet(
            isHindi = hi,
            selectedDistrict = uiState.selectedDistrict,
            onSelect = onSelectDistrict,
            onDismiss = { showDistrictSheet = false }
        )
    }
}

@Composable
private fun HeroBrandHeader(
    isHindi: Boolean,
    selectedDistrict: BiharDistrict,
    laggiHaath: Double,
    onToggleLanguage: () -> Unit,
    onShowDisclaimer: () -> Unit,
    onDistrictClick: () -> Unit
) {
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
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Top Action Row: Brand subtitle pill + Language toggle + Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MarigoldGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = stringResource(
                                if (isHindi) R.string.app_tagline_hi else R.string.app_tagline_en
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MarigoldGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = onToggleLanguage,
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("language_toggle_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Translate,
                                    contentDescription = stringResource(R.string.cd_language_toggle),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isHindi) "EN" else "हिंदी",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        IconButton(
                            onClick = onShowDisclaimer,
                            modifier = Modifier.testTag("header_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = stringResource(R.string.cd_disclaimer_info),
                                tint = Color.White
                            )
                        }
                    }
                }

                // Hero Logo + Title Lockup
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(2.5.dp, MarigoldGold, CircleShape)
                            .padding(2.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_bihar_zameen_setu),
                            contentDescription = stringResource(R.string.cd_brand_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isHindi) "बिहार जमीन सेतु" else "Bihar Zameen Setu",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MarigoldGold
                        )
                        Text(
                            text = if (isHindi) "BIHAR ZAMEEN SETU" else "बिहार जमीन सेतु",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            text = if (isHindi) {
                                "पंजी-II, खतियान, दाखिल-खारिज, रजिस्ट्री व प्लॉट टूल्स एक जगह"
                            } else {
                                "Panji-II, Apna Khata, Mutation, Registry & Plot Tools in one place"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Selected Bihar District & Laggi Interactive Pill
                Surface(
                    onClick = onDistrictClick,
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_district_selector")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MarigoldGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) {
                                    "जिला: ${selectedDistrict.nameHi} (${selectedDistrict.divisionHi})"
                                } else {
                                    "District: ${selectedDistrict.nameEn} (${selectedDistrict.divisionEn})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Text(
                                text = if (isHindi) {
                                    "स्थानीय लग्गी: ${formatDecimal(laggiHaath)} हाथ • बदलने के लिए टैप करें"
                                } else {
                                    "Local Laggi: ${formatDecimal(laggiHaath)} Haath • Tap to change"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Subtle tricolor civic accent strip mirroring the logo's outer ring
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        ) {
            Box(modifier = Modifier.weight(1f).height(4.dp).background(SaffronOrange))
            Box(modifier = Modifier.weight(1f).height(4.dp).background(MarigoldGold))
            Box(modifier = Modifier.weight(1f).height(4.dp).background(BiharEmerald))
        }
    }
}

@Composable
private fun PrimaryServiceCard(
    service: PortalService,
    isHindi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .height(146.dp)
            .testTag("service_card_${service.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(service.accentColor.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = serviceIcon(service.kind),
                        contentDescription = null,
                        tint = service.accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (isHindi) service.titleHi else service.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isHindi) service.subtitleHi else service.subtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PlotBuySellFeatureBanner(
    service: PortalService,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("service_card_${service.id}"),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(PropertyAmber, Color(0xFFB34700))
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.HomeWork,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) service.titleHi else service.titleEn,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isHindi) {
                            "सुरक्षित खरीद जांच सूची, RERA जांच व व्हाट्सएप डील कार्ड बनाएं"
                        } else {
                            "Safe buy checklist, RERA verify & shareable property deal card"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCalcTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SecondaryPortalChipCard(
    service: PortalService,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(168.dp)
            .testTag("secondary_portal_${service.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(service.accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = serviceIcon(service.kind),
                    contentDescription = null,
                    tint = service.accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isHindi) service.titleHi else service.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isHindi) service.subtitleHi else service.subtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
