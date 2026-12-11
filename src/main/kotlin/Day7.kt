package sschr15.aocsolutions

import com.microsoft.z3.*
import com.sschr15.z3kt.*
import sschr15.aocsolutions.util.*

/**
 * AOC 2026 [Day 7](https://adventofcode.com/2026/day/7)
 * Challenge: the elves, for "security reasons," don't know where they put their supplies
 */
object Day7 : Challenge {
    @Suppress("KotlinConstantConditions", "EQUALITY_NOT_APPLICABLE")
    override fun solve() = challenge(2026, 7) {
//        test()

        val p2: String
        part1 {
            // hooray i got to pull out the z3 solver!
            // not hooray it required reals which are notably not ints
            z3 {
                val positions = mapOf<String, Pair<RealExpr, RealExpr>>()
                    .default(add = true) { name -> real("x-$name") to real("y-$name") }

                val model = solve { 
                    for (line in inputLines) {
                        val name = line.substringBefore(' ')
                        val [x, y] = positions[name]
                        when {
                            " is at " in line -> {
                                val coords = line.substringAfterLast(' ').split(",").ints()
                                val [x2, y2] = coords
                                add(x == x2)
                                add(y == y2)
                            } 
                            " from " in line -> {
                                val [_, _, difference, _, target] = line.split(' ')
                                val [dx, dy] = difference.split(",").ints()
                                val [tx, ty] = positions[target]
                                add(x == tx + dx)
                                add(y == ty + dy)
                            }
                            " is between " in line -> {
                                val [_, _, _, targetA, _, targetB] = line.split(' ')
                                val [ax, ay] = positions[targetA]
                                val [bx, by] = positions[targetB]
                                add(x == (ax + bx) / 2)
                                add(y == (ay + by) / 2)
                            }
                        }
                    }
                } ?: error("unsat")

                run {
                    val [x, y] = positions["X"]
                    p2 = "${model[x]},${model[y]}"

                    println(positions.mapValues { (value) -> 
                        val [x, y] = value
                        "(${model[x]}, ${model[y]})"
                    })
                }

                val [x, y] = positions["SHOVEL"]
                "${model[x]},${model[y]}"
            }
        }
        part2 {
            // this is wrong for some reason
            p2
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
