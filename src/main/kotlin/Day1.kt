package sschr15.aocsolutions

import sschr15.aocsolutions.util.*

/**
 * AOC 2026 [Day 1](https://adventofcode.com/2026/day/1)
 * Challenge: this is like the 50th time the elves have lost track of inventory. are they alright?
 */
object Day1 : Challenge {
    override fun solve() = challenge(2026, 1) {
//        test()

        part1 {
            inputLines.ints().counts().entries.sortedByDescending { it.value }.take(3).map { it.key }.mul()
        }
        part2 {
            inputLines.ints().counts().entries.sortedBy { it.value }.take(3).map { it.key }.mul()
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
