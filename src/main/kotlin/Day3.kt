package sschr15.aocsolutions

import com.sschr15.chekt.SkipOverflowChecks
import sschr15.aocsolutions.util.*

class SpeedyGrid(val width: Int, val height: Int) {
    private val data = BooleanArray(width * height)
    operator fun get(x: Int, y: Int) = if (x in 0..<width) data[y * width + x] else throw IndexOutOfBoundsException("x is out of bounds")
    operator fun get(p: AbstractPoint) = get(p.x(), p.y())
    operator fun set(x: Int, y: Int, b: Boolean) = if (x in 0..<width) data[y * width + x] = b else throw IndexOutOfBoundsException("x is out of bounds")
    operator fun set(p: AbstractPoint, b: Boolean) = set(p.x(), p.y(), b)
    operator fun contains(p: AbstractPoint) = p.x() in 0..<width && p.y() in 0..<height
}

/**
 * AOC 2026 [Day 3](https://adventofcode.com/2026/day/3)
 * Challenge: those "afforestation" protocols sure love having squares for trees
 */
object Day3 : Challenge {
    override fun solve() = challenge(2026, 3) {
//        test()

        val grid: SpeedyGrid
        val trees: Array<Point>

        part1 {
            val baseGrid = inputLines.toGrid()
            trees = baseGrid.pointsMatching { it == '#' }.toTypedArray()
            grid = SpeedyGrid(baseGrid.width, baseGrid.height)
            for (p in trees) grid[p] = true
            trees.sumOf { [x1, y1] ->
                ((x1 + 1)..<grid.width).count { x2 ->
                    if (!grid[x2, y1]) return@count false
                    val y2 = y1 + x2 - x1
                    if (y2 >= grid.height) return@count false
                    if (!grid[x1, y2]) return@count false
                    grid[x2, y2]
                }
            }
        }

        part2 @SkipOverflowChecks {
            trees.asIterable().sumOfIndexed { i, p1 ->
                ((i + 1)..<trees.size).count {
                    val p2 = trees[it]
                    (val dx = x, val dy = y) = p2 - p1
                    if (dx <= 0) return@count false
                    val otherOffset = Point(-dy, dx)
                    val p3 = p1 + otherOffset
                    if (p3 !in grid || !grid[p3]) return@count false
                    val p4 = p2 + otherOffset
                    p4 in grid && grid[p4]
//                    p3 in trees && p4 in trees
                }
            }
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
