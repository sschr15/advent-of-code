package sschr15.aocsolutions

import sschr15.aocsolutions.util.*

/**
 * AOC 2026 [Day 3](https://adventofcode.com/2026/day/3)
 * Challenge: TODO
 */
object Day3 : Challenge {
    override fun solve() = challenge(2026, 3) {
//        test()

        val grid: Grid<Char>
        val trees: Set<Point>

        part1 {
            grid = inputLines.toGrid()
            trees = grid.toPointMap().filterValues { it == '#' }.keys
            trees.sumOf { [x1, y1] ->
                (x1..<grid.width).count { x2 ->
                    if (x2 == x1) return@count false
                    if (grid[x2, y1] != '#') return@count false
                    val y2 = y1 + x2 - x1
                    if (y2 >= grid.height) return@count false
                    if (grid[x1, y2] != '#') return@count false
                    grid[x2, y2] == '#'
                }
            }
        }
        part2 {
            buildSet {
                for (p1 in trees) {
                    val [x1, y1] = p1
                    for (x2 in 0..<grid.width) {
                        for (y2 in 0..<grid.height) {
                            if (x1 == x2 && y1 == y2) continue
                            val p2 = Point(x2, y2)
                            if (grid[p2] != '#') continue
                            val offset = p2 - p1
                            val inverseOffset = Point(offset.y, -offset.x)
                            val p3 = p1 + inverseOffset
                            val p4 = p2 + inverseOffset
                            if (p3 !in grid || p4 !in grid) continue
                            if (grid[p3] == '#' && grid[p4] == '#') {
                                add(setOf(p1, p2, p3, p4))
                            }
                        }
                    }
                }
            }.size
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
