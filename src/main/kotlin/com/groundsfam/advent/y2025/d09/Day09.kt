package com.groundsfam.advent.y2025.d09

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.Direction
import com.groundsfam.advent.except
import com.groundsfam.advent.max
import com.groundsfam.advent.min
import com.groundsfam.advent.points.Edge
import com.groundsfam.advent.points.HEdge
import com.groundsfam.advent.points.Point
import com.groundsfam.advent.points.VEdge
import com.groundsfam.advent.points.edge
import com.groundsfam.advent.rangeIntersect
import com.groundsfam.advent.timed
import kotlin.io.path.div
import kotlin.io.path.readLines
import kotlin.math.abs


fun rectArea(p1: Point, p2: Point): Long =
    (abs(p1.x - p2.x) + 1).toLong() * (abs(p1.y - p2.y) + 1)

fun extEdges(redTiles: List<Point>): Set<Edge> {
    var points = redTiles

    fun edgeAt(i: Int): Edge = edge(
        points[i.mod(points.size)],
        points[(i+1).mod(points.size)]
    )!!

    // reverse points list if necessary to ensure it's oriented clockwise
    run {
        // index of a topmost point
        val s = redTiles.indices.minBy { redTiles[it].y }
        // if already oriented clockwise, the horizontal edge with s as endpoint
        // will point right
        val isCw = listOf(edgeAt(s-1), edgeAt(s)).any { (it as? HEdge)?.dir == Direction.RIGHT }
        if (!isCw) points = points.asReversed()
    }

    val hEdges = mutableMapOf<Int, MutableSet<IntRange>>()
    val vEdges = mutableMapOf<Int, MutableSet<IntRange>>()
    points.indices.forEach { i ->
        when (val e = edgeAt(i)) {
            is HEdge -> {
                hEdges[e.y] = (hEdges[e.y] ?: mutableSetOf()).also { it.add(e.xs) }
            }
            is VEdge -> {
                vEdges[e.x] = (vEdges[e.x] ?: mutableSetOf()).also { it.add(e.ys) }
            }
        }
    }

    return points.indices.flatMapTo(mutableSetOf()) { i ->
        when (val e = edgeAt(i)) {
            is HEdge -> {
                val (y, xs, dir) = e
                val y1 =
                    if (dir == Direction.RIGHT) y - 1
                    else y + 1
                val xs1 = if (dir == Direction.RIGHT) {
                    val a =
                        if ((edgeAt(i-1) as VEdge).dir == Direction.DOWN) xs.first + 1
                        else xs.first
                    val b =
                        if ((edgeAt(i+1) as VEdge).dir == Direction.UP) xs.last - 1
                        else xs.last
                    if (a <= b) a..b else null
                } else { // dir = LEFT
                    val a =
                        if ((edgeAt(i+1) as VEdge).dir == Direction.DOWN) xs.first + 1
                        else xs.first
                    val b =
                        if ((edgeAt(i-1) as VEdge).dir == Direction.UP) xs.last - 1
                        else xs.last
                    if (a <= b) a..b else null
                }
                val intEdges = hEdges[y1] ?: emptySet()
                intEdges
                    .fold(listOfNotNull(xs1)) { xsList, intXs ->
                        xsList.flatMap { it.except(intXs) }
                    }
                    .mapTo(mutableSetOf()) { HEdge(y1, it, dir) }
            }
            is VEdge -> {
                val (x, ys, dir) = e
                val x1 =
                    if (dir == Direction.DOWN) x + 1
                    else x - 1
                val ys1 = if (dir == Direction.DOWN) {
                    val a =
                        if ((edgeAt(i-1) as HEdge).dir == Direction.LEFT) ys.first + 1
                        else ys.first
                    val b =
                        if ((edgeAt(i+1) as HEdge).dir == Direction.RIGHT) ys.last - 1
                        else ys.last
                    if (a <= b) a..b else null
                } else { // dir = UP
                    val a =
                        if ((edgeAt(i+1) as HEdge).dir == Direction.LEFT) ys.first + 1
                        else ys.first
                    val b =
                        if ((edgeAt(i-1) as HEdge).dir == Direction.RIGHT) ys.last - 1
                        else ys.last
                    if (a <= b) a..b else null
                }
                val intEdges = vEdges[x1] ?: emptySet()
                intEdges
                    .fold(listOfNotNull(ys1)) { ysList, intYs ->
                        ysList.flatMap { it.except(intYs) }
                    }
                    .mapTo(mutableSetOf()) { VEdge(x1, it, dir) }
            }
        }
    }
}

fun maxRectArea(redTiles: List<Point>, partTwo: Boolean): Long {
    val edges =
        if (partTwo) extEdges(redTiles)
        else emptySet()
    return (0 until redTiles.size - 1).maxOf { i ->
        (i + 1 until redTiles.size).maxOf { j ->
            val p1 = redTiles[i]
            val p2 = redTiles[j]
            val rectXs = min(p1.x, p2.x)..max(p1.x, p2.x)
            val rectYs =  min(p1.y, p2.y)..max(p1.y, p2.y)
            val hitsEdge = edges.any { e ->
                when (e) {
                    is HEdge -> {
                        val (y, xs) = e
                        y in rectYs && xs.rangeIntersect(rectXs) != null
                    }
                    is VEdge -> {
                        val (x, ys) = e
                        x in rectXs && ys.rangeIntersect(rectYs) != null
                    }
                }
            }
            if (hitsEdge) 0
            else rectArea(p1, p2)
        }
    }
}

fun main() = timed {
    val redTiles = (DATAPATH / "2025/day09.txt")
        .readLines()
        .map {
            val [x, y] = it.split(",")
            Point(x.toInt(), y.toInt())
        }
    println("Part one: ${maxRectArea(redTiles, false)}")
    println("Part two: ${maxRectArea(redTiles, true)}")
}
