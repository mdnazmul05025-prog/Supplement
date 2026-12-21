package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalAppLanguage
import com.example.model.Medicine
import com.example.model.MedicineCategory
import com.example.model.UiState
import com.example.model.UserBookmark
import com.example.model.UserProfile
import com.example.ui.components.MedicineCard
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MedicalGreen
import com.example.ui.theme.MedicalGreenContainer

@Composable
fun ProfileScreen(
    currentUserId: String,
    userEmail: String?,
    isAdmin: Boolean,
    userProfile: UserProfile?,
    medicinesState: UiState<List<Medicine>>,
    bookmarks: List<UserBookmark>,
    language: AppLanguage,
    onUpdateProfile: (displayName: String, roleTitle: String, language: AppLanguage) -> Unit,
    onOpenMedicineDetailById: (String) -> Unit,
    onToggleBookmark: (Medicine, Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val lang = LocalAppLanguage.current
    var showEditProfileDialog by remember { mutableStateOf(false) }

    val allMedicines = (medicinesState as? UiState.Success)?.data ?: emptyList()
    val myMedicines = remember(allMedicines, currentUserId) {
        allMedicines.filter { it.addedByUid == currentUserId }
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
    }
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.medicineId }.toSet() }

    val displayName = userProfile?.displayName?.takeIf { it.isNotBlank() } ?: "Contributor"
    val roleTitle = userProfile?.roleTitle?.takeIf { it.isNotBlank() } ?: "Community Contributor"
    val initials = displayName.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }.ifEmpty { "S" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = AppStrings.profileTitle(lang),
                style = MaterialTheme.typography.headlineSmall
            )
        }

        // User Identity Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MedicalGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    if (isAdmin) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = "Verified Admin",
                                            tint = ClinicalBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = roleTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MedicalGreen
                                )
                                if (!userEmail.isNullOrBlank()) {
                                    Text(
                                        text = userEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit profile",
                                tint = MedicalGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatChip(
                            label = AppStrings.contributionsLabel(lang),
                            value = "${myMedicines.size}",
                            modifier = Modifier.weight(1f)
                        )
                        StatChip(
                            label = AppStrings.editsLabel(lang),
                            value = "${userProfile?.editsCount ?: 0L}",
                            modifier = Modifier.weight(1f)
                        )
                        StatChip(
                            label = AppStrings.savedLabel(lang),
                            value = "${bookmarks.size}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Language & Sync Settings Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = ClinicalBlue)
                        Text(
                            text = AppStrings.languageSetting(lang),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEachIndexed { index, option ->
                            SegmentedButton(
                                selected = language == option,
                                onClick = {
                                    onUpdateProfile(displayName, roleTitle, option)
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = AppLanguage.entries.size
                                ),
                                modifier = Modifier.testTag("lang_segment_${option.code}")
                            ) {
                                Text(option.label)
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MedicalGreenContainer.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = MedicalGreen)
                            Text(
                                text = if (lang == AppLanguage.EN) {
                                    "Cloud Firestore real-time sync & offline cache active"
                                } else {
                                    "ক্লাউড ফায়ারস্টোর লাইভ সিঙ্ক ও অফলাইন ক্যাশ সক্রিয়"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Saved Bookmarks
        if (bookmarks.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = ClinicalBlue, modifier = Modifier.size(20.dp))
                    Text(
                        text = AppStrings.savedBookmarks(lang),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
            items(bookmarks, key = { "bm_${it.medicineId}" }) { bm ->
                val cat = MedicineCategory.fromKey(bm.category)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenMedicineDetailById(bm.medicineId) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${bm.medicineName} (${bm.strength})",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${bm.genericName} • ${AppStrings.categoryLabel(cat, lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = MedicalGreen
                        )
                    }
                }
            }
        }

        // My Contributions
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Medication, contentDescription = null, tint = MedicalGreen, modifier = Modifier.size(20.dp))
                Text(
                    text = AppStrings.myContributions(lang),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        if (myMedicines.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (lang == AppLanguage.EN) {
                            "Medicines you add to the global database will appear here."
                        } else {
                            "আপনি যে ওষুধগুলো যোগ করবেন সেগুলো এখানে দেখাবে।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(myMedicines, key = { "mine_${it.id}" }) { med ->
                MedicineCard(
                    medicine = med,
                    isBookmarked = med.id in bookmarkedIds,
                    onClick = { onOpenMedicineDetailById(med.id) },
                    onToggleBookmark = { onToggleBookmark(med, med.id in bookmarkedIds) }
                )
            }
        }

        // Sign Out Button
        item {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(AppStrings.signOut(lang))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditProfileDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var roleInput by remember { mutableStateOf(roleTitle) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = {
                Text(if (lang == AppLanguage.EN) "Edit Contributor Profile" else "প্রোফাইল সম্পাদনা")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(if (lang == AppLanguage.EN) "Full Name" else "পূর্ণ নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )
                    OutlinedTextField(
                        value = roleInput,
                        onValueChange = { roleInput = it },
                        label = { Text(if (lang == AppLanguage.EN) "Role / Affiliation" else "পেশা / পরিচয়") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_role_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onUpdateProfile(nameInput, roleInput, language)
                            showEditProfileDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen),
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Text(if (lang == AppLanguage.EN) "Save" else "সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text(AppStrings.dismiss(lang))
                }
            }
        )
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ClinicalBlueContainer.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MedicalGreen
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
