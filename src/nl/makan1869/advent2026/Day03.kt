package nl.makan1869.advent2026

fun main() {
    fun List<String>.isTree(row: Int, col: Int) = charAtOrNull(row, col) == '#'

    fun part1(input: List<String>): Int {
        var squares = 0
        input.forEachPositionOf('#') { row, col ->
            var side = 1
            while (row + side < input.size && col + side < input[row].length) {
                if (input.isTree(row, col + side) && input.isTree(row + side, col) && input.isTree(row + side, col + side)) {
                    squares++
                }
                side++
            }
        }
        return squares
    }

    // Every square has exactly one counter-clockwise edge vector (a, b) with a > 0 and b >= 0.
    fun part2(input: List<String>): Int {
        val size = maxOf(input.size, input.maxOf { it.length })
        var squares = 0
        input.forEachPositionOf('#') { row, col ->
            for (a in 1 until size) {
                for (b in 0 until size) {
                    if (input.isTree(row + a, col + b) &&
                        input.isTree(row + a - b, col + b + a) &&
                        input.isTree(row - b, col + a)
                    ) {
                        squares++
                    }
                }
            }
        }
        return squares
    }

    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
