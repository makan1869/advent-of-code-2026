package nl.makan1869.advent2026

import java.math.BigInteger

typealias Button = (BigInteger) -> BigInteger

fun main() {
    fun String.toDisplay(): BigInteger = ifEmpty { "0" }.toBigInteger()

    fun Button.cappedAt(limit: BigInteger): Button = { value -> invoke(value).takeIf { it < limit } ?: value }

    fun button(label: String): Button = when {
        label == "oct" -> { value -> value.toString(8).toDisplay() }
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
        input.joinToString(" ").split(" ").filter(String::isNotBlank).map { button(it.removeSurrounding("[", "]")) }


    fun newlyReachable(buttons: List<Button>): Sequence<Set<BigInteger>> {
        val seen = mutableSetOf(BigInteger.ZERO)
        return generateSequence(setOf(BigInteger.ZERO)) { values ->
            values.flatMap { value -> buttons.map { it(value) } }.filterTo(mutableSetOf(), seen::add).ifEmpty { null }
        }
    }

    fun part1(input: List<String>): BigInteger = newlyReachable(buttons(input)).take(4).flatten().sumOf { it }

    fun part2(input: List<String>): BigInteger =
        newlyReachable(buttons(input).map { it.cappedAt(BigInteger.TEN.pow(4)) }).flatten().sumOf { it }

    val input = readInput("Day05")
    part1(input).println()
    part2(input).println()
}
