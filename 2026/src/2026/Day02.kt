package `2026`

import java.io.File

fun main() {
    //val inputs = File(ClassLoader.getSystemResource("2026/dummy02.txt").toURI()).readLines()

    val inputs = File(ClassLoader.getSystemResource("2026/input02.txt").toURI()).readLines()

    Day02.part1(inputs)
    Day02.part2(inputs)
}

object Day02 {
    // roygbvroygbv
    // r -> o = 1
    // r -> y = 2
    // r -> v = 5
    // r -> r = 6
    // o -> r = 5
    // o -> g = 2
    fun part1(input: List<String>) {
        val distanceMap = createDistanceMap()
        val result = ("r" + input[0])
            .windowed(2)
            .map { fromTo -> Pair(fromTo[0], fromTo[1]) }
            .sumOf { fromTo -> distanceMap.getOrDefault(fromTo, 0) }
        println(result)
    }

    // rybryb -> rrbbyy
    fun part2(input: List<String>) {
        val distanceMap = createDistanceMap()
        val groups = input[0].groupBy { it }.map { entry -> Pair(entry.key, entry.value.size) }.toMap().toMutableMap()
        val newInput = (input[0]).fold(mutableListOf('r')) { acc, _ ->
            val distances = distanceMap.filter {
                it.key.first == acc.last() && groups.getOrDefault(it.key.second, 0) > 0
            }
            val nextEntry = distances.entries.sortedByDescending { it.value }[0]
            groups[nextEntry.key.second] = groups.getOrDefault(nextEntry.key.second, 0) - 1
            acc.add(nextEntry.key.second)
            acc
        }.drop(1)
        val result = ("r${newInput.joinToString("")}")
            .windowed(2)
            .map { fromTo -> Pair(fromTo[0], fromTo[1]) }
            .sumOf { fromTo -> distanceMap.getOrDefault(fromTo, 0) }
        println(result)
    }

    private fun createDistanceMap(): Map<Pair<Char, Char>, Int> {
        val colors = "roygbv"
        val doubleColors = colors + colors
        val distanceMap = colors.fold(mapOf<Pair<Char, Char>, Int>()) { acc, fromChar ->
            acc + colors.map { toChar ->
                val from = doubleColors.indexOfFirst { it == fromChar } + 1
                val to = doubleColors.takeLast(doubleColors.length - from).indexOfFirst { it == toChar }
                Pair(Pair(fromChar, toChar), to + 1)
            }.toMap()
        }
        return distanceMap
    }


}
