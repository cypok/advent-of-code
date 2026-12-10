package year2026

import utils.*
import utils.Pipe.*
import year2026.Info.*
import kotlin.collections.map

// Task description:
//   https://adventofcode.com/2026/day/9

fun main() = runAoc {
    example {
        answer1(50104)
        """
            ...
            .#.
            ...
        """
    }
    example {
        answer1(290521)
        answer2(662985)
        """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """
    }
    example {
        answer1(1853455)
        answer2(2663193)
        """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
        """
    }

    solution {
        val turnToDirs = Pipe.entries.associate { p -> p.ch to p.dirs }
        val turnByDirs = turnToDirs.asSequence().associate { it.value to it.key }

        fun neighborInfos(map: Array2D<Char>, pos: Point): List<Triple<Dir, Point, Info>> {
            return Dir.entries.map { nDir ->
                val nPos = pos.moveInDir(nDir)
                Triple(nDir, nPos,
                    when (val nCh = map.getOrNull(nPos)) {
                        '.' -> UNKNOWN
                        null, '#' -> NOTHING
                        else -> if (nDir.opposite in turnToDirs[nCh]!!) PIPE else NOTHING
                    })
            }
        }

        fun tryFill(map: Array2D<Char>): Boolean {
            val toCheck = WorkList(map.indices)
            for (pos in toCheck) {
                if (map[pos] == '.') {
                    val nInfos = neighborInfos(map, pos)
                    val pipeInfos = nInfos.filter { it.third == PIPE }
                    val countPipes = pipeInfos.size
                    if (countPipes > 2) return false
                    val unknownInfos = nInfos.filter { it.third == UNKNOWN }
                    val countUnknown = unknownInfos.size
                    if (countPipes + countUnknown < 2) return false
                    val pipeNeighbors =
                        if (countPipes == 2) {
                            pipeInfos
                        } else if (countPipes + countUnknown == 2) {
                            pipeInfos + unknownInfos
                        } else {
                            null
                        }
                    if (pipeNeighbors != null) {
                        assert(pipeNeighbors.size == 2)
                        val pipeDirs = pipeNeighbors.map { it.first }.toSet()
                        map[pos] = turnByDirs[pipeDirs]!!
                        toCheck += unknownInfos.map { it.second }
                    }
                }
            }
            return true
        }

        fun couldBeSingleCircuit(map: Array2D<Char>): Boolean { // TODO: looks dirty, rewrite? Use disjoint-set?
            val visited = mutableSetOf<Point>()
            while (true) {
                if (visited.size.toLong() == map.count { it != '#' && it != '.' }) {
                    // It's fine.
                    return true
                }
                val lastStart = map.valuesIndexed.first { [ch, pos] -> pos !in visited && ch != '#' && ch != '.' }.second
                val lastDir = turnToDirs[map[lastStart]]!!.first()
                var triedAnotherDir = false
                var pos = lastStart
                var dir = lastDir
                while (true) {
                    visited += pos
                    val nextPos = pos.moveInDir(dir)
                    if (nextPos in visited) {
                        // we got a loop!
                        return visited.size.toLong() == map.count { it != '#' && it != '.' }
                    }
                    val ch = map[nextPos]
                    if (ch == '.') {
                        if (!triedAnotherDir) {
                            pos = lastStart
                            dir = turnToDirs[map[lastStart]]!!.last()
                            triedAnotherDir = true
                        } else {
                            // loop breaks, continue it somewhere
                            break
                        }
                    } else {
                        dir = (turnToDirs[ch]!! - dir.opposite).single()
                        pos = nextPos
                    }
                }
            }
        }

        fun doFill(map: Array2D<Char>): Array2D<Char>? {
            if (!tryFill(map)) return null
            if (!couldBeSingleCircuit(map)) return null
            val emptySpaces = map.count { it == '.' }
            if (emptySpaces == 0L) return map

            for (pos in map.indices) {
                if (map[pos] == '.') {
                    val nInfos = neighborInfos(map, pos)
                    val pipeInfos = nInfos.filter { it.third == PIPE }
                    val countPipes = pipeInfos.size
                    assert(countPipes <= 1)
                    val unknownInfos = nInfos.filter { it.third == UNKNOWN }
                    val countUnknown = unknownInfos.size
                    assert(countPipes + countUnknown > 2)
                    if (countPipes == 1 && countUnknown == 2) {
                        val pipeDir = pipeInfos.first().first
                        val [ud1, ud2] = unknownInfos.map { it.first }
                        // TODO: optimize situations when there is a small square 2x2 of unknown spaces and a small circuit nearby, we have to break small circuits
                        val newMap = map.clone()
                        newMap[pos] = turnByDirs[setOf(pipeDir, ud1)]!!
                        doFill(newMap)?.let { return it }

                        map[pos] = turnByDirs[setOf(pipeDir, ud2)]!!
                        return doFill(map)
                    }
                }
            }

            return null
        }

        val resMap =
            if (isPart1) {
                tryFill(map)
                map
            } else {
                doFill(map)!!
            }

        if (resMap.width < 50) {
            printExtra(mapToAscii(resMap))
        }

        val baseTimes = mapOf(
            UD to 2,
            LR to 3,
            RD to 5,
            LD to 7,
            RU to 11,
            LU to 13,
        ).mapKeys { it.key.ch }

        resMap.indices.sumOf {
            val bt = baseTimes[resMap[it]] ?: 0
            1L * bt * (1 + it.row + it.col * 1000)
        }
    }
}

private enum class Info {
    PIPE, NOTHING, UNKNOWN
}

private fun mapToAscii(map: Array2D<Char>): String {
    return map.map {
        when (it) {
            '#' -> ASCII.FULL_BLOCK
            '.' -> ASCII.MIDDLE_DOT
            else -> Pipe.fromChar(it).asciiBoxChar
        }
    }.toAsciiArt(' ')
}