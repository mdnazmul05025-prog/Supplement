package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.MedicineRepository
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalAppLanguage
import com.example.model.Medicine
import com.example.ui.components.DuplicateMedicineAlertDialog
import com.example.ui.screens.AddEditMedicineScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MedicineDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.MedicalGreen
import com.example.ui.theme.MedicalGreenContainer
import com.example.ui.theme.SupplementTheme
import com.example.viewmodel.SupplementViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", Icons.Rounded.Home, Icons.Outlined.Home),
    SEARCH("search", Icons.Rounded.Search, Icons.Outlined.Search),
    ADD("add_medicine", Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline),
    UPDATES("updates", Icons.Rounded.Update, Icons.Outlined.Update),
    PROFILE("profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data class Detail(val medicineId: String) : OverlayRoute
    data class Edit(val medicine: Medicine) : OverlayRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SupplementTheme {
                SupplementAppRoot()
            }
        }
    }
}

@Composable
private fun SupplementAppRoot() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var guestLanguage by remember { mutableStateOf(AppLanguage.EN) }

    val user = currentUser
    if (user == null) {
        CompositionLocalProvider(LocalAppLanguage provides guestLanguage) {
            AuthScreen(
                language = guestLanguage,
                onToggleLanguage = {
                    guestLanguage = if (guestLanguage == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
                },
                onAuthSuccess = { }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedSupplementApp(currentUser = user)
        }
    }
}

@Composable
private fun AuthenticatedSupplementApp(currentUser: FirebaseUser) {
    val uid = currentUser.uid
    val viewModel: SupplementViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SupplementViewModel(
                    repository = MedicineRepository(db),
                    currentUserId = uid,
                    currentUser = currentUser
                )
            }
        }
    )

    val language by viewModel.language.collectAsStateWithLifecycle()
    val medicinesState by viewModel.medicinesState.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val selectedMedicine by viewModel.selectedMedicine.collectAsStateWithLifecycle()
    val selectedHistory by viewModel.selectedMedicineHistory.collectAsStateWithLifecycle()
    val selectedSuggestions by viewModel.selectedMedicineSuggestions.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val duplicateAlertMedicine by viewModel.duplicateAlertMedicine.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.medicineId }.toSet() }
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var overlay by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    CompositionLocalProvider(LocalAppLanguage provides language) {
        val tabLabel: (MainTab) -> String = { tab ->
            when (tab) {
                MainTab.HOME -> AppStrings.navHome(language)
                MainTab.SEARCH -> AppStrings.navSearch(language)
                MainTab.ADD -> AppStrings.navAdd(language)
                MainTab.UPDATES -> AppStrings.navUpdates(language)
                MainTab.PROFILE -> AppStrings.navProfile(language)
            }
        }

        val openDetail: (String) -> Unit = { medId ->
            viewModel.openMedicineDetail(medId, incrementView = true)
            overlay = OverlayRoute.Detail(medId)
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && overlay == OverlayRoute.None) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel(tab)
                                        )
                                    },
                                    label = { Text(tabLabel(tab), maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MedicalGreen,
                                        selectedTextColor = MedicalGreen,
                                        indicatorColor = MedicalGreenContainer
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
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
                    if (useNavRail && overlay == OverlayRoute.None) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel(tab)
                                        )
                                    },
                                    label = { Text(tabLabel(tab)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MedicalGreen,
                                        selectedTextColor = MedicalGreen,
                                        indicatorColor = MedicalGreenContainer
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.route}")
                                )
                            }
                        }
                    }

                    when (val currentOverlay = overlay) {
                        is OverlayRoute.Detail -> {
                            MedicineDetailScreen(
                                medicine = selectedMedicine,
                                history = selectedHistory,
                                suggestions = selectedSuggestions,
                                currentUserId = uid,
                                isAdmin = isAdmin,
                                isBookmarked = currentOverlay.medicineId in bookmarkedIds,
                                isMutating = isMutating,
                                onBack = { overlay = OverlayRoute.None },
                                onToggleBookmark = { med, bookmarked ->
                                    viewModel.toggleBookmark(med, bookmarked)
                                },
                                onEditClick = { med ->
                                    overlay = OverlayRoute.Edit(med)
                                },
                                onDeleteConfirm = { med ->
                                    viewModel.deleteMedicine(med) {
                                        overlay = OverlayRoute.None
                                    }
                                },
                                onSubmitSuggestion = { med, price, pcs, note ->
                                    viewModel.submitSuggestion(med, price, pcs, note) { }
                                },
                                onResolveSuggestion = { med, sug, apply ->
                                    viewModel.resolveSuggestion(med, sug, apply)
                                }
                            )
                        }
                        is OverlayRoute.Edit -> {
                            AddEditMedicineScreen(
                                existingMedicine = currentOverlay.medicine,
                                isSaving = isMutating,
                                onNavigateBack = {
                                    overlay = OverlayRoute.Detail(currentOverlay.medicine.id)
                                },
                                onSubmit = { name, generic, strength, company, cat, pcs, price, desc ->
                                    viewModel.updateMedicine(
                                        existing = currentOverlay.medicine,
                                        medicineName = name,
                                        genericName = generic,
                                        strength = strength,
                                        companyName = company,
                                        category = cat,
                                        piecesPerBox = pcs,
                                        boxPrice = price,
                                        description = desc
                                    ) {
                                        overlay = OverlayRoute.Detail(currentOverlay.medicine.id)
                                    }
                                }
                            )
                        }
                        OverlayRoute.None -> {
                            when (activeTab) {
                                MainTab.HOME -> HomeScreen(
                                    medicinesState = medicinesState,
                                    userProfile = userProfile,
                                    bookmarkedIds = bookmarkedIds,
                                    language = language,
                                    onToggleLanguage = { viewModel.toggleLanguage() },
                                    onOpenSearch = { activeTab = MainTab.SEARCH },
                                    onOpenAddMedicine = { activeTab = MainTab.ADD },
                                    onSelectCategory = { cat ->
                                        viewModel.setCategoryFilter(cat)
                                        activeTab = MainTab.SEARCH
                                    },
                                    onOpenMedicineDetail = { med -> openDetail(med.id) },
                                    onToggleBookmark = { med, bookmarked ->
                                        viewModel.toggleBookmark(med, bookmarked)
                                    },
                                    onOpenUpdates = { activeTab = MainTab.UPDATES },
                                    onOpenProfile = { activeTab = MainTab.PROFILE }
                                )
                                MainTab.SEARCH -> SearchScreen(
                                    medicinesState = medicinesState,
                                    query = searchQuery,
                                    selectedCategory = selectedCategory,
                                    sortOption = sortOption,
                                    bookmarkedIds = bookmarkedIds,
                                    onQueryChange = viewModel::setSearchQuery,
                                    onSelectCategory = viewModel::setCategoryFilter,
                                    onSelectSortOption = viewModel::setSortOption,
                                    onOpenMedicineDetail = { med -> openDetail(med.id) },
                                    onToggleBookmark = { med, bookmarked ->
                                        viewModel.toggleBookmark(med, bookmarked)
                                    }
                                )
                                MainTab.ADD -> AddEditMedicineScreen(
                                    existingMedicine = null,
                                    isSaving = isMutating,
                                    onNavigateBack = null,
                                    onSubmit = { name, generic, strength, company, cat, pcs, price, desc ->
                                        viewModel.addMedicine(
                                            medicineName = name,
                                            genericName = generic,
                                            strength = strength,
                                            companyName = company,
                                            category = cat,
                                            piecesPerBox = pcs,
                                            boxPrice = price,
                                            description = desc
                                        ) { newId ->
                                            openDetail(newId)
                                        }
                                    }
                                )
                                MainTab.UPDATES -> UpdatesScreen(
                                    medicinesState = medicinesState,
                                    onOpenMedicineDetail = { med -> openDetail(med.id) }
                                )
                                MainTab.PROFILE -> ProfileScreen(
                                    currentUserId = uid,
                                    userEmail = currentUser.email,
                                    isAdmin = isAdmin,
                                    userProfile = userProfile,
                                    medicinesState = medicinesState,
                                    bookmarks = bookmarks,
                                    language = language,
                                    onUpdateProfile = viewModel::updateProfile,
                                    onOpenMedicineDetailById = openDetail,
                                    onToggleBookmark = { med, bookmarked ->
                                        viewModel.toggleBookmark(med, bookmarked)
                                    },
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        duplicateAlertMedicine?.let { existingMed ->
            DuplicateMedicineAlertDialog(
                existingMedicine = existingMed,
                onViewExisting = { med ->
                    viewModel.dismissDuplicateAlert()
                    openDetail(med.id)
                },
                onDismiss = { viewModel.dismissDuplicateAlert() }
            )
        }
    }
}
