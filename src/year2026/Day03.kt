package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/3

fun main() = runAoc {
    example {
        answer1(5)
        answer2(6)
        """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
        """
    }

    example {
        answer2(1)
        """
            .#...
            ....#
            .....
            #....
            ...#.
        """
    }

    example {
        answer2(6)
        """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
        """
    }

    solution1 {
        var count = 0
        for (l in 0 until map.width) {
            for (t in 0 until map.height) {
                if (map[t, l] != '#') continue
                for (r in l+1 until map.width) {
                    if (map[t, r] != '#') continue

                    val b = t + (r-l)
                    if (b < map.height && map[b, l] == '#' && map[b, r] == '#') {
                        count++
                    }
                }
            }
        }
        count
    }

    solution2 {
        var count = 0
        for (l in 0 until map.width) {
            for (t in 0 until map.height) {
                if (map[t, l] != '#') continue
                for (r in 0 until map.width) {
                    for (b in 0 until map.height) {
                        if ((t == b && l == r) || map[b, r] != '#') continue
                        if ((l + r + t + b) % 2 != 0) continue
                        val p2i = ((t + b) - (l - r))/2
                        val p4i = ((t + b) + (l - r))/2
                        val p2j = ((l + r) + (t - b))/2
                        val p4j = ((l + r) - (t - b))/2
                        if (map.getOrNull(p2i, p2j) == '#' && map.getOrNull(p4i, p4j) == '#') {
                            count++
                        }
                    }
                }
            }
        }
        count/4
    }
}