package com.groundsfam.advent.y2026.d01

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.timed
import kotlin.io.path.div
import kotlin.io.path.readLines


fun main() = timed {
    val ids = (DATAPATH / "2026/day01.txt").readLines().map(String::toInt)
    val sorted = ids.groupBy { it }
        .entries
        .sortedBy { it.value.size }
        .map { it.key }
    sorted
        .takeLast(3)
        .reduce { a, b -> a * b }
        .also { println("Part one: $it") }
    sorted
        .take(3)
        .reduce { a, b -> a * b }
        .also { println("Part two: $it") }
}
