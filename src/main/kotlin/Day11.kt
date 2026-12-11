package sschr15.aocsolutions

import com.sschr15.chekt.SkipOverflowChecks
import sschr15.aocsolutions.util.*
import java.util.SortedMap
import java.util.TreeSet
import kotlin.collections.fold

/**
 * AOC 2026 [Day 11](https://adventofcode.com/2026/day/11)
 * Challenge: 
 */
object Day11 : Challenge {
    override fun solve() = challenge(2026, 11) {
//        test()

        part1 {
            // VM DAY!
            inputLines.fold(2026L) { acc, line ->
                val condition = if ("if" in line) line.substringAfter(" if ") else null
                val [_, _, a, _, b] = line.substring(0..<line.length - (condition?.length ?: 0)).split(" ")
                val number = if (a == "acc") b.toLong() else a.toLong()
                val result = if (a == "acc") acc + number else number - acc
                if (condition != null) {
                    val [_, gtlt, value] = condition.split(" ")
                    val allowed = if (gtlt == "<") acc < value.toLong() else acc > value.toLong()
                    if (allowed) result else acc
                } else result
            }
        }
        part2 {
            inputLines.foldRight(listOf(2026L..2026L)) { line, ranges ->
                val [condition, breakpoint] = if (" if " in line) {
                    line.split(' ').asReversed()[1].single() to line.substringAfterLast(' ').toLong()
                } else null to 0L
//                val [_, _, a, _, b] = line.substring(0..<line.length - (condition?.length ?: 0)).split(" ")
                val [_, _, a, _, b, _] = (line + "").split(" ", limit = 6)
                val number = if (a == "acc") b.toLong() else a.toLong()
                val scale = if (a == "acc") 1 else -1

                ranges.flatMap { (first, last) ->
                    val a = (first - number) * scale
                    val b = (last - number) * scale
                    val [min, max] = minmax(a, b)

                    var range1: LongRange? = null
                    var range2: LongRange? = null
                    when (condition) {
                        '<' -> {
                            if (max < breakpoint) range1 = min..max
                            else if (min < breakpoint) range1 = min..<breakpoint

                            if (breakpoint <= first) range2 = first..last
                            else if (breakpoint <= last) range2 = breakpoint..last
                        }
                        '>' -> {
                            if (min > breakpoint) range1 = min..max
                            else if (max > breakpoint) range1 = (breakpoint + 1)..max

                            if (breakpoint >= last) range2 = first..last
                            else if (breakpoint >= first) range2 = first..breakpoint
                        }
                        null -> range1 = min..max
                        else -> error("unexpected $condition")
                    }
                    listOfNotNull(range1, range2).takeIf { it.size == 1 }?.let { return@flatMap it }
                    if (range1 == null && range2 == null) return@flatMap []
                    range1!!
                    range2!!

                    if (range1.first > range2.last + 1 || range2.first > range1.last + 1) {
                        [range1, range2]
                    } else {
                        val newMin = minOf(range1.first, range2.first)
                        val newMax = maxOf(range1.last, range2.last)
                        [newMin..newMax]
                    }
                }
            }.sumOf { it.range }
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
