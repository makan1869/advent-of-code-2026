package nl.makan1869.advent2026

fun main() {
    fun productOfIds(input: List<String>, order: Comparator<Map.Entry<String, Int>>): Long =
        input.countsByFrequency()
            .sortedWith(order)
            .take(3)
            .map { it.key.toLong() }
            .product()

    fun part1(input: List<String>): Long = productOfIds(input, compareByDescending { it.value })

    fun part2(input: List<String>): Long = productOfIds(input, compareBy { it.value })

    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
