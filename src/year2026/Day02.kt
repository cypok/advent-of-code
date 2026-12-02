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

    val PATTERN = "roygbv"

    fun colorAt(pos: Int): Char =
        PATTERN[pos.mod(PATTERN.length)]

    fun moveToColor(pos: Int, color: Char): Int {
        var nextPos = pos + 1
        while (colorAt(nextPos) != color) {
            nextPos++
        }
        return nextPos
    }

    fun interpret(program: List<Char>): Int {
        var pos = 0
        for (c in program) {
            pos = moveToColor(pos, c)
        }
        return pos
    }

    solution1 {
        interpret(lines.first().toList())
    }

    solution2("smart") {
        val colorPreference = (PATTERN.substring(1) + PATTERN[0]).withIndex().associate { it.value to -it.index }
        interpret(lines.first().toList().sortedBy { colorPreference[it] })
    }

    solution2("straightforward") {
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