package nl.makan1869.advent2026

import java.math.BigInteger
import java.security.MessageDigest
import java.util.PriorityQueue
import kotlin.io.path.Path
import kotlin.io.path.readText
import kotlin.math.sqrt

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = Path("src/$name.txt").readText().trim().lines()

/**
 * Converts string to md5 hash.
 */
fun String.md5() =
    BigInteger(1, MessageDigest.getInstance("MD5").digest(toByteArray()))
        .toString(16)
        .padStart(32, '0')

/**
 * The cleaner shorthand for printing output.
 */
fun Any?.println() = println(this)

/**
 * Breadth-first search: the nodes first reached after 0, 1, 2, ... steps, ending once a step reaches nothing new.
 * The sequence keeps track of what it has seen, so it can only be iterated once.
 */
fun <T> bfsLayers(
    start: T,
    next: (T) -> Iterable<T>,
): Sequence<Set<T>> {
    val seen = mutableSetOf(start)
    return generateSequence(setOf(start)) { layer -> layer.flatMap(next).filterTo(mutableSetOf(), seen::add).ifEmpty { null } }
}

/**
 * The number of steps it takes to reach each node from [start].
 */
fun <T> bfsDistances(
    start: T,
    next: (T) -> Iterable<T>,
): Map<T, Int> = bfsLayers(start, next).flatMapIndexed { distance, layer -> layer.map { it to distance } }.toMap()

typealias Position = Pair<Int, Int>

/**
 * Reads a position written as "x,y".
 */
fun String.toPosition(): Position = substringBefore(",").toInt() to substringAfter(",").toInt()

operator fun Position.plus(other: Position) = first + other.first to second + other.second

operator fun Position.minus(other: Position) = first - other.first to second - other.second

/**
 * The sum 1 + 2 + ... + [n].
 */
fun triangular(n: Long) = n * (n + 1) / 2

/**
 * The smallest n for which [triangular] is at least [total].
 */
fun triangularRoot(total: Long): Long =
    generateSequence(((sqrt(8.0 * total + 1) - 1) / 2).toLong()) { it + 1 }.first { triangular(it) >= total }

/**
 * Groups the nodes that are connected through [neighbours], mapping each node to a representative of its group.
 */
fun <T> connectedComponents(neighbours: Map<T, List<T>>): Map<T, T> {
    val representative = mutableMapOf<T, T>()
    for (node in neighbours.keys) {
        if (node !in representative) {
            bfsLayers(node) { neighbours.getValue(it) }.flatten().forEach { representative[it] = node }
        }
    }
    return representative
}

/**
 * Applies [step] to [start], and to each result, until a step no longer changes anything.
 */
fun <T> fixedPoint(
    start: T,
    step: (T) -> T,
): T = generateSequence(start) { step(it).takeIf { next -> next != it } }.last()

/**
 * The four steps on a grid of rows and columns, by compass direction.
 */
val moves = mapOf('N' to (-1 to 0), 'S' to (1 to 0), 'E' to (0 to 1), 'W' to (0 to -1))

/**
 * Splits lines into the groups that are separated by blank lines.
 */
fun List<String>.paragraphs(): List<List<String>> = joinToString("\n").split("\n\n").map { it.lines() }

/**
 * Maps each position of a grid of lines, as (row, column), to the character there.
 */
fun List<String>.toGrid(): Map<Position, Char> =
    flatMapIndexed { row, line -> line.mapIndexed { col, tile -> (row to col) to tile } }.toMap()

/**
 * A* search: the fewest steps from [start] to a state that satisfies [isGoal], where every step costs 1.
 * [estimate] must never be more than the real number of steps left, and may drop by at most 1 per step.
 * The implementation is toned down version of the explanation made https://medium.com/@ys.yogendra22/a-search-algorithm-explained-with-kotlin-graph-3b4c3c556f80
 */
fun <T> aStar(
    start: T,
    estimate: (T) -> Int,
    isGoal: (T) -> Boolean,
    next: (T) -> Iterable<T>,
): Int {
    val fewest = mutableMapOf(start to 0)
    val queue = PriorityQueue(compareBy<Triple<Int, Int, T>> { it.first })
    queue.add(Triple(estimate(start), 0, start))
    while (queue.isNotEmpty()) {
        val (_, steps, state) = queue.poll()
        if (steps > fewest.getValue(state)) continue
        if (isGoal(state)) return steps
        for (neighbour in next(state)) {
            if (steps + 1 < (fewest[neighbour] ?: Int.MAX_VALUE)) {
                fewest[neighbour] = steps + 1
                queue.add(Triple(steps + 1 + estimate(neighbour), steps + 1, neighbour))
            }
        }
    }
    error("The goal can't be reached")
}

/**
 * The numbers that are in both ranges, as a range that is empty when there are none.
 */
infix fun LongRange.overlap(other: LongRange) = maxOf(first, other.first)..minOf(last, other.last)

/**
 * The compass direction that faces the other way.
 */
val opposite = mapOf('N' to 'S', 'S' to 'N', 'E' to 'W', 'W' to 'E')

/**
 * The positions in a grid that hold [tile].
 */
fun Map<Position, Char>.positionsOf(tile: Char) = filterValues { it == tile }.keys

/**
 * Whether a position is in the grid and not a wall (#).
 */
fun Map<Position, Char>.isOpen(position: Position) = getOrDefault(position, '#') != '#'

/**
 * The positions next to [position] that are open.
 */
fun Map<Position, Char>.openNeighbours(position: Position) = moves.values.map { position + it }.filter { isOpen(it) }

/**
 * Dijkstra's algorithm: the lowest cost of reaching each node, starting from [sources] with their given costs.
 * [next] gives the nodes that can be reached from a node, with the cost of each step.
 */
fun <T> dijkstra(
    sources: Map<T, Long>,
    next: (T) -> Map<T, Long>,
): Map<T, Long> {
    val cheapest = sources.toMutableMap()
    val queue = PriorityQueue(compareBy<Pair<Long, T>> { it.first })
    sources.forEach { (node, cost) -> queue.add(cost to node) }
    while (queue.isNotEmpty()) {
        val (cost, node) = queue.poll()
        if (cost > cheapest.getValue(node)) continue
        for ((neighbour, step) in next(node)) {
            if (cost + step < (cheapest[neighbour] ?: Long.MAX_VALUE)) {
                cheapest[neighbour] = cost + step
                queue.add(cost + step to neighbour)
            }
        }
    }
    return cheapest
}
