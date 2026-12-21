package com.example.model

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleanHands
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Sanitizer
import androidx.compose.material.icons.rounded.Soap
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

enum class MedicineCategory(
    val key: String,
    val displayNameEn: String,
    val displayNameBn: String,
    val icon: ImageVector
) {
    TABLET("Tablet", "Tablet", "ট্যাবলেট", Icons.Rounded.Medication),
    CAPSULE("Capsule", "Capsule", "ক্যাপসুল", Icons.Rounded.Medication),
    SYRUP("Syrup", "Syrup", "সিরাপ", Icons.Rounded.Science),
    INJECTION("Injection", "Injection", "ইনজেকশন", Icons.Rounded.Vaccines),
    SOAP("Soap", "Soap", "সাবান", Icons.Rounded.Soap),
    SHAMPOO("Shampoo", "Shampoo", "শ্যাম্পু", Icons.Rounded.Sanitizer),
    DROPS("Drops", "Drops", "ড্রপস", Icons.Rounded.WaterDrop),
    CREAM("Cream", "Cream", "ক্রিম", Icons.Rounded.Spa),
    OINTMENT("Ointment", "Ointment", "অয়েন্টমেন্ট", Icons.Rounded.Healing),
    LOTION("Lotion", "Lotion", "লোশন", Icons.Rounded.LocalDrink),
    FACE_WASH("Face Wash", "Face Wash", "ফেস ওয়াশ", Icons.Rounded.FaceRetouchingNatural),
    SERUM("Serum", "Serum", "সিরাম", Icons.Rounded.AutoAwesome),
    OTHER("Other", "Other", "অন্যান্য", Icons.Rounded.MoreHoriz);

    companion object {
        fun fromKey(raw: String?): MedicineCategory {
            if (raw.isNullOrBlank()) return OTHER
            return entries.firstOrNull {
                it.key.equals(raw.trim(), ignoreCase = true) ||
                    it.name.equals(raw.trim(), ignoreCase = true)
            } ?: OTHER
        }
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val roleTitle: String = "",
    val preferredLanguage: String = "en",
    val contributionsCount: Long = 0L,
    val editsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserBookmark(
    @DocumentId val id: String = "",
    val medicineId: String = "",
    val medicineName: String = "",
    val genericName: String = "",
    val strength: String = "",
    val category: String = "Tablet",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Medicine(
    @DocumentId val id: String = "",
    val medicineName: String = "",
    val genericName: String = "",
    val strength: String = "",
    val companyName: String = "",
    val category: String = "Tablet",
    val piecesPerBox: Long = 1L,
    val boxPrice: Double = 0.0,
    val pricePerPiece: Double = 0.0,
    val description: String = "",
    val normalizedKey: String = "",
    val visibility: String = "community",
    val addedByUid: String = "",
    val addedByName: String = "",
    val updatedByUid: String = "",
    val updatedByName: String = "",
    val editCount: Long = 0L,
    val viewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MedicineEditHistory(
    @DocumentId val id: String = "",
    val medicineId: String = "",
    val action: String = "CREATED",
    val editorUid: String = "",
    val editorName: String = "",
    val changeSummary: String = "",
    val previousBoxPrice: Double? = null,
    val newBoxPrice: Double = 0.0,
    val previousPiecesPerBox: Long? = null,
    val newPiecesPerBox: Long = 1L,
    val previousPricePerPiece: Double? = null,
    val newPricePerPiece: Double = 0.0,
    val visibility: String = "community",
    @ServerTimestamp val editedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MedicineUpdateSuggestion(
    @DocumentId val id: String = "",
    val medicineId: String = "",
    val medicineOwnerUid: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val proposedBoxPrice: Double = 0.0,
    val proposedPiecesPerBox: Long = 1L,
    val proposedPricePerPiece: Double = 0.0,
    val note: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface AddMedicineOutcome {
    data class Created(val medicineId: String) : AddMedicineOutcome
    data class DuplicateFound(val existing: Medicine) : AddMedicineOutcome
}

sealed interface EditMedicineOutcome {
    data object Updated : EditMedicineOutcome
    data class DuplicateFound(val existing: Medicine) : EditMedicineOutcome
}

fun calculatePricePerPiece(boxPrice: Double, piecesPerBox: Long): Double {
    if (boxPrice <= 0.0 || piecesPerBox <= 0L) return 0.0
    val raw = boxPrice / piecesPerBox.toDouble()
    return (raw * 100.0).roundToLong() / 100.0
}

fun formatBdt(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        maximumFractionDigits = 2
    }
    return "৳${formatter.format(amount)}"
}

fun formatTimestamp(timestamp: Timestamp?): String {
    val date: Date = timestamp?.toDate() ?: return "Syncing..."
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(date)
}

fun normalizeSegment(input: String): String {
    return input.trim()
        .lowercase(Locale.ROOT)
        .replace(Regex("\\s+"), " ")
}

fun buildNormalizedMedicineKey(
    medicineName: String,
    genericName: String,
    strength: String,
    companyName: String,
    category: MedicineCategory
): String {
    val canonical = listOf(
        normalizeSegment(medicineName),
        normalizeSegment(genericName),
        normalizeSegment(strength).replace(" ", ""),
        normalizeSegment(companyName),
        normalizeSegment(category.key)
    ).joinToString("|")
    val digest = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}
