package com.groundsfam.advent.y2026.d04

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.timed
import kotlin.io.path.div
import kotlin.io.path.readLines


fun requiredInstructions(barcode: String): Int {
    loop@ for (len in 1..barcode.length) {
        val pattern: Array<Char?> = Array(len) { null }
        barcode.forEachIndexed { i, c ->
            if (c != '?') {
                pattern[i % len] = pattern[i % len] ?: c
                if (pattern[i % len] != c) {
                    continue@loop
                }
            }
        }
        return len
    }
    throw RuntimeException("No pattern found, this shouldn't happen!")
}

fun main() = timed {
    val barcodes = (DATAPATH / "2026/day04.txt").readLines()
    barcodes
        .sumOf(::requiredInstructions)
        .also { println("Part one: $it") }
    barcodes
        .joinToString("")
        .let(::requiredInstructions)
        .also { println("Part two: $it") }
}
