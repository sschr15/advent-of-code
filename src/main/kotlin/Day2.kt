package sschr15.aocsolutions

import sschr15.aocsolutions.util.*

/**
 * AOC 2026 [Day 2](https://adventofcode.com/2026/day/2)
 * Challenge: this farm sure likes its rainbow. the robot doesn't care though.
 */
object Day2 : Challenge {
    override fun solve() = challenge(2026, 2) {
//        test()
        splitBy(null)

        part1 {
            ("r" + inputLines.single()).map("roygbv"::indexOf).zipWithNext().sumOf { [a, b] -> (b - a mod 6).takeIf { it != 0 } ?: 6 }
        }
        part2 {
            val betterInput = inputLines.single().toList().sortedByDescending("oygbvr"::indexOf)
            (['r'] + betterInput).map("roygbv"::indexOf)
                .zipWithNext().sumOf { [a, b] -> (b - a mod 6).takeIf { it != 0 } ?: 6 }
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
