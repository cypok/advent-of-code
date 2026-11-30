package year2016

import utils.*

// Task description:
//   https://adventofcode.com/2016/day/2

fun main() = runAoc {
    example {
        answer1("1985")
        answer2("5DB3")
        """
            ULL
            RRDDD
            LURDL
            UUUUD
        """
    }

    solution {
        val pad = if (isPart1) {
            """
                123
                456
                789
            """
        } else {
            """
                ..1..
                .234.
                56789
                .ABC.
                ..D..
            """
        }.trimIndent().lines().let { Array2D.fromLines(it) }
        var pos = pad.find('5')
        buildString {
            for (line in lines) {
                for (c in line) {
                    val dir = Dir.fromChar(c)
                    val newPos = pos.moveInDir(dir)
                    val newCh = pad.getOrNull(newPos)
                    if (newCh != null && newCh != '.') {
                        pos = newPos
                    }
                }
                append(pad[pos])
            }
        }
    }
}