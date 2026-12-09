package nl.makan1869.advent2026

fun main() {
    val connections = mapOf('|' to "NS", '-' to "EW", 'F' to "SE", '7' to "SW", 'L' to "NE", 'J' to "NW")
    val printTimes = mapOf('|' to 2, '-' to 3, 'F' to 5, '7' to 7, 'L' to 11, 'J' to 13)
    val moves = mapOf('N' to (-1 to 0), 'S' to (1 to 0), 'E' to (0 to 1), 'W' to (0 to -1))
    val baseFactor = 1L
    val rowFactor = 1L
    val columnFactor = 1000L
    val opposite = mapOf('N' to 'S', 'S' to 'N', 'E' to 'W', 'W' to 'E')

    fun shapes(input: List<String>): Map<Position, Set<Char>> =
        input
            .flatMapIndexed { row, line ->
                line.mapIndexedNotNull { col, tile ->
                    when (tile) {
                        '#' -> null
                        '.' -> (row to col) to connections.keys
                        in connections.keys -> (row to col) to setOf(tile)
                        else -> error("Unknown tile: $tile")
                    }
                }
            }.toMap()

    fun refine(shapes: Map<Position, Set<Char>>): Map<Position, Set<Char>> =
        shapes.mapValues { (position, options) ->
            options.filterTo(mutableSetOf()) { shape ->
                moves.all { (direction, move) ->
                    val connects = direction in connections.getValue(shape)
                    val neighbour = shapes[position + move]
                    neighbour?.any { (opposite.getValue(direction) in connections.getValue(it)) == connects } ?: !connects
                }
            }
        }

    fun certainNeighbours(
        position: Position,
        options: Set<Char>,
    ): List<Position> =
        moves
            .filter { (direction, _) -> options.all { direction in connections.getValue(it) } }
            .values
            .map { position + it }

    fun breakLoops(shapes: Map<Position, Set<Char>>): Map<Position, Set<Char>> {
        val chain = connectedComponents(shapes.mapValues { (position, options) -> certainNeighbours(position, options) })
        val chainSizes = chain.values.groupingBy { it }.eachCount()
        return shapes.mapValues { (position, options) ->
            options.filterTo(mutableSetOf()) { shape ->
                val (a, b) = connections.getValue(shape).map { position + moves.getValue(it) }
                val loopSize = chainSizes.getValue(chain.getValue(a)) + if (chain[position] == chain[a]) 0 else 1
                options.size == 1 || chain[a] != chain[b] || loopSize == shapes.size
            }
        }
    }

    fun positionFactor(position: Position) = baseFactor + rowFactor * position.first + columnFactor * position.second

    fun printTime(shapes: Map<Position, Set<Char>>): Long =
        shapes
            .filterValues { it.size == 1 }
            .entries
            .sumOf { (position, options) -> printTimes.getValue(options.single()) * positionFactor(position) }

    fun part1(input: List<String>): Long = printTime(fixedPoint(shapes(input), ::refine))

    fun part2(input: List<String>): Long = printTime(fixedPoint(shapes(input)) { breakLoops(fixedPoint(it, ::refine)) })

    val input = readInput("Day09")
    part1(input).println()
    part2(input).println()
}
