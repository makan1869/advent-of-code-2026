package nl.makan1869.advent2026

import kotlin.math.roundToInt

fun main() {
    fun String.toPosition(): Position = substringBefore(",").toInt() to substringAfter(",").toInt()

    fun Position.toTarget() = mapOf("x" to first.toDouble(), "y" to second.toDouble())

    fun equation(
        name: String,
        words: List<String>,
    ): Map<String, Double> =
        when {
            words[0] == "at" -> mapOf(name to 1.0) + words[1].toPosition().toTarget()
            words[0] == "between" -> mapOf(name to 2.0, words[1] to -1.0, words[3] to -1.0)
            words[1] == "from" -> mapOf(name to 1.0, words[2] to -1.0) + words[0].toPosition().toTarget()
            else -> error("Unknown instruction: $name is ${words.joinToString(" ")}")
        }

    fun Map<String, Double>.minus(
        factor: Double,
        other: Map<String, Double>,
    ) = (keys + other.keys)
        .associateWith { (this[it] ?: 0.0) - factor * (other[it] ?: 0.0) }
        .filterValues { it != 0.0 }

    fun Map<String, Double>.locations() = keys.filter { it.first().isUpperCase() }

    fun locations(input: List<String>): Map<String, Position> {
        val solved = mutableMapOf<String, Map<String, Double>>()
        for (line in input) {
            val equation = equation(line.substringBefore(" is "), line.substringAfter(" is ").split(" "))
            val reduced = solved.entries.fold(equation) { row, (location, solution) -> row.minus(row[location] ?: 0.0, solution) }
            val location = reduced.locations().firstOrNull() ?: continue
            val solution = reduced.mapValues { it.value / reduced.getValue(location) }
            solved.replaceAll { _, other -> other.minus(other[location] ?: 0.0, solution) }
            solved[location] = solution
        }

        return solved
            .filterValues { it.locations().size == 1 }
            .mapValues { (_, solution) -> (solution["x"] ?: 0.0).roundToInt() to (solution["y"] ?: 0.0).roundToInt() }
    }

    val locations = locations(readInput("Day07"))
    locations.getValue("SHOVEL").println()
    locations.getValue("X").println()
}
