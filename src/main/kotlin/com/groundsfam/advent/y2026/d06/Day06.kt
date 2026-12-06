package com.groundsfam.advent.y2026.d06

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.grids.Grid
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
    val grid = mutableListOf<MutableList<Int>>()
    val corner = g.nodes().first { g.adjacents(it).size == 2 }
    val cornerAdj = g.adjacents(corner).toList()

    fun findEdge(i: Int): MutableList<Int> {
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

    return Grid(grid)
}

fun main() = timed {
    val graph = (DATAPATH / "2026/day06.txt").readLines()
        .let(::parseGraph)
    val grid = toGrid(graph)
    grid[grid.numRows / 2][grid.numCols / 2]
        .also { println("Part one: $it") }
}
