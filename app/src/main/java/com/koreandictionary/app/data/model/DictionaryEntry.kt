package com.koreandictionary.app.data.model

data class DictionaryEntry(
    val id: Int,
    val english: String,
    val korean: String,
) {
    /**
     * Splits multi-sense Korean entries like "하나 (hana), 일 (il)" into clean display lines.
     */
    fun koreanSenses(): List<String> {
        return korean
            .split(Regex("\\)[,;]\\s*"))
            .mapIndexed { index, part ->
                val trimmed = part.trim()
                if (index < korean.split(Regex("\\)[,;]\\s*")).lastIndex && trimmed.contains("(") && !trimmed.endsWith(")")) {
                    "$trimmed)"
                } else {
                    trimmed
                }
            }
            .filter { it.isNotEmpty() }
    }

    /**
     * Extracts clean Hangul text without parenthetical romanization for natural Korean TTS playback.
     */
    fun ttsKoreanText(): String {
        val withoutParens = korean
            .replace(Regex("\\([^)]*\\)"), "")
            .replace(Regex("\\s{2,}"), " ")
            .replace(Regex("\\s+([,;])"), "$1")
            .trim()
        return withoutParens.ifEmpty { korean }
    }

    companion object {
        fun fromRawRow(id: Int, rawData: String?): DictionaryEntry? {
            if (rawData.isNullOrBlank()) return null
            val delimiterIndex = rawData.indexOf('#')
            if (delimiterIndex <= 0 || delimiterIndex >= rawData.lastIndex) return null
            val english = rawData.substring(0, delimiterIndex).trim()
            val korean = rawData.substring(delimiterIndex + 1).trim()
            if (english.isEmpty() || korean.isEmpty()) return null
            return DictionaryEntry(id = id, english = english, korean = korean)
        }

        fun sortResults(entries: List<DictionaryEntry>, query: String): List<DictionaryEntry> {
            val normalized = query.trim().lowercase()
            if (normalized.isEmpty()) return entries
            return entries.sortedWith(
                compareBy<DictionaryEntry>(
                    { entry ->
                        val eng = entry.english.lowercase()
                        val kor = entry.korean.lowercase()
                        when {
                            eng == normalized || kor.startsWith("$normalized ") || kor == normalized -> 0
                            eng.startsWith(normalized) || kor.startsWith(normalized) -> 1
                            else -> 2
                        }
                    },
                    { it.korean.length },
                    { it.english.length }
                )
            )
        }
    }
}
