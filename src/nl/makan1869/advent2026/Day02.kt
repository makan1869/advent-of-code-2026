package nl.makan1869.advent2026

fun main() {
    val colors = "roygbv"

    fun stepTo(position: Int, target: Int) = (target - position - 1).mod(colors.length) + 1

    fun part1(input: List<String>): Int {
        var position = 0
        var distance = 0
        for (color in input.joinToString("")) {
            val target = colors.indexOf(color)
            distance += stepTo(position, target)
            position = target
        }
        return distance
    }

    fun part2(input: List<String>): Int {
        val remaining = IntArray(colors.length)
        for (color in input.joinToString("")) remaining[colors.indexOf(color)]++

        var position = 0
        var distance = 0
        repeat(remaining.sum()) {
            val target = colors.indices.filter { remaining[it] > 0 }.maxBy { stepTo(position, it) }
            remaining[target]--
            distance += stepTo(position, target)
            position = target
        }
        return distance
    }

    val input = readInput("Day02")
    part1(input).println()
    part2(input).println()
}
