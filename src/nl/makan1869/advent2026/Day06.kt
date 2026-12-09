package nl.makan1869.advent2026

fun main() {
    val cornerWires = 2
    val anchors = mapOf("1" to (47 to 30), "2" to (29 to 59), "3" to (56 to 35))
    val lightToPlace = "2026"

    fun wires(input: List<String>): Map<String, Set<String>> =
        input
            .flatMap { line ->
                val (light, others) = line.split("-")
                others.split(",").flatMap { listOf(light to it, it to light) }
            }.groupBy({ it.first }, { it.second })
            .mapValues { it.value.toSet() }

    fun Map<String, Set<String>>.distancesFrom(light: String) = bfsDistances(light, ::getValue)

    fun part1(input: List<String>): String {
        val wires = wires(input)
        return wires.keys.minBy { wires.distancesFrom(it).values.max() }
    }

    val orientations =
        listOf(1, -1).flatMap { sx ->
            listOf(1, -1).flatMap { sy ->
                listOf<(Position) -> Position>(
                    { (row, col) -> sx * row to sy * col },
                    { (row, col) -> sx * col to sy * row },
                )
            }
        }

    fun part2(
        input: List<String>,
        light: String,
    ): Position {
        val wires = wires(input)

        val corners = wires.filterValues { it.size == cornerWires }.keys
        val fromFirst = wires.distancesFrom(corners.first())
        val side = fromFirst.values.max() / 2
        val fromSecond = wires.distancesFrom(corners.first { fromFirst.getValue(it) == side })

        fun gridPosition(id: String): Position {
            val (a, b) = fromFirst.getValue(id) to fromSecond.getValue(id)
            return (a + b - side) / 2 to (a - b + side) / 2
        }

        val (anchor, target) = anchors.entries.first()
        return orientations.firstNotNullOf { orient ->
            fun place(id: String) = orient(gridPosition(id)) - orient(gridPosition(anchor)) + target
            place(light).takeIf { anchors.all { (id, at) -> place(id) == at } }
        }
    }

    val input = readInput("Day06")
    part1(input).println()
    part2(input, lightToPlace).println()
}
