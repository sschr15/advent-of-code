package sschr15.aocsolutions

import sschr15.aocsolutions.util.*
import sschr15.aocsolutions.util.graphwrap.addAndConnectVertices
import sschr15.aocsolutions.util.graphwrap.graphOf
import sschr15.aocsolutions.util.graphwrap.manyToMany

/**
 * AOC 2026 [Day 10](https://adventofcode.com/2026/day/10)
 * Challenge: these robots are too disturbing to the fabric of spacetime. let's put them in faraday cages!
 */
object Day10 : Challenge {
    override fun solve() = challenge(2026, 10) {
//        test()
        splitBy("\n\n")

        val botToGoalPairs = mutableListOf<Map<Point, Point>>()
        part1 {
            inputLines.multiplyBy { input ->
                val grid = input.lines().chars().toGrid()
                val graph = graphOf<Point>()
                val goals = mutableListOf<Point>()
                val bots = mutableListOf<Point>()
                for ([point, c] in grid.toPointMap()) {
                    if (c == '#') continue
                    point.neighborsIn(grid).filter { grid[it] != '#' }
                        .forEach { graph.getEdge(point, it) ?: graph.addAndConnectVertices(point, it) }
                    when (c) {
                        'S' -> goals.add(point)
                        '@' -> bots.add(point)
                    }
                }
//                println(graph.toDot { "$it: ${grid[it]}" })

                val paths = graph.manyToMany().getManyToManyPaths(bots.toSet(), goals.toSet())
                val pairs = mutableMapOf<Point, Point>()
                botToGoalPairs.add(pairs)
                bots.sumOf { bot ->
                    goals.mapNotNull { goal ->
                        val length = paths.getPath(bot, goal)?.length ?: return@mapNotNull null
                        pairs[bot] = goal
                        length
                    }.min().toLong()
                }
            }
        }
        part2 {
            inputLines.zip(botToGoalPairs).mapIndexedParallel { i, [input, botsToGoals] ->
                val grid = input.lines().chars().toGrid()

                fun Point.maybeUp() = if (up() in grid && grid[up()] != '#') up() else this
                fun Point.maybeDown() = if (down() in grid && grid[down()] != '#') down() else this
                fun Point.maybeLeft() = if (left() in grid && grid[left()] != '#') left() else this
                fun Point.maybeRight() = if (right() in grid && grid[right()] != '#') right() else this

                val dijkstras = botsToGoals.values.associateWith { goal ->
                    dijkstra(goal, { grid.getNeighbors(it).filterValues { c -> c != '#' }.keys }, { 1 })
                }
                aStar(
                    botsToGoals.keys.toList(),
                    botsToGoals.values.toList(),
                    getNeighbors = { bots ->
                        listOf(
                            bots.map { it.maybeUp() },
                            bots.map { it.maybeDown() },
                            bots.map { it.maybeLeft() },
                            bots.map { it.maybeRight() },
                        )
                    },
                    getCost = { _, _, -> 1 },
                    getHeuristic = { bots, goals ->
                        bots.zip(goals).maxOf { [bot, goal] -> dijkstras[goal]!![bot]!! }.toLong()
                    }
                )?.second?.minus(1L)?.also { println("$i: $it") } ?: error("oh no")
            }.mul()
        }
    }

    @JvmStatic
    fun main(args: Array<String>) = println(solve())
}
