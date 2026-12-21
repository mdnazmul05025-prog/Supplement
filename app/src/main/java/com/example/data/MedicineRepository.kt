package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AddMedicineOutcome
import com.example.model.EditMedicineOutcome
import com.example.model.Medicine
import com.example.model.MedicineCategory
import com.example.model.MedicineEditHistory
import com.example.model.MedicineUpdateSuggestion
import com.example.model.UserBookmark
import com.example.model.UserProfile
import com.example.model.buildNormalizedMedicineKey
import com.example.model.calculatePricePerPiece
import com.example.model.formatBdt
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

private class DuplicateFoundSignal(val existing: Medicine) : Exception()

class MedicineRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUser(): FirebaseUser {
        return auth.currentUser
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun requireUserId(): String = requireUser().uid

    fun observeMedicines(): Flow<List<Medicine>> = flow {
        val uid = requireUserId()
        val path = "medicines"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "community")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Medicine::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMedicine(medicineId: String): Flow<Medicine?> = flow {
        val uid = requireUserId()
        val path = "medicines/$medicineId"
        emitAll(
            db.collection("medicines")
                .document(medicineId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            Medicine::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeMedicineHistory(medicineId: String): Flow<List<MedicineEditHistory>> = flow {
        val uid = requireUserId()
        val path = "medicines/$medicineId/history"
        emitAll(
            db.collection("medicines")
                .document(medicineId)
                .collection("history")
                .whereEqualTo("visibility", "community")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MedicineEditHistory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.editedAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMedicineSuggestions(medicineId: String, medicineOwnerUid: String): Flow<List<MedicineUpdateSuggestion>> = flow {
        val uid = requireUserId()
        val path = "medicines/$medicineId/suggestions"
        val query = if (uid == medicineOwnerUid || isCurrentUserVerifiedAdmin()) {
            db.collection("medicines").document(medicineId).collection("suggestions")
                .whereEqualTo("medicineOwnerUid", medicineOwnerUid)
        } else {
            db.collection("medicines").document(medicineId).collection("suggestions")
                .whereEqualTo("authorUid", uid)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MedicineUpdateSuggestion::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$userId"
        emitAll(
            db.collection("users")
                .document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeBookmarks(userId: String): Flow<List<UserBookmark>> = flow {
        val uid = requireUserId()
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserBookmark::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun isCurrentUserVerifiedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email == "mdnazmul05025@gmail.com" && user.isEmailVerified
    }

    suspend fun checkIfAdminDocExists(uid: String): Boolean {
        return try {
            db.collection("admins").document(uid).get().await().exists()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")
                    ?: "Contributor").take(80)
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "roleTitle" to "Community Contributor",
                    "preferredLanguage" to "en",
                    "contributionsCount" to 0L,
                    "editsCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        roleTitle: String,
        preferredLanguage: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val trimmedName = displayName.trim().take(80)
            require(trimmedName.isNotEmpty()) { "Display name cannot be empty" }
            val trimmedRole = roleTitle.trim().take(60)
            val updates = mutableMapOf<String, Any>(
                "displayName" to trimmedName,
                "preferredLanguage" to if (preferredLanguage == "bn") "bn" else "en",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (trimmedRole.isNotEmpty()) {
                updates["roleTitle"] = trimmedRole
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(medicine: Medicine, isCurrentlyBookmarked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/bookmarks/${medicine.id}"
        return try {
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(medicine.id)
            if (isCurrentlyBookmarked) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "medicineId" to medicine.id,
                    "medicineName" to medicine.medicineName.take(120),
                    "genericName" to medicine.genericName.take(120),
                    "strength" to medicine.strength.take(60),
                    "category" to MedicineCategory.fromKey(medicine.category).key,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun checkDuplicateMedicine(
        medicineName: String,
        genericName: String,
        strength: String,
        companyName: String,
        category: MedicineCategory,
        excludeMedicineId: String? = null
    ): Result<Medicine?> {
        val normalizedKey = buildNormalizedMedicineKey(
            medicineName, genericName, strength, companyName, category
        )
        val keyPath = "medicine_keys/$normalizedKey"
        return try {
            requireUserId()
            val keySnap = db.collection("medicine_keys").document(normalizedKey).get().await()
            if (!keySnap.exists()) return Result.success(null)
            val existingId = keySnap.getString("medicineId") ?: return Result.success(null)
            if (excludeMedicineId != null && existingId == excludeMedicineId) return Result.success(null)
            val medSnap = db.collection("medicines").document(existingId).get().await()
            val existingMed = medSnap.toObject(
                Medicine::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(existingMed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, keyPath)
            Result.failure(e)
        }
    }

    suspend fun addMedicine(
        medicineName: String,
        genericName: String,
        strength: String,
        companyName: String,
        category: MedicineCategory,
        piecesPerBox: Long,
        boxPrice: Double,
        description: String,
        contributorName: String
    ): Result<AddMedicineOutcome> {
        val path = "medicines"
        return try {
            val user = requireUser()
            val nameTrimmed = medicineName.trim().take(120)
            val genericTrimmed = genericName.trim().take(120)
            val strengthTrimmed = strength.trim().take(60)
            val companyTrimmed = companyName.trim().take(120)
            val descTrimmed = description.trim().take(1000)
            val safeContributor = contributorName.trim().ifEmpty {
                user.displayName?.takeIf { it.isNotBlank() } ?: "Contributor"
            }.take(80)

            require(nameTrimmed.isNotEmpty() && genericTrimmed.isNotEmpty() && strengthTrimmed.isNotEmpty() && companyTrimmed.isNotEmpty()) {
                "Required medicine fields cannot be blank."
            }
            require(piecesPerBox in 1L..100000L) { "Pieces per box must be between 1 and 100,000." }
            require(boxPrice > 0.0 && boxPrice <= 10000000.0) { "Box price must be positive." }

            val pricePerPiece = calculatePricePerPiece(boxPrice, piecesPerBox)
            require(pricePerPiece > 0.0) { "Price per piece must be greater than zero." }

            val normalizedKey = buildNormalizedMedicineKey(
                nameTrimmed, genericTrimmed, strengthTrimmed, companyTrimmed, category
            )

            val newMedRef = db.collection("medicines").document()
            val keyRef = db.collection("medicine_keys").document(normalizedKey)
            val histRef = newMedRef.collection("history").document()

            val outcome = try {
                db.runTransaction { transaction ->
                    val existingKeySnap = transaction.get(keyRef)
                    if (existingKeySnap.exists()) {
                        val existingId = existingKeySnap.getString("medicineId")
                        val existingMed = if (!existingId.isNullOrBlank()) {
                            transaction.get(db.collection("medicines").document(existingId))
                                .toObject(Medicine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        } else null
                        if (existingMed != null) {
                            throw DuplicateFoundSignal(existingMed)
                        } else {
                            throw IllegalStateException("A matching medicine already exists in the database.")
                        }
                    }

                    val medPayload = buildMap<String, Any> {
                        put("medicineName", nameTrimmed)
                        put("genericName", genericTrimmed)
                        put("strength", strengthTrimmed)
                        put("companyName", companyTrimmed)
                        put("category", category.key)
                        put("piecesPerBox", piecesPerBox)
                        put("boxPrice", boxPrice)
                        put("pricePerPiece", pricePerPiece)
                        if (descTrimmed.isNotEmpty()) put("description", descTrimmed)
                        put("normalizedKey", normalizedKey)
                        put("visibility", "community")
                        put("addedByUid", user.uid)
                        put("addedByName", safeContributor)
                        put("updatedByUid", user.uid)
                        put("updatedByName", safeContributor)
                        put("editCount", 0L)
                        put("viewCount", 0L)
                        put("createdAt", FieldValue.serverTimestamp())
                        put("updatedAt", FieldValue.serverTimestamp())
                    }

                    val keyPayload = mapOf(
                        "medicineId" to newMedRef.id,
                        "createdByUid" to user.uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )

                    val histPayload = mapOf(
                        "medicineId" to newMedRef.id,
                        "action" to "CREATED",
                        "editorUid" to user.uid,
                        "editorName" to safeContributor,
                        "changeSummary" to "Added $nameTrimmed ($strengthTrimmed) — ${formatBdt(boxPrice)}/box (${formatBdt(pricePerPiece)}/pc)",
                        "newBoxPrice" to boxPrice,
                        "newPiecesPerBox" to piecesPerBox,
                        "newPricePerPiece" to pricePerPiece,
                        "visibility" to "community",
                        "editedAt" to FieldValue.serverTimestamp()
                    )

                    transaction.set(newMedRef, medPayload)
                    transaction.set(keyRef, keyPayload)
                    transaction.set(histRef, histPayload)
                    AddMedicineOutcome.Created(newMedRef.id)
                }.await()
            } catch (dup: DuplicateFoundSignal) {
                AddMedicineOutcome.DuplicateFound(dup.existing)
            }

            if (outcome is AddMedicineOutcome.Created) {
                try {
                    db.collection("users").document(user.uid).update(
                        mapOf(
                            "contributionsCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } catch (_: Exception) {
                    // Non-fatal counter update
                }
            }

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMedicine(
        existing: Medicine,
        medicineName: String,
        genericName: String,
        strength: String,
        companyName: String,
        category: MedicineCategory,
        piecesPerBox: Long,
        boxPrice: Double,
        description: String,
        editorName: String
    ): Result<EditMedicineOutcome> {
        val path = "medicines/${existing.id}"
        return try {
            val user = requireUser()
            require(existing.id.isNotBlank()) { "Medicine ID is missing." }

            val nameTrimmed = medicineName.trim().take(120)
            val genericTrimmed = genericName.trim().take(120)
            val strengthTrimmed = strength.trim().take(60)
            val companyTrimmed = companyName.trim().take(120)
            val descTrimmed = description.trim().take(1000)
            val safeEditor = editorName.trim().ifEmpty {
                user.displayName?.takeIf { it.isNotBlank() } ?: "Contributor"
            }.take(80)

            require(nameTrimmed.isNotEmpty() && genericTrimmed.isNotEmpty() && strengthTrimmed.isNotEmpty() && companyTrimmed.isNotEmpty()) {
                "Required medicine fields cannot be blank."
            }
            require(piecesPerBox in 1L..100000L) { "Pieces per box must be between 1 and 100,000." }
            require(boxPrice > 0.0 && boxPrice <= 10000000.0) { "Box price must be positive." }

            val pricePerPiece = calculatePricePerPiece(boxPrice, piecesPerBox)
            require(pricePerPiece > 0.0) { "Price per piece must be greater than zero." }

            val newKey = buildNormalizedMedicineKey(
                nameTrimmed, genericTrimmed, strengthTrimmed, companyTrimmed, category
            )
            val keyChanged = newKey != existing.normalizedKey

            val medRef = db.collection("medicines").document(existing.id)
            val oldKeyRef = db.collection("medicine_keys").document(existing.normalizedKey)
            val newKeyRef = db.collection("medicine_keys").document(newKey)
            val histRef = medRef.collection("history").document()

            val changes = mutableListOf<String>()
            if (existing.medicineName != nameTrimmed) changes += "Name: ${existing.medicineName} → $nameTrimmed"
            if (existing.genericName != genericTrimmed) changes += "Generic updated"
            if (existing.strength != strengthTrimmed) changes += "Strength: ${existing.strength} → $strengthTrimmed"
            if (existing.companyName != companyTrimmed) changes += "Company updated"
            if (existing.category != category.key) changes += "Category: ${existing.category} → ${category.key}"
            if (existing.boxPrice != boxPrice || existing.piecesPerBox != piecesPerBox) {
                changes += "Price: ${formatBdt(existing.boxPrice)}/${existing.piecesPerBox}pcs → ${formatBdt(boxPrice)}/${piecesPerBox}pcs (${formatBdt(pricePerPiece)}/pc)"
            }
            if (existing.description != descTrimmed) changes += "Description updated"
            val changeSummary = (if (changes.isEmpty()) "Updated medicine record" else changes.joinToString(" • ")).take(500)

            val outcome = try {
                db.runTransaction { transaction ->
                    val currentMedSnap = transaction.get(medRef)
                    val currentMed = currentMedSnap.toObject(
                        Medicine::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: throw IllegalStateException("Medicine record no longer exists.")

                    if (keyChanged) {
                        val collisionSnap = transaction.get(newKeyRef)
                        if (collisionSnap.exists()) {
                            val collisionMedId = collisionSnap.getString("medicineId")
                            if (collisionMedId != null && collisionMedId != existing.id) {
                                val collisionMed = transaction.get(db.collection("medicines").document(collisionMedId))
                                    .toObject(Medicine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                if (collisionMed != null) {
                                    throw DuplicateFoundSignal(collisionMed)
                                } else {
                                    throw IllegalStateException("Another medicine with these details already exists.")
                                }
                            }
                        }
                    }

                    val updates = mutableMapOf<String, Any>(
                        "medicineName" to nameTrimmed,
                        "genericName" to genericTrimmed,
                        "strength" to strengthTrimmed,
                        "companyName" to companyTrimmed,
                        "category" to category.key,
                        "piecesPerBox" to piecesPerBox,
                        "boxPrice" to boxPrice,
                        "pricePerPiece" to pricePerPiece,
                        "normalizedKey" to newKey,
                        "updatedByUid" to user.uid,
                        "updatedByName" to safeEditor,
                        "editCount" to (currentMed.editCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (descTrimmed.isNotEmpty()) {
                        updates["description"] = descTrimmed
                    } else if (currentMed.description.isNotEmpty()) {
                        updates["description"] = ""
                    }

                    val histPayload = mapOf(
                        "medicineId" to existing.id,
                        "action" to "UPDATED",
                        "editorUid" to user.uid,
                        "editorName" to safeEditor,
                        "changeSummary" to changeSummary,
                        "previousBoxPrice" to currentMed.boxPrice,
                        "newBoxPrice" to boxPrice,
                        "previousPiecesPerBox" to currentMed.piecesPerBox,
                        "newPiecesPerBox" to piecesPerBox,
                        "previousPricePerPiece" to currentMed.pricePerPiece,
                        "newPricePerPiece" to pricePerPiece,
                        "visibility" to "community",
                        "editedAt" to FieldValue.serverTimestamp()
                    )

                    if (keyChanged) {
                        transaction.delete(oldKeyRef)
                        transaction.set(
                            newKeyRef,
                            mapOf(
                                "medicineId" to existing.id,
                                "createdByUid" to user.uid,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    transaction.update(medRef, updates)
                    transaction.set(histRef, histPayload)
                    EditMedicineOutcome.Updated
                }.await()
            } catch (dup: DuplicateFoundSignal) {
                EditMedicineOutcome.DuplicateFound(dup.existing)
            }

            if (outcome is EditMedicineOutcome.Updated) {
                try {
                    db.collection("users").document(user.uid).update(
                        mapOf(
                            "editsCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } catch (_: Exception) {
                    // Non-fatal counter update
                }
            }

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMedicine(medicine: Medicine): Result<Unit> {
        val path = "medicines/${medicine.id}"
        return try {
            requireUserId()
            require(medicine.id.isNotBlank()) { "Medicine ID cannot be blank" }
            val batch = db.batch()
            batch.delete(db.collection("medicines").document(medicine.id))
            if (medicine.normalizedKey.isNotBlank()) {
                batch.delete(db.collection("medicine_keys").document(medicine.normalizedKey))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementViewCount(medicineId: String): Result<Unit> {
        val path = "medicines/$medicineId"
        return try {
            requireUserId()
            db.collection("medicines").document(medicineId)
                .update("viewCount", FieldValue.increment(1L))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitSuggestion(
        medicine: Medicine,
        proposedBoxPrice: Double,
        proposedPiecesPerBox: Long,
        note: String,
        authorName: String
    ): Result<Unit> {
        val path = "medicines/${medicine.id}/suggestions"
        return try {
            val user = requireUser()
            require(proposedBoxPrice > 0.0 && proposedPiecesPerBox >= 1L) { "Valid price and pieces required." }
            val trimmedNote = note.trim().take(400)
            require(trimmedNote.isNotEmpty()) { "Please include a short reason for your update suggestion." }
            val safeAuthor = authorName.trim().ifEmpty {
                user.displayName?.takeIf { it.isNotBlank() } ?: "Contributor"
            }.take(80)
            val proposedPerPiece = calculatePricePerPiece(proposedBoxPrice, proposedPiecesPerBox)

            val docRef = db.collection("medicines").document(medicine.id)
                .collection("suggestions").document()
            val payload = mapOf(
                "medicineId" to medicine.id,
                "medicineOwnerUid" to medicine.addedByUid,
                "authorUid" to user.uid,
                "authorName" to safeAuthor,
                "proposedBoxPrice" to proposedBoxPrice,
                "proposedPiecesPerBox" to proposedPiecesPerBox,
                "proposedPricePerPiece" to proposedPerPiece,
                "note" to trimmedNote,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveSuggestion(
        medicine: Medicine,
        suggestion: MedicineUpdateSuggestion,
        applyChanges: Boolean,
        editorName: String
    ): Result<Unit> {
        val path = "medicines/${medicine.id}/suggestions/${suggestion.id}"
        return try {
            val user = requireUser()
            val medRef = db.collection("medicines").document(medicine.id)
            val sugRef = medRef.collection("suggestions").document(suggestion.id)
            val histRef = medRef.collection("history").document()
            val safeEditor = editorName.trim().ifEmpty {
                user.displayName?.takeIf { it.isNotBlank() } ?: "Contributor"
            }.take(80)

            db.runTransaction { transaction ->
                val medSnap = transaction.get(medRef)
                val currentMed = medSnap.toObject(
                    Medicine::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: throw IllegalStateException("Medicine not found.")

                if (applyChanges) {
                    transaction.update(
                        medRef,
                        mapOf(
                            "boxPrice" to suggestion.proposedBoxPrice,
                            "piecesPerBox" to suggestion.proposedPiecesPerBox,
                            "pricePerPiece" to suggestion.proposedPricePerPiece,
                            "updatedByUid" to user.uid,
                            "updatedByName" to safeEditor,
                            "editCount" to (currentMed.editCount + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    transaction.set(
                        histRef,
                        mapOf(
                            "medicineId" to medicine.id,
                            "action" to "UPDATED",
                            "editorUid" to user.uid,
                            "editorName" to safeEditor,
                            "changeSummary" to "Applied suggestion from ${suggestion.authorName}: ${suggestion.note}".take(500),
                            "previousBoxPrice" to currentMed.boxPrice,
                            "newBoxPrice" to suggestion.proposedBoxPrice,
                            "previousPiecesPerBox" to currentMed.piecesPerBox,
                            "newPiecesPerBox" to suggestion.proposedPiecesPerBox,
                            "previousPricePerPiece" to currentMed.pricePerPiece,
                            "newPricePerPiece" to suggestion.proposedPricePerPiece,
                            "visibility" to "community",
                            "editedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                transaction.update(
                    sugRef,
                    mapOf(
                        "status" to if (applyChanges) "APPLIED" else "DISMISSED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
