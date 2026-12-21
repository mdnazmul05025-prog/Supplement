package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalAppLanguage
import com.example.model.Medicine
import com.example.model.MedicineCategory
import com.example.model.UiState
import com.example.ui.components.MedicineCard
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueContainer
import com.example.ui.theme.MedicalGreen
import com.example.ui.theme.MedicalGreenContainer
import com.example.viewmodel.SearchSortOption

@Composable
fun SearchScreen(
    medicinesState: UiState<List<Medicine>>,
    query: String,
    selectedCategory: MedicineCategory?,
    sortOption: SearchSortOption,
    bookmarkedIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (MedicineCategory?) -> Unit,
    onSelectSortOption: (SearchSortOption) -> Unit,
    onOpenMedicineDetail: (Medicine) -> Unit,
    onToggleBookmark: (Medicine, Boolean) -> Unit
) {
    val lang = LocalAppLanguage.current
    var sortMenuExpanded by remember { mutableStateOf(false) }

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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.searchTitle(lang),
                    style = MaterialTheme.typography.headlineSmall
                )
                Box {
                    IconButton(
                        onClick = { sortMenuExpanded = true },
                        modifier = Modifier.testTag("search_sort_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "Sort medicines",
                            tint = MedicalGreen
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        SearchSortOption.entries.forEach { option ->
                            val label = when (option) {
                                SearchSortOption.RECENTLY_UPDATED -> if (lang == AppLanguage.EN) "Recently Updated" else "সর্বশেষ আপডেট"
                                SearchSortOption.POPULAR -> if (lang == AppLanguage.EN) "Most Popular" else "সবচেয়ে জনপ্রিয়"
                                SearchSortOption.PRICE_LOW_HIGH -> if (lang == AppLanguage.EN) "Price: Low to High" else "দাম: কম থেকে বেশি"
                                SearchSortOption.PRICE_HIGH_LOW -> if (lang == AppLanguage.EN) "Price: High to Low" else "দাম: বেশি থেকে কম"
                            }
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    onSelectSortOption(option)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(AppStrings.searchPlaceholder(lang)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MedicalGreen
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MedicalGreen,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input_field")
            )

            // Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text(AppStrings.allCategories(lang)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MedicalGreenContainer,
                            selectedLabelColor = MedicalGreen
                        ),
                        modifier = Modifier.testTag("filter_chip_all")
                    )
                }
                items(MedicineCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            onSelectCategory(if (selectedCategory == category) null else category)
                        },
                        label = { Text(AppStrings.categoryLabel(category, lang)) },
                        leadingIcon = {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MedicalGreenContainer,
                            selectedLabelColor = MedicalGreen
                        ),
                        modifier = Modifier.testTag("filter_chip_${category.key}")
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
                val allMedicines = medicinesState.data
                val trimmedQuery = query.trim().lowercase()

                // Fast live suggestions while typing
                val suggestions = remember(allMedicines, trimmedQuery) {
                    if (trimmedQuery.isEmpty()) emptyList()
                    else {
                        allMedicines.flatMap { med ->
                            listOf(med.medicineName, med.genericName, med.companyName, med.strength)
                        }
                            .distinct()
                            .filter { it.lowercase().contains(trimmedQuery) && !it.equals(query.trim(), ignoreCase = true) }
                            .take(6)
                    }
                }

                val filtered = remember(allMedicines, trimmedQuery, selectedCategory, sortOption) {
                    val byCategory = if (selectedCategory == null) allMedicines
                    else allMedicines.filter { MedicineCategory.fromKey(it.category) == selectedCategory }

                    val byQuery = if (trimmedQuery.isEmpty()) byCategory
                    else byCategory.filter { med ->
                        med.medicineName.lowercase().contains(trimmedQuery) ||
                            med.genericName.lowercase().contains(trimmedQuery) ||
                            med.companyName.lowercase().contains(trimmedQuery) ||
                            med.strength.lowercase().contains(trimmedQuery) ||
                            med.category.lowercase().contains(trimmedQuery)
                    }

                    when (sortOption) {
                        SearchSortOption.RECENTLY_UPDATED -> byQuery.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                        SearchSortOption.POPULAR -> byQuery.sortedByDescending { it.viewCount + (it.editCount * 2) }
                        SearchSortOption.PRICE_LOW_HIGH -> byQuery.sortedBy { it.pricePerPiece }
                        SearchSortOption.PRICE_HIGH_LOW -> byQuery.sortedByDescending { it.pricePerPiece }
                    }
                }

                if (suggestions.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(suggestions) { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ClinicalBlueContainer,
                                modifier = Modifier.clickable { onQueryChange(suggestion) }
                            ) {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ClinicalBlue,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = AppStrings.resultsCount(lang, filtered.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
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
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id }) { med ->
                            MedicineCard(
                                medicine = med,
                                isBookmarked = med.id in bookmarkedIds,
                                onClick = { onOpenMedicineDetail(med) },
                                onToggleBookmark = { onToggleBookmark(med, med.id in bookmarkedIds) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}
