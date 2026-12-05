package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BuyerLead
import com.example.data.LeadStatus
import com.example.data.ListingStatus
import com.example.data.MarketplaceConstants
import com.example.data.PropertyListing
import com.example.data.UserProfile
import com.example.data.UserRoleType
import com.example.ui.theme.BiharEmerald
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.PropertyAmber
import com.example.ui.theme.RoyalNavy
import com.example.viewmodel.CloudUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    isHindi: Boolean,
    isBusy: Boolean,
    allPropertiesState: CloudUiState<List<PropertyListing>>,
    allUsersState: CloudUiState<List<UserProfile>>,
    allLeadsState: CloudUiState<List<BuyerLead>>,
    onNavigateBack: () -> Unit,
    onReviewProperty: (String, ListingStatus, String, Int, () -> Unit) -> Unit,
    onDeleteProperty: (String) -> Unit,
    onUpdateLeadStatus: (String, LeadStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var statusFilter by rememberSaveable { mutableStateOf("ALL") }
    var reviewingListing by remember { mutableStateOf<PropertyListing?>(null) }

    val allProperties = (allPropertiesState as? CloudUiState.Success)?.data.orEmpty()
    val allUsers = (allUsersState as? CloudUiState.Success)?.data.orEmpty()
    val allLeads = (allLeadsState as? CloudUiState.Success)?.data.orEmpty()

    val pendingCount = remember(allProperties) {
        allProperties.count { it.status == ListingStatus.PENDING.name }
    }
    val verifiedCount = remember(allProperties) {
        allProperties.count { it.status == ListingStatus.VERIFIED.name }
    }

    val filteredProperties = remember(allProperties, statusFilter) {
        if (statusFilter == "ALL") allProperties
        else allProperties.filter { it.status == statusFilter }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = MarigoldGold
                        )
                        Text(
                            text = if (isHindi) "एडमिन सत्यापन पैनल" else "Admin Verification Panel",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isHindi) "वापस" else "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepNavy,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter)
            ) {
                // Analytics Grid (2x2)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminMetricCard(
                            icon = Icons.Filled.PendingActions,
                            label = if (isHindi) "सत्यापन लंबित" else "Pending Review",
                            value = "$pendingCount",
                            tint = PropertyAmber,
                            modifier = Modifier.weight(1f)
                        )
                        AdminMetricCard(
                            icon = Icons.Filled.Verified,
                            label = if (isHindi) "सत्यापित लाइव" else "Verified Live",
                            value = "$verifiedCount",
                            tint = BiharEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminMetricCard(
                            icon = Icons.Filled.People,
                            label = if (isHindi) "पंजीकृत यूज़र" else "Total Users",
                            value = "${allUsers.size}",
                            tint = RoyalNavy,
                            modifier = Modifier.weight(1f)
                        )
                        AdminMetricCard(
                            icon = Icons.Filled.QuestionAnswer,
                            label = if (isHindi) "खरीदार पूछताछ" else "Buyer Leads",
                            value = "${allLeads.size}",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 3 Sub-Tabs
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.testTag("admin_tab_listings"),
                        text = {
                            Text(
                                text = if (isHindi) "लिस्टिंग (${allProperties.size})" else "Listings (${allProperties.size})",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.testTag("admin_tab_users"),
                        text = {
                            Text(
                                text = if (isHindi) "यूज़र (${allUsers.size})" else "Users (${allUsers.size})",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.testTag("admin_tab_leads"),
                        text = {
                            Text(
                                text = if (isHindi) "पूछताछ (${allLeads.size})" else "Leads (${allLeads.size})",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }

                when (selectedTab) {
                    0 -> {
                        // Status filter chips
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val chips = listOf(
                                "ALL" to (if (isHindi) "सभी" else "All"),
                                ListingStatus.PENDING.name to (if (isHindi) "जाँच जारी ($pendingCount)" else "Pending ($pendingCount)"),
                                ListingStatus.VERIFIED.name to (if (isHindi) "सत्यापित" else "Verified"),
                                ListingStatus.REJECTED.name to (if (isHindi) "अस्वीकृत" else "Rejected"),
                                ListingStatus.SOLD.name to (if (isHindi) "बिक चुकी" else "Sold")
                            )
                            items(chips) { (key, label) ->
                                FilterChip(
                                    selected = statusFilter == key,
                                    onClick = { statusFilter = key },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("admin_filter_$key")
                                )
                            }
                        }

                        when (allPropertiesState) {
                            is CloudUiState.Loading -> AdminLoadingBox()
                            is CloudUiState.Error -> AdminErrorBox(allPropertiesState.message)
                            is CloudUiState.Success -> {
                                if (filteredProperties.isEmpty()) {
                                    AdminEmptyBox(
                                        text = if (isHindi) "इस श्रेणी में कोई प्रॉपर्टी नहीं मिली।" else "No listings found in this category."
                                    )
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(filteredProperties, key = { it.id }) { listing ->
                                            AdminListingCard(
                                                listing = listing,
                                                isHindi = isHindi,
                                                onClick = { reviewingListing = listing }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        when (allUsersState) {
                            is CloudUiState.Loading -> AdminLoadingBox()
                            is CloudUiState.Error -> AdminErrorBox(allUsersState.message)
                            is CloudUiState.Success -> {
                                if (allUsers.isEmpty()) {
                                    AdminEmptyBox(
                                        text = if (isHindi) "अभी कोई प्रोफाइल पंजीकृत नहीं है।" else "No user profiles saved yet."
                                    )
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(allUsers, key = { it.userId }) { user ->
                                            AdminUserCard(user = user, isHindi = isHindi)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        when (allLeadsState) {
                            is CloudUiState.Loading -> AdminLoadingBox()
                            is CloudUiState.Error -> AdminErrorBox(allLeadsState.message)
                            is CloudUiState.Success -> {
                                if (allLeads.isEmpty()) {
                                    AdminEmptyBox(
                                        text = if (isHindi) "अभी कोई खरीदार पूछताछ नहीं आई है।" else "No buyer inquiries yet."
                                    )
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(allLeads, key = { it.id }) { lead ->
                                            AdminLeadCard(
                                                lead = lead,
                                                isHindi = isHindi,
                                                onCall = { phone ->
                                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                                    context.startActivity(intent)
                                                },
                                                onUpdateStatus = { newStatus ->
                                                    onUpdateLeadStatus(lead.id, newStatus)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    reviewingListing?.let { listing ->
        AdminReviewBottomSheet(
            listing = listing,
            isHindi = isHindi,
            isBusy = isBusy,
            onDismiss = { reviewingListing = null },
            onApprove = { checksCount ->
                onReviewProperty(listing.id, ListingStatus.VERIFIED, "", checksCount) {
                    reviewingListing = null
                }
            },
            onReject = { reason, checksCount ->
                onReviewProperty(listing.id, ListingStatus.REJECTED, reason, checksCount) {
                    reviewingListing = null
                }
            },
            onDelete = {
                onDeleteProperty(listing.id)
                reviewingListing = null
            },
            onOpenMap = { url ->
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }
        )
    }
}

@Composable
private fun AdminMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tint.copy(alpha = 0.14f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp)
                )
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AdminListingCard(
    listing: PropertyListing,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    val statusEnum = ListingStatus.fromRaw(listing.status)
    val badgeColor = when (statusEnum) {
        ListingStatus.VERIFIED -> BiharEmerald
        ListingStatus.PENDING -> PropertyAmber
        ListingStatus.REJECTED -> MaterialTheme.colorScheme.error
        ListingStatus.SOLD -> RoyalNavy
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_listing_card_${listing.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (isHindi) statusEnum.labelHi else statusEnum.labelEn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = listing.priceText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BiharEmerald
                )
            }

            Text(
                text = listing.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = RoyalNavy,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = listOf(listing.mauja, listing.block, listing.district)
                        .filter { it.isNotBlank() }
                        .joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${listing.areaText} • ${listing.propertyType}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${listing.sellerName} (${listing.sellerPhone})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (listing.verifiedChecksCount > 0L) {
                Text(
                    text = if (isHindi) {
                        "जाँच बिंदु पूर्ण: ${listing.verifiedChecksCount}/6"
                    } else {
                        "Verification checks passed: ${listing.verifiedChecksCount}/6"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = BiharEmerald
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminReviewBottomSheet(
    listing: PropertyListing,
    isHindi: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onApprove: (Int) -> Unit,
    onReject: (String, Int) -> Unit,
    onDelete: () -> Unit,
    onOpenMap: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val steps = if (isHindi) MarketplaceConstants.verificationStepsHi else MarketplaceConstants.verificationStepsEn
    val checkedStates = remember(listing.id) {
        mutableStateListOf<Boolean>().apply {
            val preChecked = listing.verifiedChecksCount.toInt().coerceIn(0, steps.size)
            repeat(steps.size) { idx -> add(idx < preChecked) }
        }
    }
    var rejectReason by remember(listing.id) { mutableStateOf(listing.rejectReason) }

    val checkedCount = checkedStates.count { it }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isHindi) "प्रॉपर्टी सत्यापन समीक्षा" else "Property Verification Review",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = RoyalNavy
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${listing.propertyType} • ${listing.areaText} • ${listing.priceText}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BiharEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = listOf(listing.mauja, listing.block, listing.subdivision, listing.district)
                            .filter { it.isNotBlank() }
                            .joinToString(", "),
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (listing.khata.isNotBlank() || listing.khesra.isNotBlank()) {
                        Text(
                            text = "${if (isHindi) "खाता" else "Khata"}: ${listing.khata.ifBlank { "-" }} | ${if (isHindi) "खेसरा" else "Khesra"}: ${listing.khesra.ifBlank { "-" }}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "${if (isHindi) "विक्रेता" else "Seller"}: ${listing.sellerName} (${listing.sellerPhone})",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (listing.notes.isNotBlank()) {
                        Text(
                            text = listing.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (listing.mapLink.isNotBlank()) {
                        TextButton(
                            onClick = { onOpenMap(listing.mapLink) },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "Google Maps लोकेशन खोलें" else "Open Google Maps Link")
                        }
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "6-चरण सत्यापन जांच सूची" else "6-Step Verification Checklist",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BiharEmerald.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "$checkedCount / ${steps.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = BiharEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            steps.forEachIndexed { index, stepText ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { checkedStates[index] = !checkedStates[index] }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checkedStates[index],
                        onCheckedChange = { checkedStates[index] = it },
                        modifier = Modifier.testTag("admin_check_step_$index")
                    )
                    Text(
                        text = stepText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = rejectReason,
                onValueChange = { if (it.length <= 250) rejectReason = it },
                label = { Text(if (isHindi) "अस्वीकृति का कारण (यदि अस्वीकार कर रहे हैं)" else "Rejection Reason (if rejecting)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_reject_reason_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onApprove(checkedCount) },
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_approve_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = BiharEmerald)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "सत्यापित करें" else "Approve Live")
                }

                OutlinedButton(
                    onClick = { onReject(rejectReason.ifBlank { if (isHindi) "कागजात अपूर्ण हैं" else "Incomplete details" }, checkedCount) },
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_reject_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "अस्वीकार" else "Reject")
                }
            }

            TextButton(
                onClick = onDelete,
                enabled = !isBusy,
                modifier = Modifier
                    .align(Alignment.End)
                    .testTag("admin_delete_listing_button"),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isHindi) "लिस्टिंग स्थायी रूप से हटाएं" else "Delete Listing Permanently")
            }
        }
    }
}

@Composable
private fun AdminUserCard(
    user: UserProfile,
    isHindi: Boolean
) {
    val role = UserRoleType.fromRaw(user.userRole)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = user.fullName.ifBlank { "Unnamed User" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RoyalNavy.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isHindi) role.labelHi else role.labelEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = listOf(user.district, user.phone, user.email).filter { it.isNotBlank() }.joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (user.address.isNotBlank()) {
                Text(
                    text = user.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AdminLeadCard(
    lead: BuyerLead,
    isHindi: Boolean,
    onCall: (String) -> Unit,
    onUpdateStatus: (LeadStatus) -> Unit
) {
    val status = LeadStatus.fromRaw(lead.status)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lead.propertyTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PropertyAmber.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (isHindi) status.labelHi else status.labelEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = PropertyAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = "${lead.buyerName} • ${lead.buyerPhone}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
            if (lead.message.isNotBlank()) {
                Text(
                    text = lead.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onCall(lead.buyerPhone) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isHindi) "कॉल करें" else "Call")
                }
                if (status != LeadStatus.CONTACTED) {
                    TextButton(onClick = { onUpdateStatus(LeadStatus.CONTACTED) }) {
                        Text(if (isHindi) "संपर्क किया" else "Mark Contacted")
                    }
                }
                if (status != LeadStatus.CLOSED) {
                    TextButton(onClick = { onUpdateStatus(LeadStatus.CLOSED) }) {
                        Text(if (isHindi) "पूर्ण करें" else "Close")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLoadingBox() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun AdminErrorBox(message: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun AdminEmptyBox(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
