package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/2

fun main() = runAoc {
    example { answer1(16); "obbvb" }
    example { answer1(11); "roygbv" }
    example { answer1(30); "vbgyor" }
    example { answer1(35); "vvvvvv" }

    example { answer2(32); "rybryb" }
    example { answer2(33); "vrvbvg" }
    example { answer2(55); "groovyyoyo" }
    example { answer2(103); "roygbvroygbvroygbv" }

    fun colorAt(pos: Int): Char =
        "roygbv".let { it[(pos + it.length) % it.length] }

    fun moveToColor(pos: Int, color: Char): Int {
        var nextPos = pos + 1
        while (colorAt(nextPos) != color) {
            nextPos++
        }
        return nextPos
    }

    solution1 {
        var pos = 0
        for (c in lines.first()) {
            pos = moveToColor(pos, c)
        }
        pos
    }

    solution2 {
        var pos = 0
        val remainingColors = MultiSet(lines.first().toList())
        while (remainingColors.isNotEmpty()) {
            var bestColorPos = pos
            var bestColor: Char
            do {
                bestColor = colorAt(bestColorPos)
                if (bestColor in remainingColors) {
                    remainingColors.remove(bestColor)
                    break
                }
                bestColorPos--
            } while (true)
            pos = moveToColor(pos, bestColor)
        }
        pos
    }
}