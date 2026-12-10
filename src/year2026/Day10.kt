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
                fun moveRobot(robot: Point, dir: Dir): Point {
                    return robot.moveInDir(dir)
                        .takeIf { map[it] != '#' }
                        ?: robot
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

                data class State(val robots: List<Point>, val steps: Int) {
                    val sumDistance = robots.sumOf { distances[it] }
                    val order = steps * 2 + sumDistance
                }

                val bestForSteps = mutableMapOf<Int, Int>()
                val bestForRobots = mutableMapOf<List<Point>, Int>()

                val toVisit = PriorityQueue<State>(Comparator.comparing { it.order })
                toVisit += State(robotStartPositions, 0)

                while (true) {
                    val state = toVisit.remove()
                    val robots = state.robots
                    val steps = state.steps

                    if (state.sumDistance == 0) {
                        println()
                        println(map.toAsciiArt(' '))
                        println(steps)
                        return@productOf steps.toLong()
                    }

                    if (true) {
                        val best = bestForRobots[robots] ?: Int.MAX_VALUE
                        if (steps > best) {
                            continue
                        } else if (steps < best) {
                            bestForRobots[robots] = steps
                        }
                    }

                    if (false) {
                        val best = bestForSteps[steps] ?: Int.MAX_VALUE
                        if (state.sumDistance / 3 > best) {
                            continue
                        } else if (state.sumDistance < best) {
                            bestForSteps[steps] = state.sumDistance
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
                        val robotsMoved = robots.map { moveRobot(it, dir) }
                        if (robotsMoved != robots) {
                            toVisit += State(robotsMoved, steps + 1)
                        }
                    }
                }
                shouldNotReachHere()
            }
        }
    }
}