package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/5

fun main() = runAoc {
    example {
        answer1(4268)
        answer2(35332647)
        "[9] [*9] [/2] [1->9] [oct] [bksp]"
    }

    solution {
        val buttons = lines.first().words().map { desc ->
            val content = desc.removePrefix("[").removeSuffix("]")
            when {
                content == "oct" -> Oct
                content == "bksp" -> Div(10)
                content.startsWith('*') -> Mul(content.drop(1).toDigit())
                content.startsWith('/') -> Div(content.drop(1).toDigit())
                content.contains("->") -> Sbs(
                    content.substringBefore("->").toDigitChar(),
                    content.substringAfter("->").toDigitChar()
                )
                else -> Num(content.toDigit())
            }
        }

        if (isPart1) {
            fun possibleOutcomes(start: Int, presses: Int): Set<Int> {
                if (presses == 0) return setOf(start)

                val outcomes = mutableSetOf<Int>()
                outcomes += start // just do nothing this step
                for (btn in buttons) {
                    outcomes += btn.apply(start)
                }

                return outcomes.flatMap { possibleOutcomes(it, presses - 1) }.toSet()
            }

            possibleOutcomes(0, 3).sumOf { it }

        } else {
            val already = mutableSetOf<Int>()
            val processing = WorkList(0)

            for (num in processing) {
                already += num
                for (btn in buttons) {
                    val outcome = btn.apply(num)
                    if (outcome <= 9999 && outcome !in already) {
                        processing += outcome
                    }
                }
            }

            already.sum()
        }
    }


}

private sealed class Button {
    abstract fun apply(v: Int): Int
}

private data class Num(val digit: Int) : Button() {
    override fun apply(v: Int): Int =
        digit + (if (v == 0) 0 else v * 10)
}

private data class Mul(val digit: Int) : Button() {
    override fun apply(v: Int): Int = v * digit
}

private data class Div(val digit: Int) : Button() {
    override fun apply(v: Int): Int = v / digit
}

private data class Sbs(val src: Char, val dst: Char) : Button() {
    override fun apply(v: Int): Int =
        v.toString().replace(src, dst).toInt()
}

private data object Oct : Button() {
    override fun apply(v: Int): Int =
        v.toString(8).toInt()
}

private fun String.toDigit(): Int = toInt().also { check(it in 0..9) }
private fun String.toDigitChar(): Char = '0' + toDigit()
