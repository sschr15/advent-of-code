package sschr15.aocsolutions

import org.jheaps.AddressableHeap
import org.jheaps.tree.FibonacciHeap
import sschr15.aocsolutions.util.*
import sschr15.aocsolutions.util.graphwrap.UnweightedGraph
import sschr15.aocsolutions.util.graphwrap.addAndConnectVertices
import sschr15.aocsolutions.util.graphwrap.copyFrom
import sschr15.aocsolutions.util.graphwrap.getNeighborsOf
import sschr15.aocsolutions.util.graphwrap.graphOf
import kotlin.math.absoluteValue
import kotlin.to

/**
 * AOC 2026 [Day 6](https://adventofcode.com/2026/day/6)
 * Challenge: 
 */
object Day6 : Challenge {
    override fun solve() = challenge(2026, 6) {
//        test()

        typealias LightId = Int

        val graph: UnweightedGraph<LightId>
        part1 {
            graph = graphOf()
            for ([start, endString] in inputLines.map { it.split("-") }) {
                val start = start.toInt()
                val end = listOf(endString).csv().single().ints()
                end.forEach { graph.addAndConnectVertices(start, it) }
            }
//            Path("day6.dot").writeText(graph.toDot { "$it" })

            check(graph.vertexSet().all { graph.edgesOf(it).size in 2..4 })
            check(graph.vertexSet().count { graph.edgesOf(it).size == 2 } == 4)
            val graph = graphOf<LightId>().also { it.copyFrom(graph) }

            while (graph.vertexSet().size > 1) {
                val allToRemove = graph.vertexSet().filter { graph.edgesOf(it).size <= 2 }.toSet()
                graph.removeAllVertices(allToRemove)
            }
            graph.vertexSet().single()
        }
        part2 {
            // my p2 solution failed miserably, let's make the whole grid!
            val baseGrid = Grid(5000, 5000, -1)
            val start = graph.vertexSet().first { graph.edgesOf(it).size == 2 }
            baseGrid[0, 0] = start
            val visited = mutableMapOf(start to Point.origin)

            var current = graph.getNeighborsOf(start).first()
            var currentPosition = Point(1, 0)
            var direction = Direction.East
            var maxSize by setOnce<Point>()
            while (current != start) {
                visited[current] = currentPosition
                baseGrid[currentPosition] = current
                if (graph.getNeighborsOf(current).size == 2) {
                    // corner
                    direction = direction.turnRight()
                    if (direction == Direction.West) {
                        maxSize = currentPosition
                    }
                }
                currentPosition += direction
                current = graph.getNeighborsOf(current).singleOrNull { it !in visited && graph.edgesOf(it).size <= 3 } ?: break
            }

            val width = maxSize.x + 1
            val height = maxSize.y + 1

            // (cleanup: recreate grid to real size)
            val grid = Grid(List(height) { y -> List(width) { x -> baseGrid[x, y] } })

            // outside completed, work inwards now
            typealias KnownNeighborCount = Int
            val heap = FibonacciHeap<KnownNeighborCount, LightId>(Comparator.reverseOrder())
            val entries = mutableMapOf<LightId, AddressableHeap.Handle<KnownNeighborCount, LightId>>()
            for (item in graph.vertexSet() - visited.keys) {
                val entry = heap.insert((graph.getNeighborsOf(item) intersect visited.keys).size, item)
                entries[item] = entry
            }

            while (!heap.isEmpty) {
                val next = heap.deleteMin().value
                entries.remove(next)
                val knownNeighbors = graph.getNeighborsOf(next).filter { it in visited }
                val knownNeighborPoints = knownNeighbors.mapNotNull(visited::get)
                val possiblyPossiblePoints = knownNeighborPoints.flatMapTo(mutableSetOf()) { it.neighbors() }
                val possiblePoints = possiblyPossiblePoints.filter { p -> knownNeighborPoints.all { p in it.neighbors() } }
                check(possiblePoints.size <= 2)
                val thePoint = possiblePoints.single { grid[it] == -1 }
                grid[thePoint] = next
                visited[next] = thePoint
                for (neighbor in graph.getNeighborsOf(next)) {
                    entries[neighbor]?.let { it.decreaseKey(it.key + 1) }
                }
            }

            // figure out which way the grid is compared to which way it's supposed to be
            val one = Point(47, 30)
            val two = Point(29, 59)

            @Suppress("DestructuringDeclaration") 
            (val xScale = x, val yScale = y) = run {
                val delta = visited[2]!! - visited[1]!!
                val expectedDelta = two - one
                Point(delta.x / expectedDelta.x, delta.y / expectedDelta.y)
            }
            check(xScale.absoluteValue == 1 && yScale.absoluteValue == 1)

            // solve the darn thing
            val (dx = x, dy = y) = visited[2026]!! - visited[1]!!
            val fixedDelta = Point(dx * xScale, dy * yScale)
            val (x, y) = one + fixedDelta
            "$x,$y"
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
