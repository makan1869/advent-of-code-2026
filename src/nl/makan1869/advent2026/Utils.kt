package nl.makan1869.advent2026

import java.math.BigInteger
import java.security.MessageDigest
import kotlin.io.path.Path
import kotlin.io.path.readText

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = Path("src/$name.txt").readText().trim().lines()

/**
 * Converts string to md5 hash.
 */
fun String.md5() = BigInteger(1, MessageDigest.getInstance("MD5").digest(toByteArray()))
    .toString(16)
    .padStart(32, '0')

/**
 * The cleaner shorthand for printing output.
 */
fun Any?.println() = println(this)

/**
 * Counts how often each line occurs.
 */
fun List<String>.countsByFrequency(): List<Map.Entry<String, Int>> = groupingBy { it }.eachCount().entries.toList()

/**
 * Multiplies all the numbers together.
 */
fun Iterable<Long>.product(): Long = fold(1L) { product, number -> product * number }

/**
 * Returns the character at the given position of a grid of lines, or null when it is outside the grid.
 */
fun List<String>.charAtOrNull(row: Int, col: Int): Char? = getOrNull(row)?.getOrNull(col)

/**
 * Calls [action] with the position of every [char] in a grid of lines.
 */
inline fun List<String>.forEachPositionOf(char: Char, action: (row: Int, col: Int) -> Unit) {
    for ((row, line) in withIndex()) {
        for ((col, c) in line.withIndex()) {
            if (c == char) action(row, col)
        }
    }
}
