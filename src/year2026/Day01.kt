package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/1

fun main() = runAoc {
    example {
        answer1(186276)
        answer2(193050)
        """
            57
            57
            55
            57
            76
            78
            57
            45
            43
            78
            43
            76
            43
            78
            57
            45
            57
            76
            43
            43
            76
        """
    }

    solution {
        val sortMult = if (isPart1) -1 else 1
        lines.map { it.toLong() }
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedBy { it.second * sortMult }
            .take(3)
            .productOf { it.first }
    }
}