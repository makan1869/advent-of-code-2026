package nl.makan1869.advent2026

fun main() {
    val passwordStartOffset = 100_000_000_000_000

    tailrec fun letterAt(
        seed: String,
        position: Long,
    ): Char {
        if (position <= seed.length) return seed[(position - 1).toInt()]
        val appended = position - seed.length
        val step = triangularRoot(appended)
        val offset = appended - triangular(step - 1)
        return letterAt(seed, 2 * step - offset)
    }

    fun password(
        input: List<String>,
        extraStart: Long,
    ): String {
        val (seed, start, length) = input.map { it.substringAfter(": ") }
        val first = start.toLong() + extraStart
        return (first..<first + length.toLong()).map { letterAt(seed, it) }.joinToString("")
    }

    fun part1(input: List<String>) = password(input, 0)

    fun part2(input: List<String>) = password(input, passwordStartOffset)

    val input = readInput("Day08")
    part1(input).println()
    part2(input).println()
}
