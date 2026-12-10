package utils

import utils.Dir.*
import kotlin.math.max
import kotlin.math.min
import kotlin.sequences.toList

data class Point(val row: Int, val col: Int) {
    val i get() = row
    val j get() = col

    override fun toString(): String = "${row}x${col}"

    fun moveInDir(dir: Dir, steps: Int = 1): Point =
        when (dir) {
            Dir.UP -> (row - steps) x col
            Dir.DOWN -> (row + steps) x col
            Dir.LEFT -> row x (col - steps)
            Dir.RIGHT -> row x (col + steps)
        }

    operator fun plus(that: Point): Point =
        (this.i + that.i) x (this.j + that.j)

    operator fun minus(that: Point): Point =
        (this.i - that.i) x (this.j - that.j)

    operator fun times(that: Int): Point =
        (this.i * that) x (this.j * that)

    infix fun divExact(that: Int): Point =
        (this.i divExact that) x (this.j divExact that)
}

infix fun Int.x(that: Int) = Point(this, that)

enum class Dir {
    UP, DOWN, LEFT, RIGHT;

    val opposite
        get() = when (this) {
            UP -> DOWN
            DOWN -> UP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }

    val left
        get() = when (this) {
            UP -> LEFT
            DOWN -> RIGHT
            LEFT -> DOWN
            RIGHT -> UP
        }

    val right
        get() = left.opposite

    companion object {
        fun fromCharOrNull(ch: Char): Dir? = when (ch) {
            'U', '^' -> UP
            'D', 'v' -> DOWN
            'L', '<' -> LEFT
            'R', '>' -> RIGHT
            else -> null
        }

        fun fromChar(ch: Char): Dir =
            fromCharOrNull(ch) ?: error(ch)
    }
}

enum class Pipe(val ch: Char, dir1: Dir, dir2: Dir, val asciiBoxChar: Char) {
    UD('|', UP,    DOWN,  ASCII.BOX_UD),
    LR('-', LEFT,  RIGHT, ASCII.BOX_LR),
    RD('F', RIGHT, DOWN,  ASCII.BOX_RD),
    LD('7', LEFT,  DOWN,  ASCII.BOX_LD),
    RU('L', RIGHT, UP,    ASCII.BOX_RU),
    LU('J', LEFT,  UP,    ASCII.BOX_LU),
    ;

    val dirs = setOf(dir1, dir2)

    companion object {
        fun fromChar(ch: Char): Pipe =
            entries.find { it.ch == ch }!!
    }
}

class Array2D<T>(private val data: Array<Array<T>>) : Cloneable {

    val height: Int = data.size
    val width: Int = data[0].size

    init {
        check(data.all { it.size == width })
    }

    public override fun clone(): Array2D<T> {
        val clonedData = data.clone()
        for (i in clonedData.indices) {
            clonedData[i] = clonedData[i].clone()
        }
        return Array2D(clonedData)
    }

    operator fun contains(pos: Point): Boolean =
        (pos.row in 0 ..< height) && (pos.col in 0 ..< width)

    operator fun get(row: Int, col: Int): T =
        data[row][col]

    operator fun get(pos: Point): T =
        get(pos.row, pos.col)

    operator fun get(row: Int): MutableList<T> =
        row(row)

    fun getOrNull(row: Int, col: Int): T? =
        data.getOrNull(row)?.getOrNull(col)

    fun getOrNull(pos: Point): T? =
        getOrNull(pos.row, pos.col)

    operator fun set(row: Int, col: Int, value: T): T {
        val oldValue = data[row][col]
        data[row][col] = value
        return oldValue
    }

    operator fun set(pos: Point, value: T): T =
        set(pos.row, pos.col, value)

    val rows: List<MutableList<T>> =
        object : AbstractList<MutableList<T>>() {
            override val size: Int get() = height
            override fun get(index: Int): MutableList<T> = row(index)
        }

    val cols: List<MutableList<T>> =
        object : AbstractList<MutableList<T>>() {
            override val size: Int get() = width
            override fun get(index: Int): MutableList<T> = col(index)
        }

    private abstract class RowOrCol<T> : AbstractMutableList<T>() {
        override fun add(index: Int, element: T) = throw UnsupportedOperationException()
        override fun removeAt(index: Int): T = throw UnsupportedOperationException()
    }

    fun row(row: Int): MutableList<T> =
        object : RowOrCol<T>() {
            override val size: Int get() = width
            override fun get(index: Int): T = get(row, index)
            override fun set(index: Int, element: T): T = set(row, index, element)
        }

    fun col(col: Int): MutableList<T> =
        object : RowOrCol<T>() {
            override val size: Int get() = height
            override fun get(index: Int): T = get(index, col)
            override fun set(index: Int, element: T): T = set(index, col, element)
        }

    val diagonalsRight: List<List<T>>
        get() = buildList {
            // It could be done easier by just checking out of bounds access,
            // but I wanted to practice some math.
            // And it also could be done without any array allocations like rows above,
            // but it requires even more math.
            for (j in -height+1 ..< width) {
                val iMin = max(0, -j)
                val iMax = min(height-1, -j+width-1)
                add((iMin..iMax).map { i -> get(i, j + i) })
            }
        }

    val diagonalsLeft: List<List<T>>
        get() = buildList {
            for (j in 0 ..< width+height-1) {
                val iMin = max(0, j-width+1)
                val iMax = min(height-1, j)
                add((iMin..iMax).map { i -> get(i, j - i) })
            }
        }

    val indices: Sequence<Point> = sequence {
        for (i in 0 until height) {
            for (j in 0 until width) {
                yield(i x j)
            }
        }
    }

    val valuesIndexed: Sequence<Pair<T, Point>> =
        indices.map { get(it) to it }

    fun find(ch: T): Point = find { it == ch }

    fun find(predicate: (T) -> Boolean): Point =
        findAll(predicate).single()

    fun findAll(ch: T): Sequence<Point> = findAll { it == ch }

    fun findAll(predicate: (T) -> Boolean): Sequence<Point> =
        valuesIndexed
            .mapNotNull { [ch, pos] -> pos.takeIf { predicate(ch) } }

    fun sumOf(selector: (T) -> Long): Long =
        data.sumOf { it.sumOf(selector) }

    fun count(selector: (T) -> Boolean): Long =
        sumOf { if (selector(it)) 1 else 0 }

    inline fun <reified R> map(transform: (T) -> R): Array2D<R> =
        of(height, width) { i, j -> transform(get(i, j)) }

    companion object {
        fun fromLines(lines: List<String>): Array2D<Char> =
            Array2D(lines.map { it.toCharArray().toTypedArray() }.toTypedArray())

        inline fun <reified T> from(data: List<List<T>>): Array2D<T> =
            Array2D(data.map { it.toTypedArray() }.toTypedArray())

        fun ofChars(height: Int, width: Int, init: Char): Array2D<Char> =
            ofChars(height, width) { _, _ -> init }

        fun ofChars(height: Int, width: Int, init: (Int, Int) -> Char): Array2D<Char> =
            Array2D(Array(height) { i -> Array(width) { j -> init(i, j) } })

        fun ofInts(height: Int, width: Int, init: Int): Array2D<Int> =
            Array2D(Array(height) { Array(width) { init } })

        fun ofBooleans(height: Int, width: Int, init: Boolean): Array2D<Boolean> =
            Array2D(Array(height) { Array(width) { init } })

        inline fun <reified T> of(height: Int, width: Int, init: () -> T): Array2D<T> =
            of(height, width) { _, _ -> init() }

        inline fun <reified T> of(height: Int, width: Int, init: (Int, Int) -> T): Array2D<T> =
            Array2D(Array(height) { i -> Array(width) { j -> init(i, j) } })
    }
}

fun Array2D<Char>.toAsciiArt(backgroundChar: Char): String {
    val linesWithSpaces = this
        .rows
        .map {
            check(backgroundChar == ' ' || ' ' !in it)
            it.joinToString("").replace(backgroundChar, ' ').trimEnd()
        }
        .dropWhile { it.isEmpty() }
        .dropLastWhile { it.isEmpty() }
        .joinToString("\n")
        .trimIndent()
        .lines()

    val width = linesWithSpaces.maxOf { it.length }
    val rectangularLines = linesWithSpaces.map { it.padEnd(width) }

    return rectangularLines.joinToString("\n") {
        assert(backgroundChar == ' ' || backgroundChar !in it)
        it.replace(' ', backgroundChar)
    }
}

fun Array2D<Char>.toAsciiArt(): String =
    // Some heuristic.
    toAsciiArt(this.row(0).groupingBy { it }.eachCount().maxBy { it.value }.key)

fun List<Char>.asString(): String =
    String(toCharArray())
