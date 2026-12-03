package com.groundsfam.advent.y2026.d03

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.grids.Grid
import com.groundsfam.advent.grids.maybeGet
import com.groundsfam.advent.grids.readGrid
import com.groundsfam.advent.points.Point
import com.groundsfam.advent.timed
import kotlin.io.path.div


// Using the ordering of `grid.pointIndices`, we know that
// p2 is either after p1 in the same row, or in a lower row.
// To avoid double-counting, we will require that p1->p2 be
// the unique side of the square which has direction in the
// lower right quadrant of the plane, or exactly positive
// horizontal, when oriented by taking the corners in
// clockwise order.
//
// This means, if dp = (dx, dy) = p2 - p1, then
// dx > 0 and dy >= 0.
//
// Using the ordering of `grid.pointIndices`, p2 is either later
// in the same row as p1 (so dy = 0, dx > 0), or p2 is in a lower
// row than p1 (so dy > 0). Thus it's sufficient to require that
// dx > 0.
fun numSquares(grid: Grid<Char>, includeRotated: Boolean = false): Int {
    val trees = grid.pointIndices.filter { grid[it] == '#' }
    return trees.indices.sumOf { i ->
        val p1 = trees[i]
        (i + 1 until trees.size).count { j ->
            val p2 = trees[j]
            (val dx = x, val dy = y) = p2 - p1
            // the p1->p2 arrow rotated 90deg clockwise
            val dpRot = Point(-dy, dx)
            val corners = setOf(p1 + dpRot, p2 + dpRot)
            when {
                // in part one, require dy = 0
                !includeRotated && dy > 0 -> false
                // in part two, check that p1->p2 has correct
                // direction to avoid double-counting
                dx <= 0 -> false
                // check all corners of this square are trees
                else -> corners.all { grid.maybeGet(it) == '#' }
            }
        }
    }
}

fun main() = timed {
    val grid = (DATAPATH / "2026/day03.txt").readGrid()
    println("Part one: ${numSquares(grid)}")
    println("Part two: ${numSquares(grid, includeRotated = true)}")
}
