package com.groundsfam.advent.y2026.d06

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.grids.Grid
import com.groundsfam.advent.grids.flipY
import com.groundsfam.advent.grids.pointOfFirst
import com.groundsfam.advent.grids.toGrid
import com.groundsfam.advent.grids.turnCw
import com.groundsfam.advent.points.Point
import com.groundsfam.advent.timed
import kotlin.io.path.div
import kotlin.io.path.readLines


class Graph {
    private val _adjacents: MutableMap<Int, MutableSet<Int>> = mutableMapOf()

    fun addEdge(a: Int, b: Int) {
        _adjacents[a] = (_adjacents[a] ?: mutableSetOf()).also {
            it.add(b)
        }
        _adjacents[b] = (_adjacents[b] ?: mutableSetOf()).also {
            it.add(a)
        }
    }

    fun nodes(): Set<Int> = _adjacents.keys

    fun adjacents(a: Int): Set<Int> = _adjacents[a] ?: emptySet()
}

fun parseGraph(lines: List<String>): Graph {
    val g = Graph()
    lines.forEach { line ->
        val [rawA, rest] = line.split("-")
        val a = rawA.toInt()
        val bs = rest.split(",").map(String::toInt)
        bs.forEach { b ->
            g.addEdge(a, b)
        }
    }
    return g
}

fun toGrid(g: Graph): Grid<Int> {
    val grid = mutableListOf<List<Int>>()
    val corner = g.nodes().first { g.adjacents(it).size == 2 }
    val cornerAdj = g.adjacents(corner).toList()

    fun findEdge(i: Int): List<Int> {
        val edge = mutableListOf(corner)
        var next: Int? = cornerAdj[i]
        while (next != null) {
            edge.add(next)
            next = g.adjacents(next)
                // unique adjacent that is not already found, and is still on the edge
                // null when we get to the other corner
                .firstOrNull { it != edge[edge.size - 2]
                    && g.adjacents(it).size <= g.adjacents(next).size }
        }
        return edge
    }

    grid.add(findEdge(0))
    val firstCol = findEdge(1)
    (1 until firstCol.size).forEach { i ->
        val prevRow = grid.last()
        val row = mutableListOf(firstCol[i])
        (1 until prevRow.size).forEach { j ->
            // unique light that is adjacent to prev light of this row,
            // and the light directly above it from prevRow
            // and not equal to the one from prevRow
            val next = g.adjacents(row.last())
                .first { it != prevRow[j-1] && prevRow[j] in g.adjacents(it) }
            row.add(next)
        }
        grid.add(row)
    }

    return grid.toGrid()
}

// constraints:
//   1 is at (47,30)
//   2 is at (29,59)
//   3 is at (56,35)
// so  p2-p1 = (-18,29)
// and p3-p2 = (27,-24)
fun orient(grid: Grid<Int>): Grid<Int> {
    var grid = grid
    fun isOriented(): Boolean {
        val p1 = grid.pointOfFirst { it == 1 }
        val p2 = grid.pointOfFirst { it == 2 }
        val p3 = grid.pointOfFirst { it == 3 }
        return p2 - p1 == Point(-18, 29)
            && p3 - p2 == Point(27, -24)
    }

    // to orient, try rotating three times
    if (isOriented()) return grid
    repeat(3) {
        grid = grid.turnCw()
        if (isOriented()) return grid
    }
    // if that doesn't work, have to flip
    // and then rotate again
    grid = grid.flipY()
    if (isOriented()) return grid
    repeat(3) {
        grid = grid.turnCw()
        if (isOriented()) return grid
    }
    throw RuntimeException("Cannot orient grid")
}

fun main() = timed {
    val graph = (DATAPATH / "2026/day06.txt").readLines()
        .let(::parseGraph)
    val grid = toGrid(graph)
    grid[grid.numRows / 2][grid.numCols / 2]
        .also { println("Part one: $it") }
    val oriented = orient(grid)
    val offset = Point(47, 30) - oriented.pointOfFirst { it == 1 }
    val coords2026 = oriented.pointOfFirst { it == 2026 } + offset
    println("Part two: ${coords2026.x},${coords2026.y}")
}
