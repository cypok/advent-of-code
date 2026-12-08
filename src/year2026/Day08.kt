package year2026

import utils.*
import kotlin.math.sqrt

// Task description:
//   https://adventofcode.com/2026/day/8

fun main() = runAoc {
    example {
        answer1("dceacbed")
        answer2("edebcaac")
        """
            Seed: abcde
            Password start: 60
            Password length: 8
        """
    }

    solution {
        val seed = lines[0].words().last()
        val pwdStart = lines[1].words().last().toInt() + if (isPart1) 0 else 100_000_000_000_000L
        val pwdLen = lines[2].words().last().toInt()

        fun findStepByPos(pos: Long): Int {
            // seed + n*(n + 1)/2 > pos
            val extraPos2 = (pos - seed.length) * 2
            var s = sqrt(extraPos2.toDouble()).toLong()
            while (true) {
                if (extraPos2 < s * (s + 1)) {
                    return s.toIntExact()
                }
                s++
            }
        }

        tailrec fun charAt(pos: Long): Char {
            assert(pos >= 0)
            val step = findStepByPos(pos)
            if (step == 0) return seed[pos.toIntExact()]
            val offs = pos - seed.length - 1L * (step - 1) * step / 2
            return charAt((step - 1) + (step - offs - 1))
        }

        (pwdStart - 1 until pwdStart - 1 + pwdLen)
            .map { charAt(it) }
            .joinToString(separator = "")
    }
}
