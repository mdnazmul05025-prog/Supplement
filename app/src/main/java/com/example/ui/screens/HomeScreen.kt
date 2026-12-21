package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalAppLanguage
import com.example.model.Medicine
import com.example.model.MedicineCategory
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.MedicineCard
import com.example.ui.components.MedicineCompactCard
import com.example.ui.components.SupplementBrandBadge
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MedicalGreen
import com.example.ui.theme.MedicalGreenContainer

@Composable
fun HomeScreen(
    medicinesState: UiState<List<Medicine>>,
    userProfile: UserProfile?,
    bookmarkedIds: Set<String>,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAddMedicine: () -> Unit,
    onSelectCategory: (MedicineCategory) -> Unit,
    onOpenMedicineDetail: (Medicine) -> Unit,
    onToggleBookmark: (Medicine, Boolean) -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val lang = LocalAppLanguage.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SupplementBrandBadge(showLiveSync = true)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.testTag("home_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = AppStrings.profileTitle(lang),
                            tint = MedicalGreen,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        // Prominent Search Bar + Add Button
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = onOpenSearch,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("home_search_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MedicalGreen
                        )
                        Text(
                            text = AppStrings.searchPlaceholder(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Dashboard Stats & CTA Banner
                val totalCount = (medicinesState as? UiState.Success)?.data?.size ?: 0
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_medical),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MedicalGreen.copy(alpha = 0.92f),
                                        ClinicalBlue.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.totalMedicines(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "$totalCount",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = JetBrainsMonoFamily
                                ),
                                color = Color.White
                            )
                            Text(
                                text = AppStrings.tagline(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = onOpenAddMedicine,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = MedicalGreen
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_add_medicine_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (lang == AppLanguage.EN) "Add New" else "নতুন যোগ",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Loading / Error state
        when (medicinesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MedicalGreen)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(
                            text = medicinesState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                val allMedicines = medicinesState.data
                val countsByCat = allMedicines.groupingBy { MedicineCategory.fromKey(it.category) }.eachCount()

                // Category Grid (All 13 categories)
                item {
                    SectionTitleRow(
                        title = AppStrings.categories(lang),
                        actionText = AppStrings.seeAll(lang),
                        onActionClick = onOpenSearch
                    )
                    CategoryGrid(
                        countsByCategory = countsByCat,
                        onSelectCategory = onSelectCategory
                    )
                }

                if (allMedicines.isEmpty()) {
                    item {
                        EmptyMedicinesHomeCard(
                            onAddClick = onOpenAddMedicine
                        )
                    }
                } else {
                    // Recently Added Medicines
                    val recentlyAdded = allMedicines.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }.take(8)
                    item {
                        SectionTitleRow(
                            title = AppStrings.recentlyAdded(lang),
                            actionText = AppStrings.seeAll(lang),
                            onActionClick = onOpenSearch
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(recentlyAdded, key = { "added_${it.id}" }) { med ->
                                MedicineCompactCard(
                                    medicine = med,
                                    onClick = { onOpenMedicineDetail(med) }
                                )
                            }
                        }
                    }

                    // Popular Medicines
                    val popular = allMedicines.sortedByDescending { it.viewCount + (it.editCount * 2) }.take(8)
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        SectionTitleRow(
                            title = AppStrings.popularMedicines(lang),
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            actionText = AppStrings.seeAll(lang),
                            onActionClick = onOpenSearch
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(popular, key = { "popular_${it.id}" }) { med ->
                                MedicineCompactCard(
                                    medicine = med,
                                    onClick = { onOpenMedicineDetail(med) }
                                )
                            }
                        }
                    }

                    // Recently Updated Medicines
                    val recentlyUpdated = allMedicines
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                        .take(5)
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        SectionTitleRow(
                            title = AppStrings.recentlyUpdated(lang),
                            icon = Icons.Rounded.Update,
                            actionText = AppStrings.seeAll(lang),
                            onActionClick = onOpenUpdates
                        )
                    }
                    items(recentlyUpdated, key = { "updated_${it.id}" }) { med ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                            MedicineCard(
                                medicine = med,
                                isBookmarked = med.id in bookmarkedIds,
                                onClick = { onOpenMedicineDetail(med) },
                                onToggleBookmark = { onToggleBookmark(med, med.id in bookmarkedIds) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    actionText: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MedicalGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        TextButton(onClick = onActionClick) {
            Text(
                text = actionText,
                color = ClinicalBlue,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun CategoryGrid(
    countsByCategory: Map<MedicineCategory, Int>,
    onSelectCategory: (MedicineCategory) -> Unit
) {
    val lang = LocalAppLanguage.current
    val rows = MedicineCategory.entries.chunked(3)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowCategories ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowCategories.forEach { category ->
                    val count = countsByCategory[category] ?: 0
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("category_tile_${category.key}")
                            .clickable { onSelectCategory(category) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (count > 0) MedicalGreenContainer else ClinicalBlueContainer.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = AppStrings.categoryLabel(category, lang),
                                    tint = if (count > 0) MedicalGreen else ClinicalBlue,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Text(
                                text = AppStrings.categoryLabel(category, lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                repeat(3 - rowCategories.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun EmptyMedicinesHomeCard(onAddClick: () -> Unit) {
    val lang = LocalAppLanguage.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MedicalGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Medication,
                    contentDescription = null,
                    tint = MedicalGreen,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = AppStrings.noMedicinesTitle(lang),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = AppStrings.noMedicinesHint(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(AppStrings.addNewMedicine(lang))
            }
        }
    }
}
