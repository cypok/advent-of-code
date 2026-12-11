package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/11

fun main() = runAoc {
    example {
        answer1(3545)
        answer2(40)
        """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
        """
    }

    solution1 {
        var acc = 2026L
        for (line in lines) {
            val ws = line.words()
            //printExtra("acc = $acc,   $line")
            if (ws.getOrNull(5) == "if") {
                val arg = ws[8].toLong()
                val cond = when (ws[7]) {
                    "<" -> acc < arg
                    ">" -> acc > arg
                    else -> error(ws[7])
                }
                if (!cond) continue
            }
            acc = if (ws[2] == "acc") {
                val arg = ws[4].toLong()
                check(ws[3] == "+")
                Math.addExact(arg, acc)
            } else {
                check(ws[3] == "-")
                check(ws[4] == "acc")
                val arg = ws[2].toLong()
                Math.subtractExact(arg, acc)
            }
        }
        acc
    }

    solution2 {
        var accs = setOf(2026L)
        for (line in lines.reversed()) {
            val ws = line.words()
            val newAccs = mutableSetOf<Long>()
            for (acc in accs) {
                val prevAcc = if (ws[2] == "acc") {
                    val arg = ws[4].toLong()
                    check(ws[3] == "+")
                    Math.subtractExact(acc, arg)
                } else {
                    check(ws[3] == "-")
                    check(ws[4] == "acc")
                    val arg = ws[2].toLong()
                    Math.subtractExact(arg, acc)
                }

                fun cond(a: Long): Boolean =
                    if (ws.getOrNull(5) == "if") {
                        val arg = ws[8].toLong()
                        when (ws[7]) {
                            "<" -> a < arg
                            ">" -> a > arg
                            else -> error(ws[7])
                        }
                    } else {
                        true
                    }

                if (!cond(acc)) newAccs += acc
                if (cond(prevAcc)) newAccs += prevAcc
            }
            accs = newAccs
        }
        accs.size
    }
}