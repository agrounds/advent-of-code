package com.groundsfam.advent.points

import com.groundsfam.advent.Direction

sealed interface Edge
data class HEdge(val y: Int, val xs: IntRange, val dir: Direction) : Edge
data class VEdge(val x: Int, val ys: IntRange, val dir: Direction) : Edge

// horizontal or vertical directed edge from a to b
fun edge(a: Point, b: Point): Edge? = when {
    a.y == b.y -> {
        if (a.x <= b.x) HEdge(a.y, a.x..b.x, Direction.RIGHT)
        else HEdge(a.y, b.x..a.x, Direction.LEFT)
    }
    a.x == b.x -> {
        if (a.y <= b.y) VEdge(a.x, a.y..b.y, Direction.DOWN)
        else VEdge(a.x, b.y..a.y, Direction.UP)
    }
    else -> null
}
