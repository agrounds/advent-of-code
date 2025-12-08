package com.groundsfam.advent.y2025.d07

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.grids.Grid
import com.groundsfam.advent.grids.readGrid
import com.groundsfam.advent.points.Point
import com.groundsfam.advent.timed
import kotlin.io.path.div

fun countSplits(grid: Grid<Char>): Int {
    var splits = 0
    var beams = setOf(grid.getRow(0).indexOf('S'))
    (1 until grid.numRows).forEach { y ->
        val nextBeams = mutableSetOf<Int>()
        beams.forEach { x ->
            if (grid[Point(x, y)] == '^') {
                splits++
                nextBeams.addAll(listOf(x - 1, x + 1))
            } else {
                nextBeams.add(x)
            }
        }
        beams = nextBeams
    }

    return splits
}


fun countTimelines(grid: Grid<Char>): Long {
    // map from x coord of the current row to number of timelines the tachyon ended up there
    var timelines: Map<Int, Long> = mapOf(grid.getRow(0).indexOf('S') to 1)
    (1 until grid.numRows).forEach { y ->
        val nextTimelines = mutableMapOf<Int, Long>()
        timelines.forEach { (x, n) ->
            if (grid[Point(x, y)] == '^') {
                listOf(x - 1, x + 1).forEach { x2 ->
                    nextTimelines.merge(x2, n) { old, new -> old + new }
                }
            } else {
                nextTimelines.merge(x, n) { old, new -> old + new }
            }
        }
        timelines = nextTimelines
    }
    return timelines.values.sum()
}


fun main() = timed {
    val grid = (DATAPATH / "2025/day07.txt").readGrid()
    println("Part one: ${countSplits(grid)}")
    println("Part two: ${countTimelines(grid)}")
}
