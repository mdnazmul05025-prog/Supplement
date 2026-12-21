package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalAppLanguage
import com.example.model.Medicine
import com.example.model.MedicineCategory
import com.example.model.MedicineEditHistory
import com.example.model.MedicineUpdateSuggestion
import com.example.model.calculatePricePerPiece
import com.example.model.formatBdt
import com.example.model.formatTimestamp
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MedicalGreen
import com.example.ui.theme.MedicalGreenContainer
import com.example.ui.theme.OnClinicalBlueContainer
import com.example.ui.theme.OnMedicalGreenContainer

@Composable
fun MedicineDetailScreen(
    medicine: Medicine?,
    history: List<MedicineEditHistory>,
    suggestions: List<MedicineUpdateSuggestion>,
    currentUserId: String,
    isAdmin: Boolean,
    isBookmarked: Boolean,
    isMutating: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: (Medicine, Boolean) -> Unit,
    onEditClick: (Medicine) -> Unit,
    onDeleteConfirm: (Medicine) -> Unit,
    onSubmitSuggestion: (Medicine, Double, Long, String) -> Unit,
    onResolveSuggestion: (Medicine, MedicineUpdateSuggestion, Boolean) -> Unit
) {
    val lang = LocalAppLanguage.current
    BackHandler { onBack() }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showSuggestionDialog by remember { mutableStateOf(false) }

    if (medicine == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MedicalGreen)
        }
        return
    }

    val category = MedicineCategory.fromKey(medicine.category)
    val canEditOrDelete = medicine.addedByUid == currentUserId || isAdmin
    val pendingSuggestions = remember(suggestions) { suggestions.filter { it.status == "PENDING" } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                        Text(
                            text = AppStrings.detailsTitle(lang),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    IconButton(
                        onClick = { onToggleBookmark(medicine, isBookmarked) },
                        modifier = Modifier.testTag("detail_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) MedicalGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Main Hero Info Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MedicalGreenContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = AppStrings.categoryLabel(category, lang),
                                    tint = MedicalGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = medicine.medicineName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${medicine.genericName} • ${medicine.strength}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ClinicalBlue
                                )
                            }
                        }

                        // Pricing Trio Highlight
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PriceMetricTile(
                                label = AppStrings.pricePerPiece(lang),
                                value = formatBdt(medicine.pricePerPiece),
                                highlight = true,
                                modifier = Modifier.weight(1f)
                            )
                            PriceMetricTile(
                                label = AppStrings.boxPrice(lang),
                                value = formatBdt(medicine.boxPrice),
                                highlight = false,
                                modifier = Modifier.weight(1f)
                            )
                            PriceMetricTile(
                                label = AppStrings.piecesPerBox(lang),
                                value = "${medicine.piecesPerBox}",
                                highlight = false,
                                modifier = Modifier.weight(0.85f)
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        DetailRow(AppStrings.company(lang), medicine.companyName)
                        DetailRow(AppStrings.category(lang), AppStrings.categoryLabel(category, lang))
                        if (medicine.description.isNotBlank()) {
                            DetailRow(AppStrings.description(lang), medicine.description)
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        DetailRow(AppStrings.addedBy(lang), medicine.addedByName)
                        DetailRow(AppStrings.dateAdded(lang), formatTimestamp(medicine.createdAt))
                        DetailRow(AppStrings.updatedBy(lang), medicine.updatedByName)
                        DetailRow(AppStrings.lastUpdated(lang), formatTimestamp(medicine.updatedAt ?: medicine.createdAt))
                    }
                }
            }

            // Action Buttons (Authorized Edit/Delete OR Community Suggestion)
            item {
                if (canEditOrDelete) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onEditClick(medicine) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detail_edit_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppStrings.editMedicine(lang))
                        }
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !isMutating,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detail_delete_button")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppStrings.deleteMedicine(lang))
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ClinicalBlueContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = ClinicalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = AppStrings.protectedRecordNote(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnClinicalBlueContainer
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { showSuggestionDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MedicalGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MedicalGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("suggest_update_button")
                        ) {
                            Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(AppStrings.suggestUpdate(lang))
                        }
                    }
                }
            }

            // Pending Community Suggestions (for Owner / Admin or Submitter)
            if (pendingSuggestions.isNotEmpty()) {
                item {
                    Text(
                        text = AppStrings.communitySuggestions(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = ClinicalBlue
                    )
                }
                items(pendingSuggestions, key = { "sug_${it.id}" }) { sug ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ClinicalBlue.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${sug.authorName} • ${formatTimestamp(sug.createdAt)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ClinicalBlue
                            )
                            Text(
                                text = "${formatBdt(sug.proposedBoxPrice)} / ${sug.proposedPiecesPerBox} pcs (${formatBdt(sug.proposedPricePerPiece)}/pc)",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = MedicalGreen
                            )
                            Text(
                                text = sug.note,
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (canEditOrDelete) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onResolveSuggestion(medicine, sug, true) },
                                        enabled = !isMutating,
                                        colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen),
                                        modifier = Modifier.testTag("apply_suggestion_${sug.id}")
                                    ) {
                                        Text(AppStrings.applySuggestion(lang))
                                    }
                                    OutlinedButton(
                                        onClick = { onResolveSuggestion(medicine, sug, false) },
                                        enabled = !isMutating,
                                        modifier = Modifier.testTag("dismiss_suggestion_${sug.id}")
                                    ) {
                                        Text(AppStrings.dismissSuggestion(lang))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Edit History Audit Trail
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = MedicalGreen)
                    Text(
                        text = "${AppStrings.editHistory(lang)} (${history.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            items(history, key = { it.id }) { entry ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (entry.action == "CREATED") MedicalGreen else ClinicalBlue)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = entry.editorName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = entry.action,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.action == "CREATED") MedicalGreen else ClinicalBlue
                                )
                            }
                            Text(
                                text = entry.changeSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formatTimestamp(entry.editedAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(if (lang == AppLanguage.EN) "Delete Medicine?" else "ওষুধ মুছে ফেলবেন?") },
            text = {
                Text(
                    if (lang == AppLanguage.EN) {
                        "Are you sure you want to permanently remove ${medicine.medicineName} (${medicine.strength}) from the central database?"
                    } else {
                        "আপনি কি নিশ্চিত যে ${medicine.medicineName} (${medicine.strength}) স্থায়ীভাবে মুছে ফেলতে চান?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm(medicine)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                    modifier = Modifier.testTag("confirm_delete_medicine")
                ) {
                    Text(AppStrings.deleteMedicine(lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(AppStrings.dismiss(lang))
                }
            }
        )
    }

    if (showSuggestionDialog) {
        var propPrice by remember {
            mutableStateOf(
                if (medicine.boxPrice % 1.0 == 0.0) medicine.boxPrice.toLong().toString()
                else medicine.boxPrice.toString()
            )
        }
        var propPieces by remember { mutableStateOf(medicine.piecesPerBox.toString()) }
        var propNote by remember { mutableStateOf("") }
        val calcPrice = calculatePricePerPiece(
            propPrice.toDoubleOrNull() ?: 0.0,
            propPieces.toLongOrNull() ?: 0L
        )
        AlertDialog(
            onDismissRequest = { showSuggestionDialog = false },
            title = { Text(AppStrings.suggestUpdate(lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = propPrice,
                        onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) propPrice = it },
                        label = { Text(AppStrings.boxPriceLabel(lang)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = propPieces,
                        onValueChange = { if (it.isEmpty() || it.all { c -> c.isDigit() }) propPieces = it },
                        label = { Text(AppStrings.piecesPerBoxLabel(lang)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${AppStrings.pricePerPiece(lang)}: ${formatBdt(calcPrice)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MedicalGreen
                    )
                    OutlinedTextField(
                        value = propNote,
                        onValueChange = { if (it.length <= 400) propNote = it },
                        label = { Text(if (lang == AppLanguage.EN) "Reason / Note *" else "কারণ / মন্তব্য *") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val bp = propPrice.toDoubleOrNull() ?: 0.0
                        val ppb = propPieces.toLongOrNull() ?: 0L
                        if (bp > 0.0 && ppb >= 1L && propNote.isNotBlank()) {
                            showSuggestionDialog = false
                            onSubmitSuggestion(medicine, bp, ppb, propNote)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen)
                ) {
                    Text(if (lang == AppLanguage.EN) "Submit" else "পাঠান")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSuggestionDialog = false }) {
                    Text(AppStrings.dismiss(lang))
                }
            }
        )
    }
}

@Composable
private fun PriceMetricTile(
    label: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (highlight) MedicalGreenContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) OnMedicalGreenContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (highlight) MedicalGreen else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.38f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.62f)
        )
    }
}
