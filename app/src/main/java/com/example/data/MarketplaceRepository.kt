package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MarketplaceRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified &&
            user.email?.equals(MarketplaceConstants.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) == true
    }

    // --- PROFILE OBSERVATION & SAVE ---

    fun observeMyProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error -> handleFlowError(error, OperationType.GET, path, uid) }
        )
    }

    suspend fun saveUserProfile(profile: UserProfile, isExisting: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val currentUid = requireUserId()
            val cleanName = profile.fullName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Name is required" }
            val cleanPhone = profile.phone.trim().take(20)
            val cleanEmail = profile.email.trim().take(120)
            val cleanDistrict = profile.district.trim().ifEmpty { "पटना" }.take(80)
            val cleanRole = UserRoleType.fromRaw(profile.userRole).name
            val cleanAddress = profile.address.trim().take(200)
            val cleanAbout = profile.about.trim().take(400)

            val docRef = db.collection("users").document(currentUid)
            if (isExisting) {
                docRef.update(
                    mapOf(
                        "fullName" to cleanName,
                        "phone" to cleanPhone,
                        "email" to cleanEmail,
                        "district" to cleanDistrict,
                        "userRole" to cleanRole,
                        "address" to cleanAddress,
                        "about" to cleanAbout,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to currentUid,
                        "fullName" to cleanName,
                        "phone" to cleanPhone,
                        "email" to cleanEmail,
                        "district" to cleanDistrict,
                        "userRole" to cleanRole,
                        "address" to cleanAddress,
                        "about" to cleanAbout,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isExisting) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- SAVED / FAVORITE PROPERTIES ---

    fun observeSavedProperties(uid: String): Flow<List<SavedProperty>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "users/$uid/savedProperties"
        emitAll(
            db.collection("users").document(uid).collection("savedProperties")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedProperty::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.savedAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun toggleSaveProperty(property: PropertyListing, currentlySaved: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/savedProperties/${property.id}"
        return try {
            val currentUid = requireUserId()
            require(property.id.isNotBlank()) { "Property ID required" }
            val docRef = db.collection("users").document(currentUid)
                .collection("savedProperties").document(property.id)
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "propertyId" to property.id,
                        "propertyTitle" to property.title.take(160).ifEmpty { "Property" },
                        "district" to property.district.take(80).ifEmpty { "पटना" },
                        "priceText" to property.priceText.take(40).ifEmpty { "₹0" },
                        "areaText" to property.areaText.take(60).ifEmpty { "-" },
                        "savedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlySaved) OperationType.DELETE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- PROPERTY LISTINGS (MARKETPLACE + MY LISTINGS + ADMIN) ---

    fun observeVerifiedProperties(uid: String): Flow<List<PropertyListing>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "properties"
        emitAll(
            db.collection("properties")
                .whereEqualTo("status", ListingStatus.VERIFIED.name)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PropertyListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeMyListings(uid: String): Flow<List<PropertyListing>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "properties"
        emitAll(
            db.collection("properties")
                .whereEqualTo("sellerId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PropertyListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeAllPropertiesForAdmin(uid: String): Flow<List<PropertyListing>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "properties"
        emitAll(
            db.collection("properties")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PropertyListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun submitPropertyListing(draft: PropertyListing, publishVerifiedIfAdmin: Boolean): Result<String> {
        var path = "properties"
        return try {
            val currentUid = requireUserId()
            val cleanDistrict = draft.district.trim().ifEmpty { "पटना" }.take(80)
            val cleanArea = draft.areaText.trim().take(60)
            val cleanPriceText = draft.priceText.trim().take(40)
            val cleanSellerName = draft.sellerName.trim().take(80)
            val cleanSellerPhone = draft.sellerPhone.trim().take(20)
            val cleanType = draft.propertyType.trim().ifEmpty { "आवासीय प्लॉट" }.take(50)

            require(cleanArea.isNotEmpty()) { "Area is required" }
            require(cleanPriceText.isNotEmpty()) { "Price is required" }
            require(cleanSellerName.isNotEmpty()) { "Seller name is required" }
            require(cleanSellerPhone.length >= 7) { "Valid phone number is required" }

            val fallbackTitle = "$cleanType — ${draft.mauja.ifBlank { draft.block.ifBlank { cleanDistrict } }}, $cleanArea"
            val cleanTitle = draft.title.trim().ifEmpty { fallbackTitle }.take(160)
            val safeTitle = if (cleanTitle.length < 3) "$cleanTitle प्लॉट" else cleanTitle

            val numericPrice = cleanPriceText.filter { it.isDigit() }.toLongOrNull()
                ?.coerceIn(0L, 100_000_000_000L) ?: 0L

            val initialStatus = if (publishVerifiedIfAdmin && isCurrentUserAdmin()) {
                ListingStatus.VERIFIED.name
            } else {
                ListingStatus.PENDING.name
            }

            val docRef = db.collection("properties").document()
            path = docRef.path

            val payload = mapOf(
                "sellerId" to currentUid,
                "title" to safeTitle,
                "propertyType" to cleanType,
                "facing" to draft.facing.trim().take(40),
                "district" to cleanDistrict,
                "subdivision" to draft.subdivision.trim().take(80),
                "block" to draft.block.trim().take(80),
                "mauja" to draft.mauja.trim().take(80),
                "khata" to draft.khata.trim().take(40),
                "khesra" to draft.khesra.trim().take(40),
                "areaText" to cleanArea,
                "priceText" to cleanPriceText,
                "priceNumeric" to numericPrice,
                "negotiable" to draft.negotiable,
                "roadDistance" to draft.roadDistance.trim().take(80),
                "roadType" to draft.roadType.trim().take(60),
                "roadWidth" to draft.roadWidth.trim().take(40),
                "pathAccess" to draft.pathAccess.trim().take(80),
                "landmark" to draft.landmark.trim().take(160),
                "amenities" to draft.amenities.take(10),
                "boundaryNorth" to draft.boundaryNorth.trim().take(80),
                "boundarySouth" to draft.boundarySouth.trim().take(80),
                "boundaryEast" to draft.boundaryEast.trim().take(80),
                "boundaryWest" to draft.boundaryWest.trim().take(80),
                "notes" to draft.notes.trim().take(500),
                "mapLink" to draft.mapLink.trim().take(300),
                "sellerName" to cleanSellerName,
                "sellerPhone" to cleanSellerPhone,
                "status" to initialStatus,
                "rejectReason" to "",
                "verifiedChecksCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markPropertySold(propertyId: String): Result<Unit> {
        val path = "properties/$propertyId"
        return try {
            requireUserId()
            require(propertyId.isNotBlank())
            db.collection("properties").document(propertyId).update(
                mapOf(
                    "status" to ListingStatus.SOLD.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminReviewProperty(
        propertyId: String,
        newStatus: ListingStatus,
        rejectReason: String,
        verifiedChecksCount: Int
    ): Result<Unit> {
        val path = "properties/$propertyId"
        return try {
            requireUserId()
            require(propertyId.isNotBlank())
            db.collection("properties").document(propertyId).update(
                mapOf(
                    "status" to newStatus.name,
                    "rejectReason" to rejectReason.trim().take(250),
                    "verifiedChecksCount" to verifiedChecksCount.coerceIn(0, 6).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProperty(propertyId: String): Result<Unit> {
        val path = "properties/$propertyId"
        return try {
            requireUserId()
            require(propertyId.isNotBlank())
            db.collection("properties").document(propertyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- BUYER LEADS / INQUIRIES ---

    fun observeMyBuyerLeads(uid: String): Flow<List<BuyerLead>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "leads"
        emitAll(
            db.collection("leads")
                .whereEqualTo("buyerId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BuyerLead::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeSellerLeads(uid: String): Flow<List<BuyerLead>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "leads"
        emitAll(
            db.collection("leads")
                .whereEqualTo("sellerId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BuyerLead::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeAllLeadsForAdmin(uid: String): Flow<List<BuyerLead>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "leads"
        emitAll(
            db.collection("leads")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BuyerLead::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeAllUsersForAdmin(uid: String): Flow<List<UserProfile>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun submitBuyerLead(
        property: PropertyListing,
        buyerName: String,
        buyerPhone: String,
        message: String
    ): Result<Unit> {
        var path = "leads"
        return try {
            val currentUid = requireUserId()
            val cleanName = buyerName.trim().take(80)
            val cleanPhone = buyerPhone.trim().take(20)
            val cleanMsg = message.trim().take(300)
            require(cleanName.isNotEmpty()) { "Buyer name is required" }
            require(cleanPhone.length >= 7) { "Valid phone number is required" }
            require(property.id.isNotBlank() && property.sellerId.isNotBlank())

            val docRef = db.collection("leads").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "buyerId" to currentUid,
                    "sellerId" to property.sellerId,
                    "propertyId" to property.id,
                    "propertyTitle" to property.title.take(160).ifEmpty { "Property" },
                    "buyerName" to cleanName,
                    "buyerPhone" to cleanPhone,
                    "message" to cleanMsg,
                    "status" to LeadStatus.NEW.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLeadStatus(leadId: String, status: LeadStatus): Result<Unit> {
        val path = "leads/$leadId"
        return try {
            requireUserId()
            require(leadId.isNotBlank())
            db.collection("leads").document(leadId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun handleFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }
}
