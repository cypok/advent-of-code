package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/8

fun main() = runAoc {
    example {
        answer1("dceacbed")
        """
            Seed: abcde
            Password start: 60
            Password length: 8
        """
    }

    solution1 {
        val seed = lines[0].words().last()
        val pwdStart = lines[1].words().last().toInt()
        val pwdLen = lines[2].words().last().toInt()

        var step = 0
        val exceeded = StringBuilder(seed)
        while (exceeded.length < pwdStart - 1 + pwdLen) {
            for (i in (2 * step) downTo step) {
                exceeded.append(exceeded[i])
            }
            step++
        }

        exceeded.substring(pwdStart - 1, pwdStart - 1 + pwdLen)
    }
}