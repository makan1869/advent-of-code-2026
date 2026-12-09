package nl.makan1869.advent2026

import java.math.BigInteger

typealias Button = (BigInteger) -> BigInteger

fun main() {
    val octalRadix = 8
    val maxPresses = 3
    val screenDigits = 4

    fun String.toDisplay(): BigInteger = ifEmpty { "0" }.toBigInteger()

    fun Button.cappedAt(limit: BigInteger): Button = { value -> invoke(value).takeIf { it < limit } ?: value }

    fun button(label: String): Button =
        when {
            label == "oct" -> { value -> value.toString(octalRadix).toDisplay() }
            label == "bksp" -> { value -> value.toString().dropLast(1).toDisplay() }
            label.startsWith("*") -> { value -> value * label.drop(1).toBigInteger() }
            label.startsWith("/") -> { value -> value / label.drop(1).toBigInteger() }
            "->" in label -> {
                val (from, to) = label.split("->")
                ({ value -> value.toString().replace(from, to).toDisplay() })
            }
            else -> { value -> (value.toString() + label).toDisplay() }
        }

    fun buttons(input: List<String>): List<Button> =
        input
            .joinToString(" ")
            .split(" ")
            .filter(String::isNotBlank)
            .map { button(it.removeSurrounding("[", "]")) }

    fun newlyReachable(buttons: List<Button>) = bfsLayers(BigInteger.ZERO) { value -> buttons.map { it(value) } }

    fun part1(input: List<String>): BigInteger = newlyReachable(buttons(input)).take(maxPresses + 1).flatten().sumOf { it }

    fun part2(input: List<String>): BigInteger =
        newlyReachable(buttons(input).map { it.cappedAt(BigInteger.TEN.pow(screenDigits)) }).flatten().sumOf { it }

    val input = readInput("Day05")
    part1(input).println()
    part2(input).println()
}
