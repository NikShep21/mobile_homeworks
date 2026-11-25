package com.example.memorinak

internal class MemoryGame(
    val deck: IntArray,
    matchedPositions: IntArray = intArrayOf(),
    openedPositions: IntArray = intArrayOf()
) {
    private val matched = matchedPositions.toMutableSet()
    private val opened = openedPositions.toMutableList()

    val won: Boolean get() = matched.size == deck.size
    val hasOpenPair: Boolean get() = opened.size == 2
    val openPairMatches: Boolean get() = deck[opened[0]] == deck[opened[1]]

    fun isMatched(index: Int) = index in matched
    fun isOpen(index: Int) = index in opened
    fun matchedPositions() = matched.toIntArray()
    fun openedPositions() = opened.toIntArray()

    fun open(index: Int): Boolean {
        if (hasOpenPair || isMatched(index) || isOpen(index)) return false
        opened.add(index)
        return true
    }

    fun resolvePair() {
        if (openPairMatches) matched.addAll(opened)
        opened.clear()
    }

    companion object {
        fun shuffled(faceCount: Int): MemoryGame {
            val pairs = List(faceCount * 2) { it / 2 }
            return MemoryGame(pairs.shuffled().toIntArray())
        }
    }
}
