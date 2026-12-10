package year2026

import utils.*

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

            val robotStartPositions = map.findAll('@')
            if (isPart1) {
                robotStartPositions.sumOf { distances[it].toLong() }

            } else {
                fun goodDirs(robot: Point): Set<Dir> {
                    val curDist = distances[robot]
                    return Dir.entries.filter { dir ->
                        distances[robot.moveInDir(dir)] < curDist
                    }.toSet()
                }

                fun moveRobot(robot: Point, dir: Dir): Point {
                    return robot.moveInDir(dir)
                        .takeIf { map[it] != '#' }
                        ?: robot
                }

                tailrec fun tryGoToShelterByPopularDir(robots: List<Point>, lastDir: Dir, steps: Int): Int {
                    if (robots.all { distances[it] == 0 }) return steps
                    robots.forEach { map[it] = if (distances[it] == 0) '$' else '*' }

                    val dirs = MultiSet<Dir>()
                    for (r in robots) {
                        dirs += goodDirs(r)
                    }
                    dirs.remove(lastDir.opposite, robots.size.toLong())
                    val notSoBadDir = dirs.grouped.maxBy { it.count }.elem
                    val dir = notSoBadDir

                    robots.forEach { map[it] = if (distances[it] == 0) 'S' else '.' }
                    return tryGoToShelterByPopularDir(robots.map { moveRobot(it, dir) }, dir, steps + 1)
                }

                tailrec fun tryGoToShelterByLastRobot(robots: List<Point>, lastDir: Dir, steps: Int): Int {
                    if (robots.all { distances[it] == 0 }) return steps
                    robots.forEach { map[it] = if (distances[it] == 0) '$' else '*' }

                    val last = robots.maxBy { distances[it] }
                    val dir = goodDirs(last).single()

                    robots.forEach { map[it] = if (distances[it] == 0) 'S' else '.' }
                    return tryGoToShelterByLastRobot(robots.map { moveRobot(it, dir) }, dir, steps + 1)
                }

                val initDir = Dir.DOWN
                check(robotStartPositions.all { map[it.moveInDir(initDir.opposite)] == '#' })

                tryGoToShelterByLastRobot(robotStartPositions.toList(), initDir, 0).toLong()
            }
        }
    }
}