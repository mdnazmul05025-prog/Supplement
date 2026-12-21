package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MedicineRepository
import com.example.localization.AppLanguage
import com.example.model.AddMedicineOutcome
import com.example.model.EditMedicineOutcome
import com.example.model.Medicine
import com.example.model.MedicineCategory
import com.example.model.MedicineEditHistory
import com.example.model.MedicineUpdateSuggestion
import com.example.model.UiState
import com.example.model.UserBookmark
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

enum class SearchSortOption {
    RECENTLY_UPDATED,
    POPULAR,
    PRICE_LOW_HIGH,
    PRICE_HIGH_LOW
}

@OptIn(ExperimentalCoroutinesApi::class)
class SupplementViewModel(
    private val repository: MedicineRepository,
    val currentUserId: String,
    currentUser: FirebaseUser
) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _isAdmin = MutableStateFlow(repository.isCurrentUserVerifiedAdmin())
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<MedicineCategory?>(null)
    val selectedCategory: StateFlow<MedicineCategory?> = _selectedCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(SearchSortOption.RECENTLY_UPDATED)
    val sortOption: StateFlow<SearchSortOption> = _sortOption.asStateFlow()

    private val _selectedMedicineId = MutableStateFlow<String?>(null)
    val selectedMedicineId: StateFlow<String?> = _selectedMedicineId.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _duplicateAlertMedicine = MutableStateFlow<Medicine?>(null)
    val duplicateAlertMedicine: StateFlow<Medicine?> = _duplicateAlertMedicine.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val medicinesState: StateFlow<UiState<List<Medicine>>> = repository.observeMedicines()
        .map<List<Medicine>, UiState<List<Medicine>>> { list -> UiState.Success(list) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing medicines", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to sync medicine database"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing user profile", firestoreError ?: error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val bookmarks: StateFlow<List<UserBookmark>> = repository.observeBookmarks(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing bookmarks", firestoreError ?: error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val selectedMedicine: StateFlow<Medicine?> = _selectedMedicineId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(null)
            else repository.observeMedicine(id)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing medicine detail", firestoreError ?: error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val selectedMedicineHistory: StateFlow<List<MedicineEditHistory>> = _selectedMedicineId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repository.observeMedicineHistory(id)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing medicine history", firestoreError ?: error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val selectedMedicineSuggestions: StateFlow<List<MedicineUpdateSuggestion>> = selectedMedicine
        .flatMapLatest { med ->
            if (med == null || med.id.isBlank()) flowOf(emptyList())
            else repository.observeMedicineSuggestions(med.id, med.addedByUid)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing medicine suggestions", firestoreError ?: error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUser)
            if (!_isAdmin.value) {
                _isAdmin.value = repository.checkIfAdminDocExists(currentUserId)
            }
        }
        viewModelScope.launch {
            userProfile.collect { profile ->
                if (profile != null) {
                    _language.value = if (profile.preferredLanguage == "bn") AppLanguage.BN else AppLanguage.EN
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: MedicineCategory?) {
        _selectedCategory.value = category
    }

    fun setSortOption(option: SearchSortOption) {
        _sortOption.value = option
    }

    fun openMedicineDetail(medicineId: String, incrementView: Boolean = true) {
        _selectedMedicineId.value = medicineId
        if (incrementView) {
            viewModelScope.launch {
                repository.incrementViewCount(medicineId)
            }
        }
    }

    fun dismissDuplicateAlert() {
        _duplicateAlertMedicine.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
        _language.value = next
        val profile = userProfile.value
        if (profile != null) {
            viewModelScope.launch {
                repository.updateUserProfile(
                    displayName = profile.displayName.ifBlank { "Contributor" },
                    roleTitle = profile.roleTitle,
                    preferredLanguage = next.code
                )
            }
        }
    }

    fun updateProfile(displayName: String, roleTitle: String, preferredLanguage: AppLanguage) {
        viewModelScope.launch {
            _isMutating.value = true
            _language.value = preferredLanguage
            val result = repository.updateUserProfile(displayName, roleTitle, preferredLanguage.code)
            _isMutating.value = false
            _statusMessage.value = if (result.isSuccess) {
                if (preferredLanguage == AppLanguage.BN) "প্রোফাইল আপডেট হয়েছে" else "Profile updated"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to update profile"
            }
        }
    }

    fun toggleBookmark(medicine: Medicine, isCurrentlyBookmarked: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleBookmark(medicine, isCurrentlyBookmarked)
            if (result.isFailure) {
                _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Bookmark failed"
            }
        }
    }

    fun addMedicine(
        medicineName: String,
        genericName: String,
        strength: String,
        companyName: String,
        category: MedicineCategory,
        piecesPerBox: Long,
        boxPrice: Double,
        description: String,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val contributorName = userProfile.value?.displayName?.takeIf { it.isNotBlank() } ?: "Contributor"
            val result = repository.addMedicine(
                medicineName = medicineName,
                genericName = genericName,
                strength = strength,
                companyName = companyName,
                category = category,
                piecesPerBox = piecesPerBox,
                boxPrice = boxPrice,
                description = description,
                contributorName = contributorName
            )
            _isMutating.value = false
            result.onSuccess { outcome ->
                when (outcome) {
                    is AddMedicineOutcome.Created -> {
                        _statusMessage.value = if (_language.value == AppLanguage.BN) {
                            "ওষুধ সফলভাবে সংরক্ষণ করা হয়েছে"
                        } else {
                            "Medicine saved to global database"
                        }
                        onCreated(outcome.medicineId)
                    }
                    is AddMedicineOutcome.DuplicateFound -> {
                        _duplicateAlertMedicine.value = outcome.existing
                    }
                }
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Failed to save medicine"
            }
        }
    }

    fun updateMedicine(
        existing: Medicine,
        medicineName: String,
        genericName: String,
        strength: String,
        companyName: String,
        category: MedicineCategory,
        piecesPerBox: Long,
        boxPrice: Double,
        description: String,
        onUpdated: () -> Unit
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val editorName = userProfile.value?.displayName?.takeIf { it.isNotBlank() } ?: "Contributor"
            val result = repository.updateMedicine(
                existing = existing,
                medicineName = medicineName,
                genericName = genericName,
                strength = strength,
                companyName = companyName,
                category = category,
                piecesPerBox = piecesPerBox,
                boxPrice = boxPrice,
                description = description,
                editorName = editorName
            )
            _isMutating.value = false
            result.onSuccess { outcome ->
                when (outcome) {
                    is EditMedicineOutcome.Updated -> {
                        _statusMessage.value = if (_language.value == AppLanguage.BN) {
                            "পরিবর্তন সংরক্ষিত হয়েছে"
                        } else {
                            "Medicine updated & synced"
                        }
                        onUpdated()
                    }
                    is EditMedicineOutcome.DuplicateFound -> {
                        _duplicateAlertMedicine.value = outcome.existing
                    }
                }
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Failed to update medicine"
            }
        }
    }

    fun deleteMedicine(medicine: Medicine, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.deleteMedicine(medicine)
            _isMutating.value = false
            if (result.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.BN) "ওষুধ মুছে ফেলা হয়েছে" else "Medicine removed"
                onDeleted()
            } else {
                _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to delete medicine"
            }
        }
    }

    fun submitSuggestion(
        medicine: Medicine,
        proposedBoxPrice: Double,
        proposedPiecesPerBox: Long,
        note: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val authorName = userProfile.value?.displayName?.takeIf { it.isNotBlank() } ?: "Contributor"
            val result = repository.submitSuggestion(
                medicine = medicine,
                proposedBoxPrice = proposedBoxPrice,
                proposedPiecesPerBox = proposedPiecesPerBox,
                note = note,
                authorName = authorName
            )
            _isMutating.value = false
            if (result.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.BN) {
                    "আপনার আপডেট প্রস্তাব পাঠানো হয়েছে"
                } else {
                    "Update suggestion submitted for review"
                }
                onSuccess()
            } else {
                _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to submit suggestion"
            }
        }
    }

    fun resolveSuggestion(
        medicine: Medicine,
        suggestion: MedicineUpdateSuggestion,
        applyChanges: Boolean
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val editorName = userProfile.value?.displayName?.takeIf { it.isNotBlank() } ?: "Contributor"
            val result = repository.resolveSuggestion(medicine, suggestion, applyChanges, editorName)
            _isMutating.value = false
            if (result.isSuccess) {
                _statusMessage.value = if (applyChanges) "Suggestion applied" else "Suggestion dismissed"
            } else {
                _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Action failed"
            }
        }
    }

    companion object {
        private const val TAG = "SupplementVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
