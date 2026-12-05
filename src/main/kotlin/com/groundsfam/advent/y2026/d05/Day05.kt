package com.groundsfam.advent.y2026.d05

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.timed
import kotlin.io.path.div
import kotlin.io.path.readText


data class Button(val op: String?, val a: Int?, val b: Int?) {
    fun eval(curr: Int): Int {
        val next = when (op) {
            null -> curr * 10 + a!!
            "*" -> curr * a!!
            "/" -> curr / a!!
            "->" -> curr.toString()
                .replace(a!!.digitToChar(), b!!.digitToChar())
                .toInt()
            "oct" -> curr.toString(8).toInt()
            "bksp" -> curr / 10
            else -> throw RuntimeException("Unsupported op $op")
        }
        return if (next > 9999) curr else next
    }
}

// for whatever reason, my input had only single digit As and Bs
fun parseButton(raw: String): Button? = when {
    raw in setOf("oct", "bksp") -> Button(raw, null, null)
    raw[0] in setOf('*', '/') -> Button(
        raw.substring(0..0),
        raw[1].digitToInt(),
        null,
    )
    raw.length == 4 && raw.substring(1..2) == "->" -> Button(
        "->",
        raw[0].digitToInt(),
        raw[3].digitToInt(),
    )
    raw.length == 1 -> Button(null, raw[0].digitToInt(), null)
    else -> null
}

data class State(val curr: Int, val numPresses: Int)

fun possibleNums(buttons: List<Button>, limited: Boolean): Long {
    val nums = mutableSetOf<Long>()
    val queue = ArrayDeque<State>()
    val limit = if (limited) 3 else Int.MAX_VALUE
    queue.add(State(0, limit))

    while (queue.isNotEmpty()) {
        val (curr, numPresses) = queue.removeFirst()
        if (nums.add(curr.toLong()) && numPresses > 0) {
            buttons.forEach { b ->
                queue.add(State(b.eval(curr), numPresses - 1))
            }
        }
    }

    return nums.sum()
}

fun main() = timed {
    val buttons = (DATAPATH / "2026/day05.txt").readText().trim()
        .split(" ")
        .mapNotNull { raw ->
            raw
                .takeIf { it.first() == '[' && it.last() == ']' }
                ?.let { it.substring(1..(it.length - 2)) }
                ?.let(::parseButton)
        }
    println("Part one: ${possibleNums(buttons, true)}")
    println("Part two: ${possibleNums(buttons, false)}")
}
