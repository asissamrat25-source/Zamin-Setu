package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.signOutUser
import com.example.data.MarketplaceRepository
import com.example.data.PropertyListing
import com.example.ui.components.DisclaimerDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BuyLandScreen
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PortalDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PropertyHubScreen
import com.example.ui.screens.SellLandScreen
import com.example.viewmodel.CloudUiState
import com.example.viewmodel.MarketplaceViewModel
import com.example.viewmodel.ZameenSetuUiState
import com.example.viewmodel.ZameenSetuViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

const val ROUTE_HOME = "home"
const val ROUTE_BUY_LAND = "buy_land"
const val ROUTE_SELL_LAND = "sell_land"
const val ROUTE_CALCULATORS = "calculators"
const val ROUTE_PROFILE = "profile"
const val ROUTE_PROPERTY_HUB = "property_hub"
const val ROUTE_DIRECTORY = "directory"
const val ROUTE_ADMIN = "admin_panel"
const val ROUTE_PORTAL_DETAIL = "portal_detail/{portalId}"

private data class TopLevelDestination(
    val route: String,
    val labelHi: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = ROUTE_HOME,
        labelHi = "होम",
        labelEn = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = ROUTE_BUY_LAND,
        labelHi = "खरीदें",
        labelEn = "Buy",
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        testTag = "nav_buy_land"
    ),
    TopLevelDestination(
        route = ROUTE_SELL_LAND,
        labelHi = "बेचें",
        labelEn = "Sell",
        selectedIcon = Icons.Filled.AddLocationAlt,
        unselectedIcon = Icons.Outlined.AddLocationAlt,
        testTag = "nav_sell_land"
    ),
    TopLevelDestination(
        route = ROUTE_CALCULATORS,
        labelHi = "कैलकुलेटर",
        labelEn = "Calc",
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_calculators"
    ),
    TopLevelDestination(
        route = ROUTE_PROFILE,
        labelHi = "प्रोफाइल",
        labelEn = "Profile",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
)

@Composable
fun BiharZameenSetuApp(
    viewModel: ZameenSetuViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Reactive Firebase Auth gate — never query Firestore while unauthenticated
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val signedInUser = currentUser
    if (signedInUser == null) {
        AuthScreen(
            isHindi = uiState.isHindi,
            onToggleLanguage = viewModel::toggleLanguage,
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        key(signedInUser.uid) {
            AuthenticatedZameenSetuApp(
                signedInUser = signedInUser,
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }

    if (uiState.showDisclaimerDialog) {
        DisclaimerDialog(
            isHindi = uiState.isHindi,
            onDismiss = { viewModel.setShowDisclaimer(false) }
        )
    }
}

@Composable
private fun AuthenticatedZameenSetuApp(
    signedInUser: FirebaseUser,
    uiState: ZameenSetuUiState,
    viewModel: ZameenSetuViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val uid = signedInUser.uid
    val marketplaceViewModel: MarketplaceViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                MarketplaceViewModel(
                    currentUserId = uid,
                    currentUserEmail = signedInUser.email.orEmpty(),
                    currentUserDisplayName = signedInUser.displayName.orEmpty(),
                    repository = MarketplaceRepository(context.applicationContext)
                )
            }
        }
    )

    val profileState by marketplaceViewModel.profileState.collectAsStateWithLifecycle()
    val savedPropertiesState by marketplaceViewModel.savedPropertiesState.collectAsStateWithLifecycle()
    val verifiedPropertiesState by marketplaceViewModel.verifiedPropertiesState.collectAsStateWithLifecycle()
    val myListingsState by marketplaceViewModel.myListingsState.collectAsStateWithLifecycle()
    val myBuyerLeadsState by marketplaceViewModel.myBuyerLeadsState.collectAsStateWithLifecycle()
    val sellerLeadsState by marketplaceViewModel.sellerLeadsState.collectAsStateWithLifecycle()
    val adminAllPropertiesState by marketplaceViewModel.adminAllPropertiesState.collectAsStateWithLifecycle()
    val adminAllUsersState by marketplaceViewModel.adminAllUsersState.collectAsStateWithLifecycle()
    val adminAllLeadsState by marketplaceViewModel.adminAllLeadsState.collectAsStateWithLifecycle()
    val isBusy by marketplaceViewModel.isBusy.collectAsStateWithLifecycle()
    val feedbackMessage by marketplaceViewModel.feedbackMessage.collectAsStateWithLifecycle()

    val loadedProfile = (profileState as? CloudUiState.Success)?.data
    val loadedSaved = (savedPropertiesState as? CloudUiState.Success)?.data.orEmpty()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            marketplaceViewModel.clearFeedback()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    var calculatorTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var propertySubTabIndex by rememberSaveable { mutableIntStateOf(0) }

    val showChrome = currentRoute in topLevelDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openPortal(portalId: String) {
        navController.navigate("portal_detail/$portalId")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showChrome && !useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = if (uiState.isHindi) dest.labelHi else dest.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (uiState.isHindi) dest.labelHi else dest.labelEn,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = if (uiState.isHindi) dest.labelHi else dest.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (uiState.isHindi) dest.labelHi else dest.labelEn,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onShowDisclaimer = { viewModel.setShowDisclaimer(true) },
                                onSelectDistrict = viewModel::selectDistrict,
                                onOpenPortal = ::openPortal,
                                onOpenBuyLand = { navigateTopLevel(ROUTE_BUY_LAND) },
                                onOpenSellLand = { navigateTopLevel(ROUTE_SELL_LAND) },
                                onOpenPropertyHub = {
                                    propertySubTabIndex = 0
                                    navController.navigate(ROUTE_PROPERTY_HUB)
                                },
                                onOpenDirectory = {
                                    navController.navigate(ROUTE_DIRECTORY)
                                },
                                onOpenCalculatorTab = { tabIndex ->
                                    calculatorTabIndex = tabIndex
                                    navigateTopLevel(ROUTE_CALCULATORS)
                                }
                            )
                        }

                        composable(ROUTE_BUY_LAND) {
                            BuyLandScreen(
                                isHindi = uiState.isHindi,
                                propertiesState = verifiedPropertiesState,
                                savedProperties = loadedSaved,
                                userProfile = loadedProfile,
                                isBusy = isBusy,
                                onToggleSave = { property, currentlySaved ->
                                    marketplaceViewModel.toggleSaveProperty(
                                        property = property,
                                        currentlySaved = currentlySaved,
                                        isHindi = uiState.isHindi
                                    )
                                },
                                onSubmitLead = { property, name, phone, message, onSuccess ->
                                    marketplaceViewModel.submitBuyerLead(
                                        property = property,
                                        buyerName = name,
                                        buyerPhone = phone,
                                        message = message,
                                        isHindi = uiState.isHindi,
                                        onSuccess = onSuccess
                                    )
                                },
                                onOpenSellLand = { navigateTopLevel(ROUTE_SELL_LAND) }
                            )
                        }

                        composable(ROUTE_SELL_LAND) {
                            SellLandScreen(
                                isHindi = uiState.isHindi,
                                isAdmin = marketplaceViewModel.isAdmin,
                                isBusy = isBusy,
                                selectedDistrict = uiState.selectedDistrict,
                                userDisplayName = marketplaceViewModel.currentUserDisplayName,
                                userProfile = loadedProfile,
                                onOpenProfile = { navigateTopLevel(ROUTE_PROFILE) },
                                onSubmitListing = { draft, publishVerified, onReset ->
                                    marketplaceViewModel.submitListing(
                                        draft = draft,
                                        publishVerifiedIfAdmin = publishVerified,
                                        isHindi = uiState.isHindi,
                                        onSuccess = {
                                            onReset()
                                            navigateTopLevel(
                                                if (publishVerified && marketplaceViewModel.isAdmin) ROUTE_BUY_LAND
                                                else ROUTE_PROFILE
                                            )
                                        }
                                    )
                                }
                            )
                        }

                        composable(ROUTE_CALCULATORS) {
                            CalculatorsScreen(
                                uiState = uiState,
                                selectedTab = calculatorTabIndex,
                                onSelectTab = { calculatorTabIndex = it },
                                onUpdateUnitInput = viewModel::updateUnitInput,
                                onSelectSourceUnit = viewModel::selectSourceUnit,
                                onSelectLaggiHaath = viewModel::selectLaggiHaath,
                                onUpdatePropertyValue = viewModel::updatePropertyValue,
                                onSelectBuyerGender = viewModel::selectBuyerGender,
                                onSelectAreaZone = viewModel::selectAreaZone,
                                onUpdateEmiPrice = viewModel::updateEmiPrice,
                                onUpdateEmiDownPayment = viewModel::updateEmiDownPayment,
                                onUpdateEmiInterestRate = viewModel::updateEmiInterestRate,
                                onUpdateEmiTenureYears = viewModel::updateEmiTenureYears,
                                onOpenRegistryPortal = { openPortal("registry_online") }
                            )
                        }

                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                isHindi = uiState.isHindi,
                                userId = marketplaceViewModel.currentUserId,
                                userEmail = marketplaceViewModel.currentUserEmail,
                                userDisplayName = marketplaceViewModel.currentUserDisplayName,
                                isAdmin = marketplaceViewModel.isAdmin,
                                isBusy = isBusy,
                                selectedDistrict = uiState.selectedDistrict,
                                profileState = profileState,
                                myListingsState = myListingsState,
                                savedPropertiesState = savedPropertiesState,
                                myBuyerLeadsState = myBuyerLeadsState,
                                sellerLeadsState = sellerLeadsState,
                                onSaveProfile = { profile, isExisting ->
                                    marketplaceViewModel.saveProfile(profile, isExisting, uiState.isHindi)
                                },
                                onMarkSold = { propertyId ->
                                    marketplaceViewModel.markSold(propertyId, uiState.isHindi)
                                },
                                onDeleteListing = { propertyId ->
                                    marketplaceViewModel.deleteProperty(propertyId, uiState.isHindi)
                                },
                                onUpdateLeadStatus = { leadId, newStatus ->
                                    marketplaceViewModel.updateLeadStatus(leadId, newStatus, uiState.isHindi)
                                },
                                onRemoveSaved = { saved ->
                                    marketplaceViewModel.toggleSaveProperty(
                                        property = PropertyListing(
                                            id = saved.propertyId,
                                            title = saved.propertyTitle,
                                            district = saved.district,
                                            priceText = saved.priceText,
                                            areaText = saved.areaText
                                        ),
                                        currentlySaved = true,
                                        isHindi = uiState.isHindi
                                    )
                                },
                                onOpenSellLand = { navigateTopLevel(ROUTE_SELL_LAND) },
                                onOpenAdminPanel = {
                                    if (marketplaceViewModel.isAdmin) {
                                        navController.navigate(ROUTE_ADMIN)
                                    }
                                },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }

                        composable(ROUTE_PROPERTY_HUB) {
                            PropertyHubScreen(
                                uiState = uiState,
                                selectedSubTab = propertySubTabIndex,
                                onSelectSubTab = { propertySubTabIndex = it },
                                onToggleCheckItem = viewModel::toggleChecklistItem,
                                onUpdateDealDraft = viewModel::updateDealDraft,
                                onBuildShareText = viewModel::buildShareableDealText,
                                onOpenPortal = ::openPortal,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_DIRECTORY) {
                            DirectoryScreen(
                                uiState = uiState,
                                onSelectDistrict = viewModel::selectDistrict,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_ADMIN) {
                            AdminPanelScreen(
                                isHindi = uiState.isHindi,
                                isBusy = isBusy,
                                allPropertiesState = adminAllPropertiesState,
                                allUsersState = adminAllUsersState,
                                allLeadsState = adminAllLeadsState,
                                onNavigateBack = { navController.popBackStack() },
                                onReviewProperty = { propertyId, status, reason, checks, onDone ->
                                    marketplaceViewModel.adminReviewProperty(
                                        propertyId = propertyId,
                                        newStatus = status,
                                        rejectReason = reason,
                                        verifiedChecksCount = checks,
                                        isHindi = uiState.isHindi,
                                        onDone = onDone
                                    )
                                },
                                onDeleteProperty = { propertyId ->
                                    marketplaceViewModel.deleteProperty(propertyId, uiState.isHindi)
                                },
                                onUpdateLeadStatus = { leadId, status ->
                                    marketplaceViewModel.updateLeadStatus(leadId, status, uiState.isHindi)
                                }
                            )
                        }

                        composable(
                            route = ROUTE_PORTAL_DETAIL,
                            arguments = listOf(navArgument("portalId") { type = NavType.StringType })
                        ) { entry ->
                            val portalId = entry.arguments?.getString("portalId") ?: "panji_2"
                            PortalDetailScreen(
                                portalId = portalId,
                                isHindi = uiState.isHindi,
                                selectedDistrictName = if (uiState.isHindi) {
                                    uiState.selectedDistrict.nameHi
                                } else {
                                    uiState.selectedDistrict.nameEn
                                },
                                onNavigateBack = { navController.popBackStack() },
                                onOpenStampCalculator = {
                                    calculatorTabIndex = 1
                                    navController.popBackStack()
                                    navigateTopLevel(ROUTE_CALCULATORS)
                                },
                                onOpenMutationChecklist = {
                                    propertySubTabIndex = 2
                                    navController.popBackStack()
                                    navController.navigate(ROUTE_PROPERTY_HUB)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
