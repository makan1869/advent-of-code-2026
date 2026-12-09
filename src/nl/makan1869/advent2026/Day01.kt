package nl.makan1869.advent2026

fun main() {
    val idsToMultiply = 3

    fun idsFromLeastToMostCommon(input: List<String>): List<Long> =
        input
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedBy { it.value }
            .map { it.key.toLong() }

    fun part1(input: List<String>): Long = idsFromLeastToMostCommon(input).takeLast(idsToMultiply).reduce(Long::times)

    fun part2(input: List<String>): Long = idsFromLeastToMostCommon(input).take(idsToMultiply).reduce(Long::times)

    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
