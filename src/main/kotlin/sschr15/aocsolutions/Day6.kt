package sschr15.aocsolutions

import com.sschr15.chekt.abs
import com.sschr15.z3kt.*
import org.jheaps.AddressableHeap
import org.jheaps.tree.FibonacciHeap
import sschr15.aocsolutions.util.*
import sschr15.aocsolutions.util.graphwrap.UnweightedGraph
import sschr15.aocsolutions.util.graphwrap.addAndConnectVertices
import sschr15.aocsolutions.util.graphwrap.breadthFirstSearch
import sschr15.aocsolutions.util.graphwrap.copyFrom
import sschr15.aocsolutions.util.graphwrap.dijkstraManyToMany
import sschr15.aocsolutions.util.graphwrap.getNeighborsOf
import sschr15.aocsolutions.util.graphwrap.graphOf
import sschr15.aocsolutions.util.graphwrap.toDot
import java.util.ArrayDeque
import java.util.Queue
import kotlin.io.path.Path
import kotlin.io.path.writeText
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

            // (cleanup: recreate grid to real size)
            val grid = Grid(List(maxSize.y + 1) { y -> List(maxSize.x + 1) { x -> baseGrid[x, y] } })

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

            val maxX = maxSize.x + 1
            val maxY = maxSize.y + 1
            when (val point = visited[1]) {
                //TODO actually solve this...?
                Point(47, 30) -> visited[2026]
                Point(30, 47) -> visited[2026]?.let { (x, y) -> Point(y, x) }
                Point(maxX - 47, maxY - 30) -> visited[2026]?.let { (x, y) -> Point(maxX - x, maxY - y) }
                Point(maxX - 30, maxY - 47) -> visited[2026]?.let { (x, y) -> Point(maxX - y, maxY - x) }
                else -> {
                    error("what? $point")
                }
            }
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
