package `2026`

import java.io.File

fun main() {
    //val inputs = File(ClassLoader.getSystemResource("2026/dummy01.txt").toURI()).readLines()

    val inputs = File(ClassLoader.getSystemResource("2026/input01.txt").toURI()).readLines()

    Day01.part1(inputs)
    Day01.part2(inputs)
}

object Day01 {
    fun part1(input: List<String>) {
        val result = input.map { it.toLong() }
            .groupBy { it }
            .entries.sortedByDescending { entry -> entry.value.size }
            .take(3)
            .fold(1L) { acc, entry -> acc * entry.key }
        println(result)
    }

    fun part2(input: List<String>) {
        val result = input.map { it.toLong() }
            .groupBy { it }
            .entries.sortedBy { entry -> entry.value.size }
            .take(3)
            .fold(1L) { acc, entry -> acc * entry.key }
        println(result)
    }


}
