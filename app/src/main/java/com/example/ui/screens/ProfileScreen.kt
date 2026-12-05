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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sell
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BiharDistrict
import com.example.data.BiharLandData
import com.example.data.BuyerLead
import com.example.data.LeadStatus
import com.example.data.ListingStatus
import com.example.data.PropertyListing
import com.example.data.SavedProperty
import com.example.data.UserProfile
import com.example.data.UserRoleType
import com.example.ui.components.DistrictPickerBottomSheet
import com.example.ui.theme.BiharEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.PropertyAmber
import com.example.ui.theme.RoyalNavy
import com.example.viewmodel.CloudUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    isHindi: Boolean,
    userId: String,
    userEmail: String,
    userDisplayName: String,
    isAdmin: Boolean,
    isBusy: Boolean,
    selectedDistrict: BiharDistrict,
    profileState: CloudUiState<UserProfile?>,
    myListingsState: CloudUiState<List<PropertyListing>>,
    savedPropertiesState: CloudUiState<List<SavedProperty>>,
    myBuyerLeadsState: CloudUiState<List<BuyerLead>>,
    sellerLeadsState: CloudUiState<List<BuyerLead>>,
    onSaveProfile: (UserProfile, Boolean) -> Unit,
    onMarkSold: (String) -> Unit,
    onDeleteListing: (String) -> Unit,
    onUpdateLeadStatus: (String, LeadStatus) -> Unit,
    onRemoveSaved: (SavedProperty) -> Unit,
    onOpenSellLand: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val loadedProfile = (profileState as? CloudUiState.Success)?.data

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Profile Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(DeepNavy, RoyalNavy, DeepEmerald)))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val displayName = loadedProfile?.fullName?.ifBlank { null }
                        ?: userDisplayName.ifBlank { if (isHindi) "नया सदस्य" else "New Member" }
                    val initial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "U"

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MarigoldGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val roleLabel = loadedProfile?.let {
                            val role = UserRoleType.fromRaw(it.userRole)
                            if (isHindi) role.labelHi else role.labelEn
                        } ?: if (isHindi) "प्रोफाइल सेटअप करें" else "Set up your profile"
                        Text(
                            text = "$roleLabel • ${loadedProfile?.district ?: selectedDistrict.nameHi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MarigoldGold
                        )
                        if (userEmail.isNotBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("profile_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = if (isHindi) "साइन आउट" else "Sign Out",
                            tint = Color.White
                        )
                    }
                }

                if (isAdmin) {
                    Button(
                        onClick = onOpenAdminPanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_admin_panel_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MarigoldGold,
                            contentColor = DeepNavy
                        )
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "एडमिन सत्यापन पैनल खोलें" else "Open Admin Verification Panel",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("profile_tab_info"),
                text = { Text(if (isHindi) "प्रोफाइल" else "Profile") },
                icon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("profile_tab_listings"),
                text = { Text(if (isHindi) "मेरी ज़मीनें" else "My Listings") },
                icon = { Icon(Icons.Filled.HomeWork, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                modifier = Modifier.testTag("profile_tab_saved"),
                text = { Text(if (isHindi) "सेव व पूछताछ" else "Saved") },
                icon = { Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> ProfileFormTab(
                    isHindi = isHindi,
                    userId = userId,
                    userEmail = userEmail,
                    userDisplayName = userDisplayName,
                    defaultDistrict = selectedDistrict,
                    profileState = profileState,
                    isBusy = isBusy,
                    onSaveProfile = onSaveProfile,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                )
                1 -> MyListingsAndSellerLeadsTab(
                    isHindi = isHindi,
                    myListingsState = myListingsState,
                    sellerLeadsState = sellerLeadsState,
                    onMarkSold = onMarkSold,
                    onDeleteListing = onDeleteListing,
                    onUpdateLeadStatus = onUpdateLeadStatus,
                    onOpenSellLand = onOpenSellLand,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                )
                else -> SavedAndMyInquiriesTab(
                    isHindi = isHindi,
                    savedPropertiesState = savedPropertiesState,
                    myBuyerLeadsState = myBuyerLeadsState,
                    onRemoveSaved = onRemoveSaved,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileFormTab(
    isHindi: Boolean,
    userId: String,
    userEmail: String,
    userDisplayName: String,
    defaultDistrict: BiharDistrict,
    profileState: CloudUiState<UserProfile?>,
    isBusy: Boolean,
    onSaveProfile: (UserProfile, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val existing = (profileState as? CloudUiState.Success)?.data
    var fullName by rememberSaveable { mutableStateOf(userDisplayName) }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf(userEmail) }
    var districtName by rememberSaveable { mutableStateOf(defaultDistrict.nameHi) }
    var selectedRole by rememberSaveable { mutableStateOf(UserRoleType.BOTH.name) }
    var address by rememberSaveable { mutableStateOf("") }
    var about by rememberSaveable { mutableStateOf("") }
    var hydrated by rememberSaveable { mutableStateOf(false) }
    var showDistrictSheet by remember { mutableStateOf(false) }

    LaunchedEffect(existing) {
        if (existing != null && !hydrated) {
            fullName = existing.fullName
            phone = existing.phone
            email = existing.email.ifBlank { userEmail }
            districtName = existing.district.ifBlank { defaultDistrict.nameHi }
            selectedRole = existing.userRole
            address = existing.address
            about = existing.about
            hydrated = true
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (profileState is CloudUiState.Loading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        if (profileState is CloudUiState.Error) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = profileState.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isHindi) "खरीदार / विक्रेता प्रोफाइल जानकारी" else "Buyer & Seller Profile Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = if (isHindi) "आप कौन हैं? (अपनी भूमिका चुनें)" else "Who are you? (Choose role)",
                        style = MaterialTheme.typography.labelLarge
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserRoleType.entries.forEach { role ->
                            FilterChip(
                                selected = selectedRole == role.name,
                                onClick = { selectedRole = role.name },
                                modifier = Modifier.testTag("profile_role_${role.name}"),
                                label = { Text(if (isHindi) role.labelHi else role.labelEn) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it.take(80) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                        label = { Text(if (isHindi) "पूरा नाम *" else "Full Name *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' }.take(15) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_phone_input"),
                        label = { Text(if (isHindi) "मोबाइल / WhatsApp नंबर *" else "Mobile / WhatsApp *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it.take(120) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (isHindi) "ईमेल" else "Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedButton(
                        onClick = { showDistrictSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_district_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "ज़िला: $districtName (बदलें)" else "District: $districtName (Change)"
                        )
                    }

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it.take(200) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (isHindi) "पता / गाँव / पोस्ट / थाना" else "Address / Village / Post") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = about,
                        onValueChange = { about = it.take(400) },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                if (isHindi) "अपने बारे में / ज़मीन की ज़रूरत (जैसे: पटना में 2 कट्ठा प्लॉट चाहिए)"
                                else "About / Land Requirement (e.g. Looking for 2 Kattha plot in Patna)"
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            onSaveProfile(
                                UserProfile(
                                    userId = userId,
                                    fullName = fullName.trim(),
                                    phone = phone.trim(),
                                    email = email.trim(),
                                    district = districtName,
                                    userRole = selectedRole,
                                    address = address.trim(),
                                    about = about.trim()
                                ),
                                existing != null
                            )
                        },
                        enabled = !isBusy && fullName.trim().isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_profile_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BiharEmerald)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (isHindi) "प्रोफाइल सेव करें" else "Save Profile",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showDistrictSheet) {
        val currentObj = BiharLandData.biharDistricts.firstOrNull { it.nameHi == districtName }
            ?: defaultDistrict
        DistrictPickerBottomSheet(
            isHindi = isHindi,
            selectedDistrict = currentObj,
            onSelect = { districtName = it.nameHi },
            onDismiss = { showDistrictSheet = false }
        )
    }
}

@Composable
private fun MyListingsAndSellerLeadsTab(
    isHindi: Boolean,
    myListingsState: CloudUiState<List<PropertyListing>>,
    sellerLeadsState: CloudUiState<List<BuyerLead>>,
    onMarkSold: (String) -> Unit,
    onDeleteListing: (String) -> Unit,
    onUpdateLeadStatus: (String, LeadStatus) -> Unit,
    onOpenSellLand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "मेरी लिस्टिंग व सत्यापन स्थिति" else "My Land Listings & Status",
                    style = MaterialTheme.typography.titleMedium
                )
                Button(
                    onClick = onOpenSellLand,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PropertyAmber),
                    modifier = Modifier.testTag("profile_add_listing_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isHindi) "नई ज़मीन" else "List Land", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        when (myListingsState) {
            is CloudUiState.Loading -> item {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is CloudUiState.Error -> item {
                Text(myListingsState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            is CloudUiState.Success -> {
                if (myListingsState.data.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Sell, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = if (isHindi) "अभी आपने कोई ज़मीन लिस्ट नहीं की है" else "You haven't listed any land yet",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (isHindi) "'नई ज़मीन' दबाकर अपनी प्रॉपर्टी बिल्कुल मुफ़्त डालें।" else "Tap 'List Land' to post your plot or house.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(myListingsState.data, key = { it.id }) { prop ->
                        val statusEnum = ListingStatus.fromRaw(prop.status)
                        val badgeColor = when (statusEnum) {
                            ListingStatus.VERIFIED -> BiharEmerald
                            ListingStatus.REJECTED -> MaterialTheme.colorScheme.error
                            ListingStatus.SOLD -> RoyalNavy
                            ListingStatus.PENDING -> PropertyAmber
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = prop.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = badgeColor.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = if (isHindi) statusEnum.labelHi else statusEnum.labelEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${prop.priceText} • ${prop.areaText} • ${prop.district}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (statusEnum == ListingStatus.REJECTED && prop.rejectReason.isNotBlank()) {
                                    Text(
                                        text = if (isHindi) "अस्वीकृति कारण: ${prop.rejectReason}" else "Reason: ${prop.rejectReason}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    if (statusEnum == ListingStatus.VERIFIED) {
                                        TextButton(onClick = { onMarkSold(prop.id) }) {
                                            Text(if (isHindi) "बिक चुकी चिह्नित करें" else "Mark Sold")
                                        }
                                    }
                                    TextButton(onClick = { onDeleteListing(prop.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isHindi) "हटाएं" else "Delete", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Received Buyer Leads Section
        item {
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isHindi) "खरीदारों की पूछताछ (आपकी ज़मीन पर)" else "Buyer Inquiries on Your Plots",
                style = MaterialTheme.typography.titleMedium
            )
        }

        when (sellerLeadsState) {
            is CloudUiState.Success -> {
                if (sellerLeadsState.data.isEmpty()) {
                    item {
                        Text(
                            text = if (isHindi) "अभी कोई खरीदार पूछताछ नहीं आई है।" else "No buyer inquiries received yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(sellerLeadsState.data, key = { it.id }) { lead ->
                        val statusEnum = LeadStatus.fromRaw(lead.status)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${lead.buyerName} (${lead.buyerPhone})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isHindi) statusEnum.labelHi else statusEnum.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = lead.propertyTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (lead.message.isNotBlank()) {
                                    Text(text = lead.message, style = MaterialTheme.typography.bodySmall)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${lead.buyerPhone}")))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isHindi) "कॉल करें" else "Call", style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (statusEnum == LeadStatus.NEW) {
                                        TextButton(onClick = { onUpdateLeadStatus(lead.id, LeadStatus.CONTACTED) }) {
                                            Text(if (isHindi) "संपर्क हुआ चिह्नित करें" else "Mark Contacted")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            is CloudUiState.Loading -> item { CircularProgressIndicator() }
            is CloudUiState.Error -> item { Text(sellerLeadsState.message, color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun SavedAndMyInquiriesTab(
    isHindi: Boolean,
    savedPropertiesState: CloudUiState<List<SavedProperty>>,
    myBuyerLeadsState: CloudUiState<List<BuyerLead>>,
    onRemoveSaved: (SavedProperty) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isHindi) "♥ मेरी सेव की हुई ज़मीनें" else "♥ Saved Land Listings",
                style = MaterialTheme.typography.titleMedium
            )
        }

        when (savedPropertiesState) {
            is CloudUiState.Loading -> item { CircularProgressIndicator() }
            is CloudUiState.Error -> item { Text(savedPropertiesState.message, color = MaterialTheme.colorScheme.error) }
            is CloudUiState.Success -> {
                if (savedPropertiesState.data.isEmpty()) {
                    item {
                        Text(
                            text = if (isHindi) "ज़मीन खरीदें सेक्शन में ♥ दबाकर पसंदीदा प्लॉट यहाँ सेव करें।" else "Tap ♥ on any plot in Buy Land to save it here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(savedPropertiesState.data, key = { it.propertyId }) { saved ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(saved.propertyTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${saved.priceText} • ${saved.areaText} • ${saved.district}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onRemoveSaved(saved) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = if (isHindi) "हटाएं" else "Remove",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isHindi) "मेरी भेजी गई पूछताछ (Buyer Inquiries)" else "My Sent Inquiries",
                style = MaterialTheme.typography.titleMedium
            )
        }

        when (myBuyerLeadsState) {
            is CloudUiState.Loading -> item { CircularProgressIndicator() }
            is CloudUiState.Error -> item { Text(myBuyerLeadsState.message, color = MaterialTheme.colorScheme.error) }
            is CloudUiState.Success -> {
                if (myBuyerLeadsState.data.isEmpty()) {
                    item {
                        Text(
                            text = if (isHindi) "आपने अभी किसी प्लॉट पर कॉल-बैक अनुरोध नहीं भेजा है।" else "You haven't sent any property inquiries yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(myBuyerLeadsState.data, key = { it.id }) { lead ->
                        val statusEnum = LeadStatus.fromRaw(lead.status)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(lead.propertyTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(
                                        text = if (isHindi) statusEnum.labelHi else statusEnum.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BiharEmerald
                                    )
                                }
                                if (lead.message.isNotBlank()) {
                                    Text(lead.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
