package year2026

import com.microsoft.z3.Context
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import utils.*
import kotlin.use

// Task description:
//   https://adventofcode.com/2026/day/7

fun main() = runAoc {
    example {
        answer1("10185,13797")
        """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
        """
    }

    solution1("simple") {
        val descs = mutableMapOf<String, Desc>()
        for (line in lines) {
            val words = line.words()
            val name = words.first()
            descs[name] = when {
                words[2] == "at" ->
                    Exact(words[3].numbersAsInts().toPoint())
                words[2] == "between" ->
                    Between(words[3], words[5])
                words[3] == "from" ->
                    From(words[2].split(",").map { it.toInt() }.toPoint(), words[4])
                else ->
                    shouldNotReachHere()
            }
        }

        fun positionOf(name: String): Point =
            when (val d = descs[name]!!) {
                is Exact -> d.p
                is Between -> (positionOf(d.ref1) + positionOf(d.ref2)) divExact 2
                is From -> d.dp + positionOf(d.ref)
            }

        positionOf("SHOVEL").let { "${it.row},${it.col}"}
    }

    solution("linear algebra by z3") {
        with(Context()) { this.use { with(mkSolver()) {
            val vars = mutableMapOf<String, Pair<RealExpr, RealExpr>>()

            fun varIJ(name: String): Pair<RealExpr, RealExpr> = vars.getOrPut(name) {
                ("i" to "j").map { c -> mkRealConst("$name$c") }
            }

            fun varI(name: String): RealExpr = varIJ(name).first
            fun varJ(name: String): RealExpr = varIJ(name).second

            for (line in lines) {
                val words = line.words()
                val name = words.first()
                when {
                    words[2] == "at" -> {
                        val p = words[3].numbersAsInts().toPoint()
                        add(mkEq(varI(name), mkReal(p.i)))
                        add(mkEq(varJ(name), mkReal(p.j)))
                    }
                    words[2] == "between" -> {
                        val ref1 = words[3]
                        val ref2 = words[5]
                        add(mkEq(mkMul(varI(name), mkReal(2)), mkAdd(varI(ref1), varI(ref2))))
                        add(mkEq(mkMul(varJ(name), mkReal(2)), mkAdd(varJ(ref1), varJ(ref2))))
                    }
                    words[3] == "from" -> {
                        val dp = words[2].split(",").map { it.toInt() }.toPoint()
                        val ref = words[4]
                        add(mkEq(varI(name), mkAdd(mkReal(dp.i), varI(ref))))
                        add(mkEq(varJ(name), mkAdd(mkReal(dp.j), varJ(ref))))
                    }
                    else -> shouldNotReachHere()
                }
            }

            check(check() == Status.SATISFIABLE)
            val target = if (isPart1) "SHOVEL" else "X"
            "${model.eval(varI(target), true)},${model.eval(varJ(target), true)}"
        }}}
    }
}

private sealed class Desc
private data class Exact(val p: Point) : Desc()
private data class Between(val ref1: String, val ref2: String) : Desc()
private data class From(val dp: Point, val ref: String) : Desc()

private fun List<Int>.toPoint(): Point {
    require(size == 2)
    return first() x last()
}
