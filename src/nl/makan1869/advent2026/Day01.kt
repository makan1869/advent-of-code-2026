package nl.makan1869.advent2026

fun main() {
    fun List<String>.countsByFrequency() = groupingBy { it }.eachCount().entries

    fun part1(input: List<String>): Long =
        input.countsByFrequency()
            .sortedByDescending { it.value }
            .take(3)
            .fold(1L) { product, (id, _) -> product * id.toLong() }

    fun part2(input: List<String>): Long =
        input.countsByFrequency()
            .sortedBy { it.value }
            .take(3)
            .fold(1L) { product, (id, _) -> product * id.toLong() }

    val testInput = readInput("Day01_test")
    check(part1(testInput) == 186276L)
    check(part2(testInput) == 193050L)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
