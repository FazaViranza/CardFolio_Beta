package com.example.cardfolio_beta

import com.example.cardfolio_beta.data.catalog.deltaReignCards
import com.example.cardfolio_beta.data.catalog.matchingCards
import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    private val cards = deltaReignCards

    @Test fun checklistIsComplete() {
        assertEquals((1..141).toList(), cards.map { it.cardNumber })
        assertEquals(141, cards.distinctBy { it.id }.size)
        for (card in cards) {
            val number = card.cardNumber.toString().padStart(3, '0')
            assertEquals("DLR-$number", card.id)
            assertTrue(card.imageUrl.orEmpty().endsWith("/DLR/DLR_${number}_R_EN.png"))
        }
    }

    @Test fun categoriesAndTypes() {
        assertEquals(114, cards.count { it.types.isNotEmpty() })
        assertEquals(24, cards.matchingCards(type = "Trainer").size)
        assertEquals(3, cards.matchingCards(type = "Energy").size)
        assertEquals(21, cards.matchingCards(type = "Grass").size)
    }

    @Test fun searchCombinesWithFilters() {
        for (q in listOf("  HERAcroSS ", "dlr-001", "1", "#001")) {
            assertEquals("DLR-001", cards.matchingCards(q, "Delta Reign", "Grass", "Common").single().id)
            assertTrue(cards.matchingCards(q, type = "Fire").isEmpty())
        }
    }
}
