package com.example.cardfolio_beta

import com.example.cardfolio_beta.data.catalog.deltaReignCards
import com.example.cardfolio_beta.data.catalog.matchingCards
import com.example.cardfolio_beta.data.catalog.parseExpansionCard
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

    @Test fun expansionsHaveDistinctNumbersAndGalleryIds() {
        val source = java.io.File("../backend/data/sets/expansions.tsv")
        val all = cards + source.readLines().map(::parseExpansionCard)
        assertEquals(5447, all.distinctBy { it.id }.size)
        assertEquals(5447, all.distinctBy { it.expansionCode to it.cardNumber }.size)
        assertEquals(247, all.matchingCards(expansion = "Lost Origin").size)
        assertEquals(258, all.matchingCards(expansion = "Scarlet & Violet").size)
        assertEquals(27, all.matchingCards("#005").size)
        assertEquals(27, all.map { it.expansionName }.distinct().size)
        assertEquals("CRZ-GG1", all.matchingCards("#gg01").single().id)
        assertEquals("SIT-TG1", all.matchingCards("TG1", "Silver Tempest").single().id)
        assertEquals("30C-G", all.matchingCards("#G").single().id)
        assertEquals(listOf("Lightning", "Metal"), all.matchingCards("CC11").single().types)
        assertEquals("LOR-005", all.matchingCards("5", "Lost Origin").single().id)
        val gallery = all.matchingCards("#TG05", "Lost Origin", "Lightning").single()
        assertEquals("LOR-TG5", gallery.id)
        assertEquals("Pikachu", gallery.name)
        assertTrue(gallery.imageUrl.orEmpty().endsWith("/LOR/LOR_TG5_R_EN.png"))
    }
}
