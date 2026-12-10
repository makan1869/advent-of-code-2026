package nl.makan1869.advent2026

fun main() {
    fun Map<Position, Char>.positionsOf(tile: Char) = filterValues { it == tile }.keys

    fun Map<Position, Char>.isOpen(position: Position) = getOrDefault(position, '#') != '#'

    fun Map<Position, Char>.openNeighbours(position: Position) = moves.values.map { position + it }.filter { isOpen(it) }

    fun fewestSeparately(region: List<String>): Int {
        val tiles = region.toGrid()
        val shelters = tiles.positionsOf('S').toList()

        val distances =
            tiles.positionsOf('@').map { robot ->
                val steps = bfsDistances(robot, tiles::openNeighbours)
                shelters.mapIndexedNotNull { shelter, position -> steps[position]?.let { shelter to it } }
            }

        return distances
            .fold(mapOf(0 to 0)) { cheapest, options ->
                buildMap {
                    for ((taken, total) in cheapest) {
                        for ((shelter, steps) in options.filter { (shelter, _) -> taken and (1 shl shelter) == 0 }) {
                            merge(taken or (1 shl shelter), total + steps) { a, b -> minOf(a, b) }
                        }
                    }
                }
            }.values
            .min()
    }

    fun fewestBroadcast(region: List<String>): Int {
        val tiles = region.toGrid()
        val shelters = tiles.positionsOf('S')
        val toNearestShelter =
            shelters
                .flatMap { bfsDistances(it, tiles::openNeighbours).entries }
                .groupBy({ it.key }, { it.value })
                .mapValues { it.value.min() }

        fun broadcast(
            robots: Set<Position>,
            move: Position,
        ) = robots
            .sortedByDescending { it.first * move.first + it.second * move.second }
            .fold(robots) { current, robot ->
                val target = robot + move
                if (tiles.isOpen(target) && target !in current) current - robot + target else current
            }

        return aStar(
            start = tiles.positionsOf('@'),
            estimate = { robots -> robots.maxOf { toNearestShelter.getValue(it) } },
            isGoal = shelters::containsAll,
            next = { robots -> moves.values.map { broadcast(robots, it) } },
        )
    }

    fun product(
        input: List<String>,
        fewest: (List<String>) -> Int,
    ): Long = input.paragraphs().map { fewest(it).toLong() }.reduce(Long::times)

    fun part1(input: List<String>) = product(input, ::fewestSeparately)

    fun part2(input: List<String>) = product(input, ::fewestBroadcast)

    val input = readInput("Day10")
    part1(input).println()
    part2(input).println()
}
