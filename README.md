# advent-of-code-2026

My solutions for [Advent of Code 2026](https://adventofcode.com/2026), written in Kotlin.

Based on the [Advent of Code Kotlin Template](https://github.com/kotlin-hands-on/advent-of-code-kotlin-template)
by kotlin-hands-on.

## Running

Requires a JDK (the project is developed on JDK 25). The Gradle wrapper downloads Gradle itself.

1. Put your puzzle input in `src/DayXX.txt` and the example input in `src/DayXX_test.txt`
   (for example `src/Day01.txt`). These files are git-ignored.
2. Run a day:
   - **IntelliJ IDEA:** open the project and click the gutter icon next to `fun main()` in
     `src/nl/makan1869/advent2026/DayXX.kt`.
   - **Command line:** compile with `./gradlew compileKotlin`, then run the day's main class, e.g.
     `java -cp build/classes/kotlin/main:<kotlin-stdlib.jar> nl.makan1869.advent2026.Day01Kt`.

Sources live in `src/nl/makan1869/advent2026/`; shared helpers such as `readInput` are in `Utils.kt`.
