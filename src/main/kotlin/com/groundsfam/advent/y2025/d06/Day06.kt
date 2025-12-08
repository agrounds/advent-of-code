package com.groundsfam.advent.y2025.d06

import com.groundsfam.advent.DATAPATH
import com.groundsfam.advent.timed
import kotlin.io.path.div
import kotlin.io.path.readLines

enum class Operation {
    PLUS,
    TIMES,
}

data class Problem(val nums: List<Long>, val op: Operation)

fun Problem.toAnswer(): Long = when (op) {
    Operation.PLUS -> nums.reduce { a, b -> a + b }
    Operation.TIMES -> nums.reduce { a, b -> a * b }
}

fun parsePartOne(lines: List<String>): List<Problem> {
    val nums = mutableListOf<List<Long>>()
    val ops = mutableListOf<Operation>()
    lines.forEach { line ->
        val parts = line.trim().split("\\s+".toRegex())
        if (parts.first() in setOf("+", "*")) {
            ops += parts.map {
                if (it == "+") Operation.PLUS else Operation.TIMES
            }
        } else {
            nums.add(parts.map { it.toLong() })
        }
    }
    return nums.first().indices.map { i ->
        Problem(
            nums.map { it[i] },
            ops[i]
        )
    }
}

fun parsePartTwo(lines: List<String>): List<Problem> {
    val nums = mutableMapOf<Int, Long>()
    lines.subList(0, lines.size - 1).forEach { line ->
        line.forEachIndexed { x, c ->
            if (c.isDigit()) {
                nums[x] = (nums[x] ?: 0) * 10 + (c - '0')
            }
        }
    }

    val problems = mutableListOf<Problem>()
    val lastLine = lines.last()
    lastLine.indices
        .filter { lastLine[it] in setOf('+', '*') }
        .forEach { x ->
            val opChar = lastLine[x]
            val op = if (opChar == '+') Operation.PLUS else Operation.TIMES
            val problemNums = mutableListOf<Long>()
            var x1 = x
            while (x1 in nums) {
                problemNums.add(nums[x1]!!)
                x1++
            }
            problems.add(Problem(problemNums, op))
        }
    return problems
}

fun main() = timed {
    val input = (DATAPATH / "2025/day06.txt").readLines()
    parsePartOne(input)
        .sumOf {
            it.toAnswer()
        }
        .also { println("Part one: $it") }
    parsePartTwo(input)
        .sumOf {
            it.toAnswer()
        }
        .also { println("Part two: $it") }
}
