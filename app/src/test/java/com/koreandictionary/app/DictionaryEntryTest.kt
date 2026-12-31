package com.koreandictionary.app

import com.koreandictionary.app.data.model.DictionaryEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DictionaryEntryTest {

    @Test
    fun fromRawRow_parsesStandardRow() {
        val entry = DictionaryEntry.fromRawRow(1, "A bank # 은행  (eunhaeng)")
        assertEquals(1, entry?.id)
        assertEquals("A bank", entry?.english)
        assertEquals("은행  (eunhaeng)", entry?.korean)
    }

    @Test
    fun fromRawRow_returnsNullOnMalformedInput() {
        assertNull(DictionaryEntry.fromRawRow(1, null))
        assertNull(DictionaryEntry.fromRawRow(1, ""))
        assertNull(DictionaryEntry.fromRawRow(1, "no delimiter here"))
        assertNull(DictionaryEntry.fromRawRow(1, "# only korean"))
        assertNull(DictionaryEntry.fromRawRow(1, "only english #"))
    }

    @Test
    fun ttsKoreanText_stripsRomanizationParentheses() {
        val entry = DictionaryEntry(1, "Hello", "안녕하세요 (annyeonghaseyo), 여보세요 (yeoboseyo)")
        assertEquals("안녕하세요, 여보세요", entry.ttsKoreanText())
    }

    @Test
    fun koreanSenses_splitsMultipleMeanings() {
        val entry = DictionaryEntry(1, "One", "하나 (hana), 일 (il); 한 (han)")
        assertEquals(listOf("하나 (hana)", "일 (il)", "한 (han)"), entry.koreanSenses())
    }

    @Test
    fun sortResults_prioritizesExactAndPrefixMatches() {
        val entries = listOf(
            DictionaryEntry(1, "Ice water", "얼음물 (eoreummul)"),
            DictionaryEntry(2, "Water", "물 (mul)"),
            DictionaryEntry(3, "Watermelon", "수박 (subak)"),
        )
        val sorted = DictionaryEntry.sortResults(entries, "water")
        assertEquals(listOf(2, 3, 1), sorted.map { it.id })
    }
}
