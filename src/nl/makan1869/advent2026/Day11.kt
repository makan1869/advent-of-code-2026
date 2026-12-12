package nl.makan1869.advent2026

private data class Instruction(
    val apply: (Long) -> Long,
    val undo: (LongRange) -> LongRange,
    val condition: LongRange,
)

fun main() {
    val item = 2026L
    val unbounded = Long.MIN_VALUE / 4..Long.MAX_VALUE / 4

    fun parse(line: String): Instruction {
        val instruction = line.substringBefore(" if ").removePrefix("acc = ")
        val condition = line.substringAfter(" if acc ", "")
        val runsFor =
            when {
                condition.isEmpty() -> unbounded
                condition.startsWith("<") -> unbounded.first..<condition.substring(2).toLong()
                else -> condition.substring(2).toLong() + 1..unbounded.last
            }
        return if (instruction.startsWith("acc + ")) {
            val x = instruction.removePrefix("acc + ").toLong()
            Instruction({ it + x }, { (it.first - x)..(it.last - x) }, runsFor)
        } else {
            val x = instruction.removeSuffix(" - acc").toLong()
            Instruction({ x - it }, { (x - it.last)..(x - it.first) }, runsFor)
        }
    }

    fun before(
        ranges: List<LongRange>,
        instruction: Instruction,
    ): List<LongRange> {
        val skipped = listOf(unbounded.first..<instruction.condition.first, instruction.condition.last + 1..unbounded.last)
        return ranges
            .flatMap { range -> listOf(instruction.undo(range) overlap instruction.condition) + skipped.map { range overlap it } }
            .filterNot { it.isEmpty() }
    }

    fun List<LongRange>.merged() =
        sortedBy { it.first }.fold(emptyList<LongRange>()) { merged, range ->
            val last = merged.lastOrNull()
            if (last != null && range.first <= last.last + 1) {
                merged.dropLast(1) + listOf(last.first..maxOf(last.last, range.last))
            } else {
                merged + listOf(range)
            }
        }

    fun part1(input: List<String>): Long =
        input.map(::parse).fold(item) { acc, instruction -> if (acc in instruction.condition) instruction.apply(acc) else acc }

    fun part2(input: List<String>): Long =
        input
            .map(::parse)
            .asReversed()
            .fold(listOf(item..item)) { ranges, instruction -> before(ranges, instruction).merged() }
            .sumOf { it.last - it.first + 1 }

    val input = readInput("Day11")
    part1(input).println()
    part2(input).println()
}
