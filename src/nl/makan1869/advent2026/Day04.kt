package nl.makan1869.advent2026

fun main() {
    fun fewestInstructions(barcode: String): Int =
        (1..barcode.length).first { period ->
            (0..<period).all { start ->
                (barcode.slice(start..<barcode.length step period).toSet() - '?').size <= 1
            }
        }

    fun part1(input: List<String>): Int = input.sumOf(::fewestInstructions)

    fun part2(input: List<String>): Int = fewestInstructions(input.joinToString(""))

    val input = readInput("Day04")
    part1(input).println()
    part2(input).println()
}
