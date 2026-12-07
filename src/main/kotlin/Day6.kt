package sschr15.aocsolutions

import org.jheaps.AddressableHeap
import org.jheaps.tree.FibonacciHeap
import sschr15.aocsolutions.util.*
import sschr15.aocsolutions.util.graphwrap.UnweightedGraph
import sschr15.aocsolutions.util.graphwrap.addAndConnectVertices
import sschr15.aocsolutions.util.graphwrap.copyFrom
import sschr15.aocsolutions.util.graphwrap.getNeighborsOf
import sschr15.aocsolutions.util.graphwrap.graphOf
import kotlin.to

/**
 * AOC 2026 [Day 6](https://adventofcode.com/2026/day/6)
 * Challenge: quite literally grid day, but without any grids needed. who knew the elves had the same cable management problems as the rest of us?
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
            val start = graph.vertexSet().first { graph.edgesOf(it).size == 2 }
            val visited = mutableMapOf(start to Point.origin)

            // walk the perimeter
            var current = graph.getNeighborsOf(start).first()
            var currentPosition = Point(1, 0)
            var direction = Direction.East
            var maxSize by setOnce<Point>()
            while (current != start) {
                visited[current] = currentPosition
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
                visited[next] = possiblePoints.single { it !in visited.values }
                for (neighbor in graph.getNeighborsOf(next)) {
                    entries[neighbor]?.let { it.decreaseKey(it.key + 1) }
                }
            }

            // figure out which way the grid is compared to which way it's supposed to be
            val one = Point(47, 30)
            val two = Point(29, 59)

            val transforms = listOf<(Point) -> Point>(
                { it },
                { (x, y) -> Point(x, -y) },
                { (x, y) -> Point(-x, y) },
                { (x, y) -> Point(-x, -y) },
                { (x, y) -> Point(y, x) },
                { (x, y) -> Point(y, -x) },
                { (x, y) -> Point(-y, x) },
                { (x, y) -> Point(-y, -x) },
            )
            val transform = transforms.single { it(visited[2]!! - visited[1]!!) == two - one }

            // all done!
            val (x, y) = transform(visited[2026]!! - visited[1]!!) + one
            "$x,$y"
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
