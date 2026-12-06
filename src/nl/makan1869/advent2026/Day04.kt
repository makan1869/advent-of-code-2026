package nl.makan1869.advent2026

fun main() {
    // A period works when every position it repeats onto agrees on at most one known color.
    fun fewestInstructions(barcode: String): Int =
        (1..barcode.length).first { period ->
            (0 until period).all { start ->
                (barcode.slice(start until barcode.length step period).toSet() - '?').size <= 1
            }
        }

    fun part1(input: List<String>): Int = input.sumOf(::fewestInstructions)

    fun part2(input: List<String>): Int = fewestInstructions(input.joinToString(""))

    val input = readInput("Day04")
    part1(input).println()
    part2(input).println()
}
