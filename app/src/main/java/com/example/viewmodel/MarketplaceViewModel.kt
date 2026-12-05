package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BuyerLead
import com.example.data.LeadStatus
import com.example.data.ListingStatus
import com.example.data.MarketplaceRepository
import com.example.data.PropertyListing
import com.example.data.SavedProperty
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

enum class MarketSortOption(val labelHi: String, val labelEn: String) {
    NEWEST("नई पहले", "Newest"),
    PRICE_LOW("कीमत: कम से ज़्यादा", "Price: Low-High"),
    PRICE_HIGH("कीमत: ज़्यादा से कम", "Price: High-Low")
}

class MarketplaceViewModel(
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String,
    private val repository: MarketplaceRepository
) : ViewModel() {

    val isAdmin: Boolean = repository.isCurrentUserAdmin()

    val profileState: StateFlow<CloudUiState<UserProfile?>> =
        repository.observeMyProfile(currentUserId).toCloudState("Failed to load profile")

    val savedPropertiesState: StateFlow<CloudUiState<List<SavedProperty>>> =
        repository.observeSavedProperties(currentUserId).toCloudState("Failed to load saved properties")

    val verifiedPropertiesState: StateFlow<CloudUiState<List<PropertyListing>>> =
        repository.observeVerifiedProperties(currentUserId).toCloudState("Failed to load properties")

    val myListingsState: StateFlow<CloudUiState<List<PropertyListing>>> =
        repository.observeMyListings(currentUserId).toCloudState("Failed to load your listings")

    val myBuyerLeadsState: StateFlow<CloudUiState<List<BuyerLead>>> =
        repository.observeMyBuyerLeads(currentUserId).toCloudState("Failed to load your inquiries")

    val sellerLeadsState: StateFlow<CloudUiState<List<BuyerLead>>> =
        repository.observeSellerLeads(currentUserId).toCloudState("Failed to load buyer leads")

    val adminAllPropertiesState: StateFlow<CloudUiState<List<PropertyListing>>> =
        if (isAdmin) {
            repository.observeAllPropertiesForAdmin(currentUserId).toCloudState("Failed to load all properties")
        } else {
            flowOf<CloudUiState<List<PropertyListing>>>(CloudUiState.Success(emptyList()))
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(emptyList()))
        }

    val adminAllLeadsState: StateFlow<CloudUiState<List<BuyerLead>>> =
        if (isAdmin) {
            repository.observeAllLeadsForAdmin(currentUserId).toCloudState("Failed to load leads")
        } else {
            flowOf<CloudUiState<List<BuyerLead>>>(CloudUiState.Success(emptyList()))
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(emptyList()))
        }

    val adminAllUsersState: StateFlow<CloudUiState<List<UserProfile>>> =
        if (isAdmin) {
            repository.observeAllUsersForAdmin(currentUserId).toCloudState("Failed to load users")
        } else {
            flowOf<CloudUiState<List<UserProfile>>>(CloudUiState.Success(emptyList()))
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(emptyList()))
        }

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun saveProfile(profile: UserProfile, isExisting: Boolean, isHindi: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveUserProfile(profile, isExisting)
            _isBusy.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = {
                    if (isHindi) "प्रोफाइल सफलतापूर्वक सेव हो गया!" else "Profile saved successfully!"
                },
                onFailure = { e ->
                    e.localizedMessage ?: if (isHindi) "प्रोफाइल सेव नहीं हो सका" else "Failed to save profile"
                }
            )
        }
    }

    fun toggleSaveProperty(property: PropertyListing, currentlySaved: Boolean, isHindi: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleSaveProperty(property, currentlySaved)
            _feedbackMessage.value = result.fold(
                onSuccess = {
                    if (currentlySaved) {
                        if (isHindi) "सेव लिस्ट से हटाया गया" else "Removed from saved plots"
                    } else {
                        if (isHindi) "प्रॉपर्टी सेव की गई ♥" else "Saved to your favorites ♥"
                    }
                },
                onFailure = { e ->
                    e.localizedMessage ?: if (isHindi) "अपडेट नहीं हो सका" else "Action failed"
                }
            )
        }
    }

    fun submitListing(
        draft: PropertyListing,
        publishVerifiedIfAdmin: Boolean,
        isHindi: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitPropertyListing(draft, publishVerifiedIfAdmin)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _feedbackMessage.value = if (publishVerifiedIfAdmin && isAdmin) {
                        if (isHindi) "ज़मीन सत्यापित होकर लाइव प्रकाशित हो गई!" else "Property published live!"
                    } else {
                        if (isHindi) "ज़मीन जमा हो गई! जाँच के बाद 'ज़मीन खरीदें' में लाइव दिखेगी।" else "Listing submitted! It will go live after review."
                    }
                    onSuccess()
                },
                onFailure = { e ->
                    _feedbackMessage.value = e.localizedMessage
                        ?: if (isHindi) "लिस्टिंग जमा नहीं हो सकी" else "Failed to submit listing"
                }
            )
        }
    }

    fun markSold(propertyId: String, isHindi: Boolean) {
        viewModelScope.launch {
            val res = repository.markPropertySold(propertyId)
            _feedbackMessage.value = res.fold(
                onSuccess = { if (isHindi) "ज़मीन 'बिक चुकी' चिह्नित हुई" else "Marked as Sold" },
                onFailure = { e -> e.localizedMessage ?: "Failed to update status" }
            )
        }
    }

    fun deleteProperty(propertyId: String, isHindi: Boolean) {
        viewModelScope.launch {
            val res = repository.deleteProperty(propertyId)
            _feedbackMessage.value = res.fold(
                onSuccess = { if (isHindi) "लिस्टिंग हटाई गई" else "Listing deleted" },
                onFailure = { e -> e.localizedMessage ?: "Failed to delete listing" }
            )
        }
    }

    fun adminReviewProperty(
        propertyId: String,
        newStatus: ListingStatus,
        rejectReason: String,
        verifiedChecksCount: Int,
        isHindi: Boolean,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminReviewProperty(propertyId, newStatus, rejectReason, verifiedChecksCount)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = when (newStatus) {
                        ListingStatus.VERIFIED -> if (isHindi) "प्रॉपर्टी सत्यापित होकर लाइव हो गई!" else "Property verified & published!"
                        ListingStatus.REJECTED -> if (isHindi) "प्रॉपर्टी अस्वीकार की गई" else "Property rejected"
                        else -> if (isHindi) "स्थिति अपडेट हुई" else "Status updated"
                    }
                    onDone()
                },
                onFailure = { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Review update failed"
                }
            )
        }
    }

    fun submitBuyerLead(
        property: PropertyListing,
        buyerName: String,
        buyerPhone: String,
        message: String,
        isHindi: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitBuyerLead(property, buyerName, buyerPhone, message)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = if (isHindi) {
                        "आपकी पूछताछ दर्ज हो गई! विक्रेता जल्द संपर्क करेंगे।"
                    } else {
                        "Inquiry sent! The seller will contact you shortly."
                    }
                    onSuccess()
                },
                onFailure = { e ->
                    _feedbackMessage.value = e.localizedMessage ?: "Could not submit inquiry"
                }
            )
        }
    }

    fun updateLeadStatus(leadId: String, status: LeadStatus, isHindi: Boolean) {
        viewModelScope.launch {
            val res = repository.updateLeadStatus(leadId, status)
            _feedbackMessage.value = res.fold(
                onSuccess = { if (isHindi) "पूछताछ स्थिति अपडेट हुई" else "Lead status updated" },
                onFailure = { e -> e.localizedMessage ?: "Failed to update lead" }
            )
        }
    }

    private fun <T> Flow<T>.toCloudState(fallbackError: String): StateFlow<CloudUiState<T>> {
        return this
            .map<T, CloudUiState<T>> { CloudUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(CloudUiState.Error(rootError.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = CloudUiState.Loading
            )
    }
}
