package sschr15.aocsolutions

import sschr15.aocsolutions.util.*

/**
 * AOC 2026 [Day 4](https://adventofcode.com/2026/day/4)
 * Challenge: illegible barcodes are cool. why match exactly when it probably doesn't matter
 */
object Day4 : Challenge {
    override fun solve() = challenge(2026, 4) {
//        test()

        part1 {
            inputLines.sumOf { line ->
                val puzzle = line.toList()
                var size = puzzle.takeWhile { it != '?' }.size
                outer@ while (size < puzzle.size) {
                    repeat(size) { index ->
                        var char = puzzle[index]
                        for (i in index..<puzzle.size step size) {
                            val c = puzzle[i]
                            if (c == '?') continue
                            if (char == '?') char = c
                            if (c != char) {
                                size++
                                continue@outer
                            }
                        }
                    }
                    break@outer
                }
                size
            }
        }
        part2 {
            val puzzle = inputLines.chars().flatten()
            var size = puzzle.takeWhile { it != '?' }.size
            outer@ while (size < puzzle.size) {
                repeat(size) { index ->
                    var char = puzzle[index]
                    for (i in index..<puzzle.size step size) {
                        val c = puzzle[i]
                        if (c == '?') continue
                        if (char == '?') char = c
                        if (c != char) {
                            size++
                            continue@outer
                        }
                    }
                }
                break@outer
            }
            size
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
