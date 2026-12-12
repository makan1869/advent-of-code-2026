package nl.makan1869.advent2026

private typealias Block = Map<Char, Map<Char, Long>>

private typealias Node = Triple<Int, Int, Char>

fun main() {
    val expansions = 8
    val doorAs = mapOf('L' to 'W', 'R' to 'E')

    fun leaf(mundane: List<String>): Block {
        val tiles = mundane.toGrid()
        val open = tiles.positionsOf('.')
        val doors =
            mapOf(
                'N' to open.single { it.first == 0 },
                'E' to open.single { it.second == mundane.lastIndex },
                'S' to open.single { it.first == mundane.lastIndex },
                'W' to open.single { it.second == 0 },
            )
        val steps = doors.mapValues { (_, door) -> bfsDistances(door, tiles::openNeighbours) }
        return "NESWL".associateWith { from ->
            "NESWR"
                .mapNotNull { to ->
                    steps.getValue(doorAs.getOrDefault(from, from))[doors.getValue(doorAs.getOrDefault(to, to))]?.let { to to it.toLong() }
                }.toMap()
        }
    }

    fun combine(
        recursive: List<String>,
        children: Map<Char, Block>,
    ): Block {
        val size = recursive.size
        val middle = size / 2

        fun next(node: Node): Map<Node, Long> {
            val (row, col, port) = node
            val inside = children.getValue(recursive[row][col])[port].orEmpty().mapKeys { (to, _) -> Node(row, col, to) }
            val (dRow, dCol) = moves[port] ?: return inside
            val outside = Node(row + dRow, col + dCol, opposite.getValue(port))
            return if (outside.first in 0..<size && outside.second in 0..<size) inside + (outside to 1L) else inside
        }

        fun centre(port: Char) = moves.getValue(port).let { (dRow, dCol) -> Node(middle + middle * dRow, middle + middle * dCol, port) }

        fun sources(port: Char) = if (port == 'L') (0..<size).associate { Node(it, 0, 'L') to 0L } else mapOf(centre(port) to 0L)

        return "NESWL".associateWith { from ->
            val distances = dijkstra(sources(from), ::next)
            val right = distances.filterKeys { (_, col, port) -> col == size - 1 && port == 'R' }.values.minOrNull()
            "NESW".mapNotNull { to -> distances[centre(to)]?.let { to to it } }.toMap() + listOfNotNull(right?.let { 'R' to it })
        }
    }

    fun part1(input: List<String>): Long {
        val rooms =
            input
                .joinToString("\n")
                .split("Room \"")
                .drop(1)
                .associate { room ->
                    val lines = room.lines().drop(1).filter(String::isNotBlank)
                    room[0] to lines.chunked(lines.size / 2)
                }
        val leaves = rooms.mapValues { (_, room) -> leaf(room.last()) }
        return (0..expansions)
            .fold(leaves) { children, _ -> rooms.mapValues { (_, room) -> combine(room.first(), children) } }
            .getValue('T')
            .getValue('L')
            .getValue('R')
    }

    val input = readInput("Day12")
    part1(input).println()
}
