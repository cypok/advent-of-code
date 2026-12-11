package year2026

import utils.*
import java.util.PriorityQueue

// Task description:
//   https://adventofcode.com/2026/day/10

fun main() = runAoc {
    example {
        answer1(28 * 36 * 48)
        answer2(21 * 16 * 34)
        """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################

            #########################
            #@..#.#@....#@..#.#@....#
            #.###.#.#####.#.#.#####.#
            #.....#.#...#.#.#.#.#...#
            #####.#.#.###.###.#.#.###
            #....S#....S#....S#....S#
            #########################

            #########################
            #@..#...#@....#.#@......#
            #.#.#.#.#.#####.#.#.#####
            #.#...#.#.#.....#.#.....#
            #.#######.#.###.#.#####.#
            #...#...#.#...#.#.#...#.#
            #.#.#.###.###.#.#.###.#.#
            #.#....S#.....#S#...#..S#
            #########################
        """
    }

    solution {
        lines.splitByEmptyLines().productOf { regionLines ->
            val map = Array2D.fromLines(regionLines)

            val UNREACHABLE = Int.MAX_VALUE
            val distances = Array2D.ofInts(map.height, map.width, UNREACHABLE)

            for (shelterPos in map.findAll('S')) {
                check(distances[shelterPos] == UNREACHABLE) { "areas are separated" }
                distances[shelterPos] = 0
                val toVisit = WorkList(shelterPos)
                for (pos in toVisit) {
                    val dist = distances[pos].also { assert(it < UNREACHABLE) }
                    val ndist = (dist + 1).also { assert(it < UNREACHABLE) }
                    for (nd in Dir.entries) {
                        val np = pos.moveInDir(nd)
                        val nch = map.getOrNull(np) ?: continue
                        if (nch != '#' && distances[np] > ndist) {
                            distances[np] = ndist
                            toVisit += np
                        }
                    }
                }
            }

            val robotStartPositions = map.findAll('@').toList()
            if (isPart1) {
                robotStartPositions.sumOf { distances[it].toLong() }

            } else {
                fun moveRobot(robot: Point, dir: Dir, steps: Int = 1): Point {
                    var p = robot
                    repeat(steps) {
                        val n = p.moveInDir(dir)
                        if (map[n] == '#') return p
                        p = n
                    }
                    return p
                }

                if (false) {
                    val robots = robotStartPositions.toMutableList()
                    for ([step, dir] in "RRRLDLLDDDDRRDDRRRRUULLLUURRRRDDDD".map { Dir.fromChar(it) }.withIndex()) {
                        val oldSum = robots.sumOf { distances[it] }
                        for (i in robots.indices) {
                            val oldDist = distances[robots[i]]
                            robots[i] = moveRobot(robots[i], dir)
                            val newDist = distances[robots[i]]
                        }
                        val newSum = robots.sumOf { distances[it] }
                        printExtra("#$step, $oldSum -> $newSum")
                        printExtra("")
                    }

                    if (true) return@productOf 1
                }

                data class State(val robots: List<Point>, val steps: Int, val prev: State?) {
                    val maxDistance = robots.maxOf { distances[it] }
                    val order = steps + maxDistance
                }

                val bestForSteps = mutableMapOf<Int, Int>()
                val bestForRobots = mutableMapOf<List<Point>, Int>()

                val toVisit = PriorityQueue<State>(Comparator.comparing { it.order })
                toVisit += State(robotStartPositions, 0, null)

                while (true) {
                    val state = toVisit.remove()
                    val robots = state.robots
                    val steps = state.steps

                    if (state.maxDistance == 0) {
                        println()
                        //println(map.toAsciiArt(' '))
                        println(steps)
                        return@productOf steps.toLong()
                    }

                    if (false) {
                        val best = bestForRobots[robots] ?: Int.MAX_VALUE
                        if (steps > best) {
                            continue
                        } else if (steps < best) {
                            bestForRobots[robots] = steps
                        }
                    }

                    if (false) {
                        val best = bestForSteps[steps] ?: Int.MAX_VALUE
                        if (state.maxDistance / 3 > best) {
                            continue
                        } else if (state.maxDistance < best) {
                            bestForSteps[steps] = state.maxDistance
                        }
                    }

                    if (false) {
                        val goodDirs = buildSet {
                            for (robot in robots) {
                                val curDist = distances[robot]
                                for (dir in Dir.entries) {
                                    if (distances[robot.moveInDir(dir)] < curDist) {
                                        this += dir
                                    }
                                }
                            }
                        }
                    }

                    for (dir in Dir.entries) {
                        var tunnelMoves = Int.MAX_VALUE
                        var anyMove = false
                        for (r in robots) {
                            var s = 0
                            var prev = r
                            while (true) {
                                val next = moveRobot(prev, dir)
                                if (next == prev) {
                                    if (tunnelMoves > s) {
                                        tunnelMoves = s
                                    }
                                    break
                                }
                                anyMove = true
                                s++
                                if (s >= tunnelMoves) break
                                if (map[next.moveInDir(dir.left)] != '#' || map[next.moveInDir(dir.right)] != '#') {
                                    tunnelMoves = s
                                    break
                                }
                                prev = next
                            }
                        }
                        if (!anyMove) continue
                        val toMove = if (tunnelMoves > 0) tunnelMoves else 1
                        toVisit += State(robots.map { moveRobot(it, dir, toMove) }, steps + toMove, state)
                    }
                }
                shouldNotReachHere()
            }
        }
    }
}