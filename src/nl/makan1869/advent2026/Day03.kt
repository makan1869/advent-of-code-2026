package nl.makan1869.advent2026

fun main() {
    fun squareEdges(input: List<String>): List<Pair<Int, Int>> {
        fun isTree(
            row: Int,
            col: Int,
        ) = input.getOrNull(row)?.getOrNull(col) == '#'

        val trees = input.flatMapIndexed { row, line -> line.indices.filter { line[it] == '#' }.map { row to it } }
        return trees.flatMap { (row, col) ->
            trees
                .map { (otherRow, otherCol) -> otherRow - row to otherCol - col }
                .filter { (a, b) -> a > 0 && b >= 0 && isTree(row - b, col + a) && isTree(row + a - b, col + b + a) }
        }
    }

    fun part1(input: List<String>): Int = squareEdges(input).count { (_, b) -> b == 0 }

    fun part2(input: List<String>): Int = squareEdges(input).size

    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
