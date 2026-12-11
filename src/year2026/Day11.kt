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
        parseInstructions().fold(2026L) { acc, instr -> instr.fwd(acc) }
    }

    solution2("straight-forward") {
        parseInstructions().asReversed().fold(setOf(2026L)) { accs, instr ->
            if (accs.size > 1_000_000) return@solution2 ignoredAnswer("too big for this approach")
            buildSet {
                for (acc in accs) {
                    if (!instr.cond(acc)) this += acc

                    val prevAcc = instr.bwdImpl(acc)
                    if (instr.cond(prevAcc)) this += prevAcc
                }
            }
        }.size
    }
}

private enum class Cmp {
    LT, GT;

    operator fun invoke(a: Long, b: Long): Boolean {
        return when (this) {
            LT -> a < b
            GT -> a > b
        }
    }
}

private data class Cond(val op: Cmp, val value: Long) {
    operator fun invoke(v: Long): Boolean = op(v, value)
}

private sealed class Instr {
    fun cond(v: Long) = cond?.let { it(v) } ?: true
    fun fwd(v: Long): Long = if (cond(v)) fwdImpl(v) else v

    protected abstract val cond: Cond?
    protected abstract fun fwdImpl(v: Long): Long
    abstract fun bwdImpl(v: Long): Long
}

private data class Add(val arg: Long, override val cond: Cond?) : Instr() {
    override fun fwdImpl(v: Long): Long = Math.addExact(arg, v)
    override fun bwdImpl(v: Long): Long = Math.subtractExact(v, arg)
}

private data class Sub(val arg: Long, override val cond: Cond?) : Instr() {
    override fun fwdImpl(v: Long): Long = Math.subtractExact(arg, v)
    override fun bwdImpl(v: Long): Long = Math.subtractExact(arg, v)
}


private fun SolutionContext.parseInstructions(): List<Instr> {
    return lines.map { line ->
        val ws = line.words()
        val cond = if (ws.getOrNull(5) == "if") {
            Cond(
                when (val c = ws[7]) {
                    "<" -> Cmp.LT
                    ">" -> Cmp.GT
                    else -> error(c)
                },
                ws[8].toLong())
        } else {
            null
        }
        if (ws[2] == "acc") {
            val arg = ws[4].toLong()
            check(ws[3] == "+")
            Add(arg, cond)
        } else {
            check(ws[3] == "-")
            check(ws[4] == "acc")
            val arg = ws[2].toLong()
            Sub(arg, cond)
        }
    }
}
