package year2026

import utils.*

// Task description:
//   https://adventofcode.com/2026/day/3

fun main() = runAoc {
    example {
        answer1(1)
        answer2(1)
        """
            #.#
            ...
            #.#
        """
    }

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
                for (r in l until map.width) {
                    for (b in t+1 until map.height) {
                        if (map[b, r] != '#') continue
                        val di = (b - t)
                        val dj = (r - l)
                        if (map.getOrNull(t + dj, l - di) == '#' &&
                            map.getOrNull(b + dj, r - di) == '#') {
                            count++
                        }
                    }
                }
            }
        }
        count
    }
}