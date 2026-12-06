package utils

class Graph<V> {
    val vertices = mutableSetOf<V>()
    val edges = mutableMapOf<V, MutableSet<V>>()

    fun addEdge(src: V, dst: V) {
        vertices += src
        vertices += dst
        edges.getOrPut(src) { mutableSetOf() } += dst
        edges.getOrPut(dst) { mutableSetOf() } += src
    }
}
