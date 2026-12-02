package com.groundsfam.advent.y2026.d02

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.timed
import kotlin.io.path.div
import kotlin.io.path.readLines


private const val charOrder = "roygbv"

private fun charToCode(c: Char): Int =
    charOrder.indexOfFirst { it == c }
        .takeIf { it >= 0 }
        ?: throw RuntimeException("Invalid instruction $c")

private fun runProgram(program: List<Int>): Int {
    var pos = 0
    return program.sumOf { c ->
        when {
            c > pos -> c - pos
            else -> c - pos + 6
        }.also { pos = c }
    }
}

private fun runMaxProgram(program: List<Int>): Int {
    val counts = program.groupingBy { it }.eachCount()
    // do all red instructions first
    var steps = (counts[0] ?: 0) * 6
    // then do the rest, in reverse rainbow order
    var pos = 0
    (5 downTo 1).forEach { c ->
        val count = counts[c]
        if (count != null) {
            // steps to go from pos to c
            steps += (c - pos + 6) % 6
            // rest of steps repeatedly going from c to c
            steps += (count - 1) * 6
            pos = c
        }
    }
    return steps
}

fun main() = timed {
    val program = (DATAPATH / "2026/day02.txt").readLines()
        .first()
        .map(::charToCode)
    println("Part one: ${runProgram(program)}")
    println("Part two: ${runMaxProgram(program)}")
}
