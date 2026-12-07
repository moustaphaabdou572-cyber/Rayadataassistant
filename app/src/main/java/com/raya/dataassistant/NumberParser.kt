package com.raya.dataassistant

object NumberParser {
    // Accepts an 8-digit Niger number, optionally preceded by +227.
    private val pattern = Regex("(?<!\\d)(?:\\+?227[\\s().-]?)?([0-9](?:[\\s().-]?[0-9]){7})(?!\\d)")

    fun findNumber(text: String): String? {
        val match = pattern.find(text) ?: return null
        val local = match.groupValues[1].filter { it.isDigit() }
        return local.takeIf { it.length == 8 }
    }
}
