package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/12

fun main() = runAoc {
    example {
        answer1(19472200)
        """
            Room "T":

            92tt9
            2929t
            TTt2T
            ttt29
            99t9t

            ##.##
            ##..#
            ..#..
            #...#
            ##.##


            Room "t":

            t9tt9
            9t2tt
            t9t9t
            tt22t
            9tt29

            ##.##
            ##..#
            ..#..
            #..##
            ##.##


            Room "9":

            92229
            ttt9t
            t2ttt
            t9t29
            9tt9t

            ##.##
            ###.#
            ..#..
            #.###
            ##.##


            Room "2":

            92299
            222t2
            222t2
            9t222
            29229

            ##.##
            #..##
            ..#..
            ##..#
            ##.##
        """
    }

    solution1 {
        val nameRegex = """Room "(.)":""".toRegex()
        for ([nameLine, recMapLines, munMapLines] in lines.splitByEmptyLines().windowed(3, 4)) {
            val name = nameRegex.matchEntire(nameLine.single())!!.groups[1]
            val recMap = Array2D.fromLines(recMapLines)
            val munMap = Array2D.fromLines(munMapLines)
            check(munMap.width == munMap.height)
            check(munMap.width % 2 == 1)
            val mid = munMap.width / 2
            val rs = munMap.rows
            val cs = munMap.cols
            for (border in listOf(rs.first(), rs.last(), cs.first(), cs.last())) {
                for ([i, ch] in border.withIndex()) {
                    check(i == mid && ch == '.' || i != mid && ch == '#')
                }
            }
        }
    }
}