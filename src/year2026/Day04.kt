package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/4

fun main() = runAoc {
    example {
        answer1(16)
        """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
        """
    }

    example {
        answer2(16)
        """
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r
        """
    }

    fun findPeriod(barcode: String): Int {
        periodsScan@for (period in 1 until barcode.length) {
            for (start in 0 until period) {
                var common = barcode[start]
                var i = 1
                while (true) {
                    val ch = barcode.getOrNull(start + (i++) * period) ?: break
                    if (ch == '?' || common == ch) {
                        // good
                    } else if (common == '?') {
                        common = ch
                    } else {
                        // bad
                        continue@periodsScan
                    }
                }
            }
            // good
            return period
        }
        return barcode.length
    }

    solution1 { lines.sumOf { findPeriod(it) } }
    solution2 { findPeriod(lines.joinToString(separator = "")) }
}