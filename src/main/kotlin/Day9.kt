package sschr15.aocsolutions

import sschr15.aocsolutions.util.*
import sschr15.aocsolutions.util.Direction.East
import sschr15.aocsolutions.util.Direction.North
import sschr15.aocsolutions.util.Direction.South
import sschr15.aocsolutions.util.Direction.West
import sschr15.aocsolutions.util.graphwrap.UnweightedGraph
import sschr15.aocsolutions.util.graphwrap.addAndConnectVertices
import sschr15.aocsolutions.util.graphwrap.getNeighborListOf
import sschr15.aocsolutions.util.graphwrap.graphOf
import sschr15.aocsolutions.util.graphwrap.oppositeOf
import sschr15.aocsolutions.util.graphwrap.toDot
import java.util.LinkedList
import kotlin.io.path.Path
import kotlin.io.path.writeText

/**
 * AOC 2026 [Day 9](https://adventofcode.com/2026/day/9)
 * Challenge: that's one strange circuit board
 */
object Day9 : Challenge {
    override fun solve() = challenge(2026, 9) {
//        test()

        val grid: Grid<Char>
        part1 {
            grid = inputLines.chars().toGrid()
            val _ = partialResolve(grid)

//            println(grid)
            cost(grid)
        }
        part2 {
            var graph = gridToGraph(grid)

//            Path("Day9.dot").writeText(graph.toDot { "$it: ${grid[it]}" })

            val points = grid.toPointMap().keys
            var unknowns = grid.pointsMatching { it == '.' }.toMutableSet()
            while (unknowns.isNotEmpty()) {
                val point = points.random()
                if (grid[point] == '.' || grid[point] == '#') continue

                // point is known, walk until unknown
                var [left, right] = graph.getNeighborListOf(point)
                val path = LinkedList(listOf(point))
                while (grid[left] != '.') {
                    val edge = graph.edgesOf(left).single { graph.oppositeOf(left, it) != path.first() }
                    path.addFirst(left)
                    left = graph.oppositeOf(left, edge)
                }
                while (grid[right] != '.') {
                    val edge = graph.edgesOf(right).single { graph.oppositeOf(right, it) != path.last() }
                    path.addLast(right)
                    right = graph.oppositeOf(right, edge)
                }
                if (graph.containsEdge(left, right)) {
                    graph.removeEdge(left, right)

                    if (updatePoint(graph, left, grid)) unknowns.remove(left)
                    if (updatePoint(graph, right, grid)) unknowns.remove(right)

                    val updated = partialResolve(grid)
                    if (updated) {
                        graph = gridToGraph(grid)
                        unknowns = graph.vertexSet().filter { graph.edgesOf(it).size > 2 }.toMutableSet()
                    }
                }

                unknowns.removeIf { grid[it] != '.' }
            }

//            println(grid)
            cost(grid)
        }
    }

    private fun updatePoint(
        graph: UnweightedGraph<Point>,
        point: Point,
        grid: Grid<Char>
    ): Boolean {
        val neighbors = graph.getNeighborListOf(point)
        if (neighbors.size == 2) {
            val [a, b] = neighbors.map { p -> Direction.entries.single { it.mod(point) == p } }.sorted()
            val replacement = when (a to b) {
                East to West -> '-'
                North to South -> '|'
                North to East -> 'L'
                North to West -> 'J'
                South to East -> 'F'
                South to West -> '7'
                else -> error("unexpected: $a $b")
            }
            grid[point] = replacement
            return true
        }

        return false
    }

    private fun gridToGraph(grid: Grid<Char>): UnweightedGraph<Point> {
        val graph = graphOf<Point>()
        for ([pt, c] in grid.toPointMap()) {
            when (c) {
                'F' -> {
                    graph.addAndConnectVertices(pt.down(), pt)
                    graph.addAndConnectVertices(pt, pt.right())
                }

                'J' -> {
                    graph.addAndConnectVertices(pt.up(), pt)
                    graph.addAndConnectVertices(pt, pt.left())
                }

                'L' -> {
                    graph.addAndConnectVertices(pt.up(), pt)
                    graph.addAndConnectVertices(pt, pt.right())
                }

                '7' -> {
                    graph.addAndConnectVertices(pt.down(), pt)
                    graph.addAndConnectVertices(pt, pt.left())
                }

                '-' -> {
                    graph.addAndConnectVertices(pt.left(), pt)
                    graph.addAndConnectVertices(pt, pt.right())
                }

                '|' -> {
                    graph.addAndConnectVertices(pt.up(), pt)
                    graph.addAndConnectVertices(pt, pt.down())
                }

                '.' -> {
                    fun Point.canGoUp() = up() in grid && grid[up()] !in "-LJ#"
                    fun Point.canGoDown() = down() in grid && grid[down()] !in "-F7#"
                    fun Point.canGoLeft() = left() in grid && grid[left()] !in "|J7#"
                    fun Point.canGoRight() = right() in grid && grid[right()] !in "|LF#"
                    if (pt.canGoUp()) graph.addAndConnectVertices(pt, pt.up())
                    if (pt.canGoDown()) graph.addAndConnectVertices(pt, pt.down())
                    if (pt.canGoLeft()) graph.addAndConnectVertices(pt, pt.left())
                    if (pt.canGoRight()) graph.addAndConnectVertices(pt, pt.right())
                }
            }
        }
        return graph
    }

    private fun partialResolve(grid: Grid<Char>): Boolean {
        fun Point.canGoUp() = up() in grid && grid[up()] !in "-LJ#"
        fun Point.canGoDown() = down() in grid && grid[down()] !in "-F7#"
        fun Point.canGoLeft() = left() in grid && grid[left()] !in "|J7#"
        fun Point.canGoRight() = right() in grid && grid[right()] !in "|LF#"

        var actuallyUpdated = false
        var updated: Boolean
        do {
            updated = false

            grid.pointsMatching { it == '.' }.forEach { pt ->
                fun set(char: Char) {
                    updated = true
                    actuallyUpdated = true
                    grid[pt] = char
                }

                val up = pt.canGoUp()
                val down = pt.canGoDown()
                val left = pt.canGoLeft()
                val right = pt.canGoRight()
                if (!up && !left) set('F')
                if (!up && !right) set('7')
                if (!down && !left) set('L')
                if (!down && !right) set('J')
                if (!up && !down) set('-')
                if (!left && !right) set('|')

                val cUp = up && grid[pt.up()] in "|F7"
                val cDown = down && grid[pt.down()] in "|JL"
                val cLeft = left && grid[pt.left()] in "-FL"
                val cRight = right && grid[pt.right()] in "-J7"

                if (cLeft && cRight) set('-')
                if (cUp && cDown) set('|')
                if (cLeft && cUp) set('J')
                if (cRight && cUp) set('L')
                if (cLeft && cDown) set('7')
                if (cRight && cDown) set('F')
            }
        } while (updated)
        return actuallyUpdated
    }

    private fun cost(grid: Grid<Char>): Long = grid.toPointMap().toList().sumOf { [pt, c] ->
        val factor = 1 + pt.y + pt.x * 1000L
        factor * when (c) {
            '.', '#' -> 0
            '|' -> 2
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> error(pt to c)
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
