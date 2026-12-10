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

    solution1 {
        lines.splitByEmptyLines().productOf { regionLines ->
            val map = Array2D.fromLines(regionLines)

            fun distanceToShelter(from: Point): Int {
                val visited = mutableMapOf<Point, Int>()
                val toVisit = WorkList(from to 0)
                for ([pos, dist] in toVisit) {
                    val already = visited.put(pos, dist)
                    if (already != null) {
                        assert(already <= dist)
                        continue
                    }
                    for (nd in Dir.entries) {
                        val np = pos.moveInDir(nd)
                        val nch = map.getOrNull(np)
                        val ndist = dist + 1
                        if (nch == 'S') return ndist
                        if (nch == '.') {
                            toVisit += np to ndist
                        }
                    }
                }
                shouldNotReachHere()
            }

            fun checkDistanceToShelter2(pos: Point, dist: Int, visited: MutableSet<Point>, answer: Int) {
                //if (map[pos] == 'S') {
                //    check(dist == answer)
                //    return
                //}
                visited.add(pos).also { assert(it) }
                try {

                    for (nd in Dir.entries) {
                        val np = pos.moveInDir(nd)
                        if (np in visited) continue
                        val nch = map.getOrNull(np)
                        val ndist = dist + 1
                        if (nch == 'S') {
                            check(ndist == answer)
                            return
                        }
                        if (nch == '.') {
                            checkDistanceToShelter2(np, ndist, visited, answer)
                            return
                        }
                    }
                } finally {
                    visited.remove(pos).also { assert(it) }
                }
            }

            map.valuesIndexed.filter { it.first == '@' }.sumOf { [_, robotPos] ->
                val d1 = distanceToShelter(robotPos)
                checkDistanceToShelter2(robotPos, 0, mutableSetOf(), d1)
                d1.toLong()
            }
        }
    }
}