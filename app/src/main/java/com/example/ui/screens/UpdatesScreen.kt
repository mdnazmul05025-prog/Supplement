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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalAppLanguage
import com.example.model.Medicine
import com.example.model.MedicineCategory
import com.example.model.UiState
import com.example.model.formatBdt
import com.example.model.formatTimestamp
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MedicalGreen
import com.example.ui.theme.MedicalGreenContainer
import com.example.ui.theme.OnClinicalBlueContainer
import com.example.ui.theme.OnMedicalGreenContainer

private enum class UpdateFeedFilter { ALL, NEW_ONLY, EDITED_ONLY }

@Composable
fun UpdatesScreen(
    medicinesState: UiState<List<Medicine>>,
    onOpenMedicineDetail: (Medicine) -> Unit
) {
    val lang = LocalAppLanguage.current
    var filter by remember { mutableStateOf(UpdateFeedFilter.ALL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MedicalGreen
                )
                Text(
                    text = AppStrings.updatesTitle(lang),
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filter == UpdateFeedFilter.ALL,
                        onClick = { filter = UpdateFeedFilter.ALL },
                        label = { Text(AppStrings.filterAll(lang)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MedicalGreenContainer,
                            selectedLabelColor = MedicalGreen
                        ),
                        modifier = Modifier.testTag("updates_filter_all")
                    )
                }
                item {
                    FilterChip(
                        selected = filter == UpdateFeedFilter.NEW_ONLY,
                        onClick = { filter = UpdateFeedFilter.NEW_ONLY },
                        label = { Text(AppStrings.filterNew(lang)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MedicalGreenContainer,
                            selectedLabelColor = MedicalGreen
                        ),
                        modifier = Modifier.testTag("updates_filter_new")
                    )
                }
                item {
                    FilterChip(
                        selected = filter == UpdateFeedFilter.EDITED_ONLY,
                        onClick = { filter = UpdateFeedFilter.EDITED_ONLY },
                        label = { Text(AppStrings.filterEdited(lang)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ClinicalBlueContainer,
                            selectedLabelColor = ClinicalBlue
                        ),
                        modifier = Modifier.testTag("updates_filter_edited")
                    )
                }
            }
        }

        when (medicinesState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MedicalGreen)
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(medicinesState.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                val sorted = remember(medicinesState.data, filter) {
                    val base = medicinesState.data.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                    when (filter) {
                        UpdateFeedFilter.ALL -> base
                        UpdateFeedFilter.NEW_ONLY -> base.filter { it.editCount == 0L }
                        UpdateFeedFilter.EDITED_ONLY -> base.filter { it.editCount > 0L }
                    }
                }

                if (sorted.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (lang == AppLanguage.EN) "No activity matching this filter yet." else "এখনো কোনো আপডেট নেই।",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(sorted, key = { it.id }) { med ->
                            val isEdited = med.editCount > 0L
                            val cat = MedicineCategory.fromKey(med.category)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("update_item_${med.id}")
                                    .clickable { onOpenMedicineDetail(med) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (isEdited) ClinicalBlueContainer else MedicalGreenContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isEdited) Icons.Rounded.EditNote else Icons.Rounded.AddCircle,
                                            contentDescription = null,
                                            tint = if (isEdited) ClinicalBlue else MedicalGreen
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (isEdited) ClinicalBlueContainer else MedicalGreenContainer
                                            ) {
                                                Text(
                                                    text = if (isEdited) {
                                                        if (lang == AppLanguage.EN) "UPDATED (${med.editCount}x)" else "আপডেট (${med.editCount})"
                                                    } else {
                                                        if (lang == AppLanguage.EN) "NEW RECORD" else "নতুন সংযোজন"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isEdited) OnClinicalBlueContainer else OnMedicalGreenContainer,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = formatBdt(med.pricePerPiece) + " " + AppStrings.perPieceShort(lang),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MedicalGreen
                                            )
                                        }
                                        Text(
                                            text = "${med.medicineName} (${med.strength})",
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${med.genericName} • ${AppStrings.categoryLabel(cat, lang)} • ${med.companyName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "${med.updatedByName.ifBlank { med.addedByName }} • ${formatTimestamp(med.updatedAt ?: med.createdAt)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}
