package sschr15.aocsolutions

import com.sschr15.chekt.Memoize
import sschr15.aocsolutions.util.*
import java.util.EnumMap
import java.util.PriorityQueue

const val ARBITRARILY_LARGE = Long.MAX_VALUE / 4

/**
 * AOC 2026 [Day 12](https://adventofcode.com/2026/day/12)
 * Challenge: 
 */
object Day12 : Challenge {
    override fun solve() = challenge(2026, 12) {
//        test()
        splitBy("\n\n\n")

        part1 {
            val mundane = mutableMapOf<Char, Grid<Char>>()
            val recursive = mutableMapOf<Char, Grid<Char>>()

            for (roomSet in inputLines) {
                val [title, recursiveRoom, mundaneRoom] = roomSet.split("\n\n")
                val char = title.substringAfter('"').first()
                val mundaneGrid = mundaneRoom.lines().chars().toGrid()
                val recursiveGrid = recursiveRoom.lines().chars().toGrid()
                mundane[char] = mundaneGrid
                recursive[char] = recursiveGrid
            }

            val (width, height) = mundane.values.first()
            val halfWidth = width / 2
            val halfHeight = height / 2

            val directionsToPoints = EnumMap(mapOf(
                Direction.West to Point(0, halfHeight),
                Direction.East to Point(width - 1, halfHeight),
                Direction.North to Point(halfWidth, 0),
                Direction.South to Point(halfWidth, height - 1)
            ))

            var findCost by setOnce<(Char, Direction, Direction, Int) -> Long>()

            @Memoize
            fun mundaneCost(grid: Char, `in`: Direction, out: Direction): Long {
                require(`in` != out)
                val grid = mundane[grid]!!
                return grid.aStar(directionsToPoints[`in`]!!, directionsToPoints[out]!!, { _, _ -> 1 }, { grid[it] != '#' })?.size?.minus(1L) ?: ARBITRARILY_LARGE
            }

            @Memoize
            fun recursiveCost(grid: Char, `in`: Direction, out: Direction, depth: Int): Long {
                data class Node(val point: Point, val facing: Direction, val cost: Long, val heuristic: Long)

                val source = directionsToPoints[`in`]!!
                val target = directionsToPoints[out]!!
                val grid = recursive[grid]!!

                val queue = PriorityQueue<Node>(compareBy { (cost, heuristic) -> cost + heuristic })

                val distances = mutableMapOf<Pair<Point, Direction>, Long>().default(ARBITRARILY_LARGE)
                var bestKnownCost = ARBITRARILY_LARGE

                queue.add(Node(source, `in`.turnAround(), 0, 0))
                distances[source to `in`.turnAround()] = 0

                while (queue.isNotEmpty()) {
                    val (point, facing, cost, heuristic) = queue.poll()
                    if (cost + heuristic >= bestKnownCost) continue
                    if (point == target) {
                        bestKnownCost = minOf(bestKnownCost, cost + findCost(grid[point], facing.turnAround(), out, depth - 1))
                    }

                    for (neighbor in point.neighborsIn(grid)) {
                        val direction = Direction.entries.single { it.mod(point) == neighbor }
                        if (direction == facing.turnAround()) continue

                        val cost = cost + findCost(grid[point], facing.turnAround(), direction, depth - 1) + 1
                        if (cost >= distances[neighbor to direction]) continue

                        distances[neighbor to direction] = cost
                        queue.add(Node(neighbor, direction, cost, when (out) {
                            North -> neighbor.y
                            South -> height - 1 - neighbor.y
                            West -> neighbor.x
                            East -> width - 1 - neighbor.x
                        }.toLong()))
                    }
                }

                return bestKnownCost
            }

            findCost = { grid: Char, `in`: Direction, out: Direction, depth: Int ->
                if (depth == 0) mundaneCost(grid, `in`, out) else recursiveCost(grid, `in`, out, depth)
            }

            if (_test) {
                check(findCost('T', Direction.West, Direction.East, 1) == 40L)
                check(findCost('T', Direction.West, Direction.East, 9) == 19472200L)
            }

            findCost('T', Direction.West, Direction.East, 9).also { check(it != ARBITRARILY_LARGE) }
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
