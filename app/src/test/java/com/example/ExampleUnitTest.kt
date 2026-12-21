package com.example

import com.example.model.MedicineCategory
import com.example.model.buildNormalizedMedicineKey
import com.example.model.calculatePricePerPiece
import com.example.model.formatBdt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun pricePerPiece_calculatesAccurately() {
        assertEquals(12.0, calculatePricePerPiece(120.0, 10L), 0.001)
        assertEquals(1.25, calculatePricePerPiece(25.0, 20L), 0.001)
        assertEquals(0.0, calculatePricePerPiece(120.0, 0L), 0.001)
        assertEquals("৳12", formatBdt(12.0))
        assertEquals("৳12.50", formatBdt(12.5))
    }

    @Test
    fun normalizedMedicineKey_preventsWhitespaceAndCaseDuplicates() {
        val key1 = buildNormalizedMedicineKey(
            "  Napa  ",
            "Paracetamol",
            "500 mg",
            "Beximco Pharmaceuticals",
            MedicineCategory.TABLET
        )
        val key2 = buildNormalizedMedicineKey(
            "napa",
            "  paracetamol ",
            "500mg",
            "beximco   pharmaceuticals",
            MedicineCategory.TABLET
        )
        val keyDifferentCategory = buildNormalizedMedicineKey(
            "Napa",
            "Paracetamol",
            "500 mg",
            "Beximco Pharmaceuticals",
            MedicineCategory.SYRUP
        )
        assertEquals(64, key1.length)
        assertEquals(key1, key2)
        assertNotEquals(key1, keyDifferentCategory)
    }

    @Test
    fun medicineCategories_hasAll13Categories() {
        assertEquals(13, MedicineCategory.entries.size)
        assertEquals(MedicineCategory.FACE_WASH, MedicineCategory.fromKey("Face Wash"))
        assertEquals(MedicineCategory.SERUM, MedicineCategory.fromKey("Serum"))
    }
}
