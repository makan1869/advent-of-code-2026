package nl.makan1869.advent2026

import java.math.BigInteger
import java.security.MessageDigest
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
