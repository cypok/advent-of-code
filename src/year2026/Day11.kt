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
                    if (!instr.accepts(acc)) this += acc

                    val prevAcc = instr.bwdImpl(acc)
                    if (instr.accepts(prevAcc)) this += prevAcc
                }
            }
        }.size
    }

    solution2("two sided") {
        var ranges = Ranges.whole()
        for (instr in parseInstructions()) {
            val splitBefore = instr.cond?.let { cond ->
                when (cond.op) {
                    Cmp.LT -> cond.value
                    Cmp.GT -> cond.value + 1
                }
            } ?: Long.MIN_VALUE

            val newRanges = Ranges.empty()
            for (r in ranges.splitBefore(splitBefore)) {
                newRanges += instr.fwd(r)
            }
            ranges = newRanges
        }
        0L
    }

    test {
        val rs = Ranges.empty()

        assert(rs.splitBefore(0) == emptyList<Long>())

        rs += 15..15
        assert(rs.toList() == listOf(15..15))
        rs += 16..17
        assert(rs.toList() == listOf(15..17))
        rs += 15..19
        assert(rs.toList() == listOf(15..19))
        rs += 13..17
        assert(rs.toList() == listOf(13..19))
        rs += 15..20
        assert(rs.toList() == listOf(13..20))
        rs += 10..11
        assert(rs.toList() == listOf(10..11, 13..20))
        rs += 11..15
        assert(rs.toList() == listOf(10..20))
        rs += 30..40
        assert(rs.toList() == listOf(10..20, 30..40))

        for (s in listOf(30, 25, 45, 5)) {
            assert(rs.splitBefore(s.toLong()) == listOf(10..20, 30..40))
        }

        assert(rs.splitBefore(15) == listOf(10..14, 15..20, 30..40))
        assert(rs.splitBefore(20) == listOf(10..19, 20..20, 30..40))
        assert(rs.toList() == listOf(10..20, 30..40))

        rs += 5..45
        assert(rs.toList() == listOf(5..45))
    }
}

private inline val LongRange.left get() = start
private inline val LongRange.right get() = endInclusive

private fun LongRange.shift(delta: Long): LongRange =
    LongRange(
        if (left == Long.MIN_VALUE) Long.MIN_VALUE else Math.addExact(left, delta),
        if (right == Long.MAX_VALUE) Long.MAX_VALUE else Math.addExact(right, delta),
    )

private fun LongRange.negate(): LongRange =
    LongRange(
        if (right == Long.MAX_VALUE) Long.MIN_VALUE else -right,
        if (left == Long.MIN_VALUE) Long.MAX_VALUE else -left,
    )

private fun LongRange.splitLessThan(border: Long): Pair<LongRange?, LongRange?> = when {
    right < border -> this to null
    left >= border -> null to this
    else -> LongRange(left, border - 1) to LongRange(border, right)
}

private class Ranges(private val borders: MutableList<Long>) {

    operator fun plusAssign(r: IntRange) = plusAssign(r.start.toLong()..r.endInclusive.toLong())

    operator fun plusAssign(r: LongRange) {
        val il = borders.binarySearch(r.left).let { if (it >= 0) it else it.inv() }
        val ir = borders.binarySearch(r.right).let { if (it >= 0) it else it.inv() }
        //if (il
    }

    fun toList(): List<LongRange> =
        borders.disjointPairs().map { [l, r] -> l..r }

    operator fun iterator(): Iterator<LongRange> =
        toList().iterator()

    fun splitBefore(v: Long ): List<LongRange> {
        val bIdx = borders.binarySearch(v).let { if (it >= 0) it else it.inv() }
        val orig = toList()
        return if (bIdx % 2 == 0) {
            // nothing to do
            orig
        } else buildList {
            val rIdx = bIdx / 2
            this += orig.subList(0, rIdx)
            this += orig[rIdx].left..<v
            this += v..orig[rIdx].right
            this += orig.subList(rIdx, orig.size)
        }
    }

    companion object {
        fun empty(): Ranges = Ranges(mutableListOf())
        fun whole(): Ranges = Ranges(mutableListOf(Long.MIN_VALUE, Long.MAX_VALUE))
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
    abstract val cond: Cond?

    fun accepts(v: Long) = cond?.let { it(v) } ?: true
    fun fwd(v: Long): Long = if (accepts(v)) fwdImpl(v) else v

    fun accepts(r: LongRange) = accepts(r.left).also { require(it == accepts(r.right)) }
    fun fwd(r: LongRange): LongRange = if (accepts(r)) fwdImpl(r) else r

    protected abstract fun fwdImpl(v: Long): Long
    abstract fun bwdImpl(v: Long): Long

    protected abstract fun fwdImpl(r: LongRange): LongRange
}

private data class Add(val arg: Long, override val cond: Cond?) : Instr() {
    override fun fwdImpl(v: Long): Long = Math.addExact(arg, v)
    override fun bwdImpl(v: Long): Long = Math.subtractExact(v, arg)

    override fun fwdImpl(r: LongRange): LongRange = r.shift(arg)
}

private data class Sub(val arg: Long, override val cond: Cond?) : Instr() {
    override fun fwdImpl(v: Long): Long = Math.subtractExact(arg, v)
    override fun bwdImpl(v: Long): Long = Math.subtractExact(arg, v)

    override fun fwdImpl(r: LongRange): LongRange = r.negate().shift(arg)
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
