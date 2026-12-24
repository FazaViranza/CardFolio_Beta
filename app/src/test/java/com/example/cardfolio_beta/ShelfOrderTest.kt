package com.example.cardfolio_beta

import com.example.cardfolio_beta.data.catalog.Grouping
import com.example.cardfolio_beta.data.catalog.byCardNumber
import com.example.cardfolio_beta.data.catalog.deltaReignCards
import com.example.cardfolio_beta.data.catalog.groupedBy
import org.junit.Assert.assertEquals
import org.junit.Test

class ShelfOrderTest {
    private val cards =
        listOf(
            deltaReignCards[9],
            deltaReignCards[1].copy(expansionName = "Other", id = "OTHER-002"),
            deltaReignCards[7],
        )

    @Test
    fun numericOrderAcrossExpansions() {
        assertEquals(listOf(2, 8, 10), cards.byCardNumber().map { it.cardNumber })
        assertEquals(listOf(10, 8, 2), cards.byCardNumber(true).map { it.cardNumber })
    }

    @Test
    fun groupingPreservesEveryCardAndSortOrder() {
        val sorted = cards.byCardNumber()
        Grouping.entries.forEach { mode ->
            val groups = sorted.groupedBy(mode)
            assertEquals(cards.size, groups.values.sumOf { it.size })
            groups.values.forEach { assertEquals(sorted.filter { card -> card in it }, it) }
        }
        assertEquals(2, sorted.groupedBy(Grouping.Expansion).size)
        assertEquals(sorted, sorted.groupedBy(Grouping.None).values.single())
        assertEquals(cards.map { it.rarity }.toSet(), sorted.groupedBy(Grouping.Rarity).keys)
    }
}
