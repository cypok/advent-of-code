package year2023

import com.microsoft.z3.*
import utils.*
import kotlin.math.abs

// Task description:
//   https://adventofcode.com/2023/day/24

fun main() = runAoc {

    data class Vec(val x: Long, val y: Long, val z: Long)

    data class VecBuilder(val x: Long, val y: Long)
    infix fun Long.x(that: Long) = VecBuilder(this, that)
    infix fun VecBuilder.x(that: Long) = Vec(this.x, this.y, that)

    data class Stone(val p: Vec, val v: Vec)

    fun SolutionContext.parse(): List<Stone> {
        val stones = lines.map {
            val [px, py, pz, vx, vy, vz] = it.numbers()
            Stone(px x py x pz, vx x vy x vz)
        }
        return stones
    }

    solution1 {

        fun intersectXY(a: Stone, b: Stone): Triple<Pair<Double, Double>, Double, Double>? {
            val apx = a.p.x
            val apy = a.p.y
            val avx = a.v.x
            val avy = a.v.y
            val bpx = b.p.x
            val bpy = b.p.y
            val bvx = b.v.x
            val bvy = b.v.y

            val div = bvx * avy - bvy * avx
            if (div == 0L) return null

            val tb = 1.0 * ((bpy - apy) * avx - (bpx - apx) * avy) / div
            val ta = if (avx != 0L) (bpx + tb*bvx - apx) / avx else (bpy + tb*bvy - apy) / avy

            val rx = apx + ta * avx
            val ry = apy + ta * avy

            assert(abs((rx - (bpx + tb * bvx))/rx) < 0.0001)
            assert(abs((ry - (bpy + tb * bvy))/ry) < 0.0001)

            return Triple(Pair(rx, ry), ta, tb)
        }

        val min = 200_000_000_000_000
        val max = 400_000_000_000_000

        val stones = parse()

        (0 until stones.size).sumOf { i ->
            val si = stones[i]
            (i + 1 until stones.size).sumOf { j ->
                val sj = stones[j]

                val [xy, ti, tj] = intersectXY(si, sj) ?: return@sumOf 0L // don't count parallel
                if (ti < 0 || tj < 0) return@sumOf 0L // don't count past

                val [x, y] = xy
                if (x < min || x > max || y < min || y > max) return@sumOf 0L // don't count out of range

                1L
            }
        }
    }

    solution2 {
        val stones = parse()

        // No interest to solve algebra myself.
        with(Context()) { this.use { with(mkSolver()) {
            val [px, py, pz, vx, vy, vz] = "px py pz vx vy vz".words().map { mkRealConst(it) }
            val ts = (1..4).map { mkRealConst("t$it") }

            for ([idx, s] in stones.take(4).withIndex()) {
                val t = ts[idx]

                fun equation(p: Long, v: Long, rockP: RealExpr, rockV: RealExpr) {
                    add(mkEq(
                        mkAdd(mkReal(p), mkMul(mkReal(v), t)),
                        mkAdd(rockP, mkMul(rockV, t))))
                }

                equation(s.p.x, s.v.x, px, vx)
                equation(s.p.y, s.v.y, py, vy)
                equation(s.p.z, s.v.z, pz, vz)
            }

            val res = mkRealConst("res")
            add(mkEq(res, mkAdd(px, py, pz)))
            check(check() == Status.SATISFIABLE)
            model.eval(res, true).toString()
        }}}

    }
}
