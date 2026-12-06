package nl.makan1869.advent2026

fun main() {
    val colors = "roygbv"

    fun distance(
        from: Int,
        to: Int,
    ) = (to - from - 1).mod(colors.length) + 1

    fun program(input: List<String>): List<Int> = input.joinToString("").map(colors::indexOf)

    // The robot starts at red, which is index 0.
    fun part1(input: List<String>): Int = (listOf(0) + program(input)).zipWithNext(::distance).sum()

    fun part2(input: List<String>): Int {
        val remaining = program(input).groupingBy { it }.eachCount().toMutableMap()
        return generateSequence(0) { position ->
            remaining.keys.maxByOrNull { distance(position, it) }?.also { target ->
                val left = remaining.getValue(target) - 1
                if (left == 0) remaining -= target else remaining[target] = left
            }
        }.zipWithNext(::distance).sum()
    }

    val input = readInput("Day02")
    part1(input).println()
    part2(input).println()
}
