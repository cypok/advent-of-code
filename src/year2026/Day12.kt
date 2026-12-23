package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/12

fun main() = runAoc {
    example {
        answer1(19472200)
        """
            Room "T":

            92tt9
            2929t
            TTt2T
            ttt29
            99t9t

            ##.##
            ##..#
            ..#..
            #...#
            ##.##


            Room "t":

            t9tt9
            9t2tt
            t9t9t
            tt22t
            9tt29

            ##.##
            ##..#
            ..#..
            #..##
            ##.##


            Room "9":

            92229
            ttt9t
            t2ttt
            t9t29
            9tt9t

            ##.##
            ###.#
            ..#..
            #.###
            ##.##


            Room "2":

            92299
            222t2
            222t2
            9t222
            29229

            ##.##
            #..##
            ..#..
            ##..#
            ##.##
        """
    }

    solution1 {
        val nameRegex = """Room "(.)":""".toRegex()
        val rooms = lines.splitByEmptyLines()
            .windowed(3, 4)
            .associate { [nameLine, recMapLines, munMapLines] ->
                val name = nameRegex.matchEntire(nameLine.single())!!.groups[1]!!.value.single()
                val recMap = Array2D.fromLines(recMapLines)
                val munMap = Array2D.fromLines(munMapLines)
                check(munMap.width == munMap.height)
                check(munMap.width % 2 == 1)
                val mid = munMap.width / 2
                val rs = munMap.rows
                val cs = munMap.cols
                for (border in listOf(rs.first(), rs.last(), cs.first(), cs.last())) {
                    for ([i, ch] in border.withIndex()) {
                        check(i == mid && ch == '.' || i != mid && ch == '#')
                    }
                }
                name to Room(name, recMap, munMap)
            }
        val baseSize = rooms.values.map {
            it.recMap.width.also { s -> check(s == it.recMap.height && s == it.munMap.width && s == it.munMap.height) }
        }.distinct().single()

        if (false)
        for (room in rooms.values) {
            val map = room.munMap.clone()
            traverse(map, baseSize/2 x 0)
            println("Room ${room.name}:")
            println(map.toAsciiArt(' '))
            println()
        }

        var map = Array2D.ofChars(1, 1, 'T')
        for (expansion in 2 downTo 1) {
            val newMap = Array2D.ofChars(map.height * baseSize, map.width * baseSize, ' ')
            map.valuesIndexed.forEach { [c, p] ->
                val sub = rooms[c]!!.let { if (expansion == 1) it.munMap else it.recMap }
                sub.valuesIndexed.forEach { [sc, sp] ->
                    newMap[p * baseSize + sp] = sc
                }
            }
            map = newMap
        }

        0
    }
}

//fun findPathForRow(map: Array2D<Char>, startRow: Int): Int? {
//    if (map[startRow, 0] != '.') return null
//
//
//}

fun traverse(map: Array2D<Char>) {
    val map = map.clone()
    traverse(map, baseSize/2 x 0)
}

tailrec fun traverse(map: Array2D<Char>, pos: Point) {
    map[pos] = '*'
    val neighbors = Dir.entries.map { pos.moveInDir(it) }.filter { map.getOrNull(it) == '.' }
    if (neighbors.isEmpty()) return
    neighbors.drop(1).forEach {
        @Suppress("NON_TAIL_RECURSIVE_CALL")
        traverse(map, it)
    }
    traverse(map, neighbors.first())
}

data class Room(val name: Char, val recMap: Array2D<Char>, val munMap: Array2D<Char>)