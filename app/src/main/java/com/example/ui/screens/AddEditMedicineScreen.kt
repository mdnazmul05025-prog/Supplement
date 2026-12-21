package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalAppLanguage
import com.example.model.Medicine
import com.example.model.MedicineCategory
import com.example.model.calculatePricePerPiece
import com.example.model.formatBdt
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MedicalGreen
import com.example.ui.theme.MedicalGreenContainer
import com.example.ui.theme.OnMedicalGreenContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditMedicineScreen(
    existingMedicine: Medicine? = null,
    isSaving: Boolean,
    onNavigateBack: (() -> Unit)? = null,
    onSubmit: (
        medicineName: String,
        genericName: String,
        strength: String,
        companyName: String,
        category: MedicineCategory,
        piecesPerBox: Long,
        boxPrice: Double,
        description: String
    ) -> Unit
) {
    val lang = LocalAppLanguage.current
    val isEditMode = existingMedicine != null

    if (isEditMode && onNavigateBack != null) {
        BackHandler { onNavigateBack() }
    }

    var medicineName by rememberSaveable(existingMedicine?.id) {
        mutableStateOf(existingMedicine?.medicineName ?: "")
    }
    var genericName by rememberSaveable(existingMedicine?.id) {
        mutableStateOf(existingMedicine?.genericName ?: "")
    }
    var strength by rememberSaveable(existingMedicine?.id) {
        mutableStateOf(existingMedicine?.strength ?: "")
    }
    var companyName by rememberSaveable(existingMedicine?.id) {
        mutableStateOf(existingMedicine?.companyName ?: "")
    }
    var selectedCategory by rememberSaveable(existingMedicine?.id) {
        mutableStateOf(MedicineCategory.fromKey(existingMedicine?.category))
    }
    var piecesPerBoxInput by rememberSaveable(existingMedicine?.id) {
        mutableStateOf(existingMedicine?.piecesPerBox?.toString() ?: "")
    }
    var boxPriceInput by rememberSaveable(existingMedicine?.id) {
        mutableStateOf(
            existingMedicine?.boxPrice?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var description by rememberSaveable(existingMedicine?.id) {
        mutableStateOf(existingMedicine?.description ?: "")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedPieces = piecesPerBoxInput.trim().toLongOrNull() ?: 0L
    val parsedBoxPrice = boxPriceInput.trim().toDoubleOrNull() ?: 0.0
    val autoPricePerPiece = remember(parsedBoxPrice, parsedPieces) {
        calculatePricePerPiece(parsedBoxPrice, parsedPieces)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onNavigateBack != null) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("add_edit_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
                Text(
                    text = if (isEditMode) AppStrings.editMedicineTitle(lang) else AppStrings.addMedicineTitle(lang),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = medicineName,
                        onValueChange = { medicineName = it; validationError = null },
                        label = { Text(AppStrings.medicineNameLabel(lang)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MedicalGreen),
                        modifier = Modifier.fillMaxWidth().testTag("input_medicine_name")
                    )

                    OutlinedTextField(
                        value = genericName,
                        onValueChange = { genericName = it; validationError = null },
                        label = { Text(AppStrings.genericNameLabel(lang)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MedicalGreen),
                        modifier = Modifier.fillMaxWidth().testTag("input_generic_name")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = strength,
                            onValueChange = { strength = it; validationError = null },
                            label = { Text(AppStrings.strengthLabel(lang)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MedicalGreen),
                            modifier = Modifier.weight(1f).testTag("input_strength")
                        )
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it; validationError = null },
                            label = { Text(AppStrings.companyNameLabel(lang)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MedicalGreen),
                            modifier = Modifier.weight(1.2f).testTag("input_company_name")
                        )
                    }

                    Text(
                        text = AppStrings.categoryLabel(lang),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MedicineCategory.entries.forEach { cat ->
                            val selected = selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = { Text(AppStrings.categoryLabel(cat, lang)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.Check else cat.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MedicalGreenContainer,
                                    selectedLabelColor = MedicalGreen
                                ),
                                modifier = Modifier.testTag("category_chip_${cat.key}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = boxPriceInput,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    boxPriceInput = input
                                    validationError = null
                                }
                            },
                            label = { Text(AppStrings.boxPriceLabel(lang)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MedicalGreen),
                            modifier = Modifier.weight(1f).testTag("input_box_price")
                        )

                        OutlinedTextField(
                            value = piecesPerBoxInput,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.all { it.isDigit() }) {
                                    piecesPerBoxInput = input
                                    validationError = null
                                }
                            },
                            label = { Text(AppStrings.piecesPerBoxLabel(lang)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MedicalGreen),
                            modifier = Modifier.weight(1f).testTag("input_pieces_per_box")
                        )
                    }

                    // Automatic Price Per Piece Calculation Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (autoPricePerPiece > 0.0) MedicalGreenContainer else ClinicalBlueContainer.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (autoPricePerPiece > 0.0) MedicalGreen.copy(alpha = 0.4f) else ClinicalBlue.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("auto_price_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Calculate,
                                    contentDescription = null,
                                    tint = if (autoPricePerPiece > 0.0) MedicalGreen else ClinicalBlue
                                )
                                Column {
                                    Text(
                                        text = AppStrings.pricePerPieceAuto(lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OnMedicalGreenContainer
                                    )
                                    Text(
                                        text = if (parsedBoxPrice > 0.0 && parsedPieces > 0L) {
                                            "${formatBdt(parsedBoxPrice)} ÷ $parsedPieces"
                                        } else {
                                            AppStrings.formulaLabel(lang)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = if (autoPricePerPiece > 0.0) formatBdt(autoPricePerPiece) else "৳0",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (autoPricePerPiece > 0.0) MedicalGreen else ClinicalBlue,
                                modifier = Modifier.testTag("calculated_price_per_piece")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (it.length <= 1000) description = it },
                        label = { Text(AppStrings.descriptionLabel(lang)) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MedicalGreen),
                        modifier = Modifier.fillMaxWidth().testTag("input_description")
                    )
                }
            }

            if (validationError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validationError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val name = medicineName.trim()
                    val generic = genericName.trim()
                    val str = strength.trim()
                    val company = companyName.trim()
                    if (name.isEmpty() || generic.isEmpty() || str.isEmpty() || company.isEmpty()) {
                        validationError = if (lang == AppLanguage.BN) {
                            "অনুগ্রহ করে সকল আবশ্যক ঘর পূরণ করুন।"
                        } else {
                            "Please fill in Medicine Name, Generic Name, Strength, and Company Name."
                        }
                        return@Button
                    }
                    if (parsedPieces < 1L || parsedPieces > 100000L) {
                        validationError = if (lang == AppLanguage.BN) {
                            "প্রতি বক্সে পিস সংখ্যা ১ থেকে ১০০,০০০ এর মধ্যে হতে হবে।"
                        } else {
                            "Pieces per box must be between 1 and 100,000."
                        }
                        return@Button
                    }
                    if (parsedBoxPrice <= 0.0 || autoPricePerPiece <= 0.0) {
                        validationError = if (lang == AppLanguage.BN) {
                            "বক্সের সঠিক দাম লিখুন।"
                        } else {
                            "Please enter a valid positive Box Price."
                        }
                        return@Button
                    }
                    onSubmit(
                        name,
                        generic,
                        str,
                        company,
                        selectedCategory,
                        parsedPieces,
                        parsedBoxPrice,
                        description.trim()
                    )
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MedicalGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_medicine_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(Icons.Rounded.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEditMode) AppStrings.updateMedicine(lang) else AppStrings.saveMedicine(lang),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
