package year2026

import utils.*
import kotlin.math.*

// Task description:
//   https://adventofcode.com/2026/day/6

fun main() = runAoc {
    example {
        answer1(6)
        answer2("12,22", param = "...")
        """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """
    }

    solution {
        val g = Graph<Int>()
        for (line in lines) {
            val nums = line.numbersAsInts()
            val src = nums.first()
            val dsts = nums.drop(1)
            for (dst in dsts) {
                g.addEdge(src, dst)
            }
        }

        check(g.edges.all { it.value.size in 2..4 })
        val corners = g.vertices.filter { v -> g.edges[v]!!.size.also { check(it in 2..4) } == 2 }

        fun stepsToReachVertices(start: Int, stepsLimit: Int? = null): Map<Int, Int> {
            val visited = mutableMapOf<Int, Int>()
            val toVisit = LinkedHashMap<Int, Int>()
            toVisit += start to 0
            while (toVisit.isNotEmpty()) {
                val [v, depth] = toVisit.pollFirstEntry()
                visited[v] = depth
                if (stepsLimit == null || depth < stepsLimit) {
                    for (w in g.edges[v]!!) {
                        if (w !in visited && w !in toVisit) {
                            toVisit += w to (depth + 1)
                        }
                    }
                }
            }
            return visited
        }

        //  A - … - B
        //  |   |   |
        //  … - … - …
        //  |   |
        //  C - …

        val cornerA = corners.first()
        val stepsFromCornerA = stepsToReachVertices(cornerA)
        val maxDist = stepsFromCornerA.values.max()
        val size = maxDist exactDiv 2

        if (isPart1) {
            // Center point is the only common point reachable in less than size steps from all corners.
            val center = corners
                .map { stepsToReachVertices(it, size).keys }
                .reduce { a, b -> a.intersect(b) }
            check(center.size == 1)
            center.first()

        } else {
            val [trueCoordinatesP123, q] =
                if (exampleParam != null) {
                    listOf(11 x 20, 10 x 22, 12 x 20) to 7
                } else {
                    listOf(47 x 30, 29 x 59, 56 x 35) to 2026
                }

            val [cornerB, cornerC] = corners.filter { c -> stepsFromCornerA[c].let { it != maxDist && it != 0 } }
            val stepsFromCornerB = stepsToReachVertices(cornerB)
            val stepsFromCornerC = stepsToReachVertices(cornerC)

            fun distAC(p: Int): Int = (stepsFromCornerA[p]!! + stepsFromCornerC[p]!! - size) exactDiv 2
            fun distAB(p: Int): Int = (stepsFromCornerA[p]!! + stepsFromCornerB[p]!! - size) exactDiv 2

            // distances from points to edges AC & AB
            val distP1AC = distAC(1)
            val distP1AB = distAB(1)
            val distP2AC = distAC(2)
            val distP2AB = distAB(2)
            val distPQAC = distAC(q)
            val distPQAB = distAB(q)

            // third point is not needed on my inputs
            val [coord1, coord2, _] = trueCoordinatesP123
            val iDiff = coord1.i - coord2.i
            val jDiff = coord1.j - coord2.j
            check(iDiff.abs != jDiff.abs)

            // compare difference of distances to edges and differences of coordinates
            // to understand the orientation
            //   AC or CA or B. or .B or ...
            //   B.    .B    AC    CA
            val dAC = distP1AC - distP2AC
            val dAB = distP1AB - distP2AB
            val coordQ =
                if (dAC.abs == iDiff.abs) {
                    check(dAB.abs == jDiff.abs)
                    // AC is horizontal, AB is vertical

                    val acSign = dAC.sign * iDiff.sign
                    val acI = coord1.i - distP1AC * acSign
                    check(acI == coord2.i - distP2AC * acSign)

                    val abSign = dAB.sign * jDiff.sign
                    val abJ = coord1.j - distP1AB * abSign
                    check(abJ == coord2.j - distP2AB * abSign)

                    (acI + distPQAC * acSign) x (abJ + distPQAB * abSign)
                } else {
                    // AC is vertical, AB is horizontal
                    TODO("support this case") // example and real input don't come here, sorry
                }

            "${coordQ.i},${coordQ.j}"
        }
    }
}

private infix fun Int.exactDiv(div: Int): Int {
    require(this % div == 0)
    return this / div
}

private inline val Int.abs: Int get() = absoluteValue
