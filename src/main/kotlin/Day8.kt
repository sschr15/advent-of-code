package sschr15.aocsolutions

import sschr15.aocsolutions.util.*
import java.math.BigInteger

/**
 * AOC 2026 [Day 8](https://adventofcode.com/2026/day/8)
 * Challenge: pass the pass password word to the pass warden to pass the pass password word challenge
 */
object Day8 : Challenge {
    override fun solve() = challenge(2026, 8) {
//        test()

        val seed: String
        val baseGoal: IntRange
        part1 {
            val [seed, startS, lengthS] = inputLines.map { it.split(": ")[1] }.also { seed = it[0] }
            val start = startS.toInt()
            val length = lengthS.toInt()
            val end = start + length
            baseGoal = start..<end

            var current = seed
            var i = 0
            while (current.length < end) {
                val characters = current.drop(i++).take(i)
                current += characters.reversed()
            }
            current.substring((start - 1)..<(end - 1))
        }
        part2 {
            val offset = 100000000000000
            val newGoal = baseGoal + offset

            // this solve is from @PotatoPresident - I have absolutely no clue where the numbers come from
            fun valueFor(pos: Long): Char {
                var pos = pos
                while (pos > seed.length) {
                    val generatedPos = pos - seed.length
                    // magic number
                    val n = (BigInteger.valueOf(8 * generatedPos - 7).sqrt().toLong() + 1) / 2
                    val prev = (n - 1) * n / 2
                    val k = generatedPos - prev - 1
                    pos = (2 * n - 1) - k
                }
                return seed[pos.toInt() - 1]
            }

            newGoal.map(::valueFor).joinToString("")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
