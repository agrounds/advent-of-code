package com.groundsfam.advent.y2025.d08

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.points.*
import com.groundsfam.advent.timed
import kotlin.io.path.div
import kotlin.io.path.readLines


fun connectBoxes(boxes: List<Point3>): Pair<Long, Long> {
    // map from box # to circuit #
    // starts out as [0, 1, 2, 3, 4, ...] because each is its own circuit
    val boxToCircuit = Array(boxes.size) { it }
    // map from box # to previously nearest neighbors' box #s
    val prevNeighbors = Array(boxes.size) { mutableSetOf(it) }
    // map from box # to its current nearest neighbor's box #
    val neighbors = Array(boxes.size) { i ->
        boxes.indices.minBy { j ->
            if (i == j) Long.MAX_VALUE
            else (boxes[i] - boxes[j]).sq()
        }
    }
    var lastConnected = 0 to 0

    fun connect() {
        // find closest pair of boxes
        val a = neighbors.indices.minBy { i ->
            val j = neighbors[i]
            (boxes[i] - boxes[j]).sq()
        }
        val b = neighbors[a]
        if (boxToCircuit[a] != boxToCircuit[b]) {
            // merge circuits
            val newCN = boxToCircuit[a]
            val oldCN = boxToCircuit[b]
            boxToCircuit.indices.forEach { i ->
                if (boxToCircuit[i] == oldCN) {
                    boxToCircuit[i] = newCN
                }
            }
        }
        // update nearest neighbor bookkeeping
        prevNeighbors[a].add(b)
        prevNeighbors[b].add(a)
        listOf(a, b).forEach { i ->
            neighbors[i] = boxes.indices.minBy { j ->
                if (j in prevNeighbors[i]) Long.MAX_VALUE
                else (boxes[i] - boxes[j]).sq()
            }
        }
        lastConnected = a to b
    }

    repeat(1000) {
        connect()
    }

    val partOne = boxToCircuit
        .groupingBy { it }
        .eachCount()
        .values
        .sortedDescending()
        .take(3)
        .map(Int::toLong)
        .reduce(Long::times)

    while (boxToCircuit.any { it != boxToCircuit[0] }) {
        connect()
    }
    val partTwo = lastConnected.let { (a, b) ->
        boxes[a].x.toLong() * boxes[b].x.toLong()
    }

    return partOne to partTwo
}


fun main() = timed {
    val boxes = (DATAPATH / "2025/day08.txt").readLines().map { line ->
        val (a, b, c) = line.split(",")
        Point3(a.toInt(), b.toInt(), c.toInt())
    }
    val (partOne, partTwo) = connectBoxes(boxes)
    println("Part one: $partOne")
    println("Part two: $partTwo")
}
