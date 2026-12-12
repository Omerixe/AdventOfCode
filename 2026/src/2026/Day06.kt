package `2026`

import java.io.File
import kotlin.math.sqrt

const val dummy = false

val dummyIdCoordinates = listOf(
    Pair(20, 11),
    Pair(22, 10),
    Pair(20, 12),
)
const val dummySearchId = 7

val realIdCoordinates = listOf(
    Pair(30, 47),
    Pair(59, 29),
    Pair(35, 56),
)
const val realSearchid = 2026

val idCoordinates = if (dummy) dummyIdCoordinates else realIdCoordinates
val searchId = if (dummy) dummySearchId else realSearchid

fun main() {

    val inputs = if (dummy) {
        File(ClassLoader.getSystemResource("2026/dummy06.txt").toURI()).readLines()
    } else {
        File(ClassLoader.getSystemResource("2026/input06.txt").toURI()).readLines()
    }

    Day06.part1(inputs)
    Day06.part2(inputs)
}

object Day06 {
    fun part1(input: List<String>) {
        //1463-434,945,835
        val grid = mutableMapOf<Int, List<Int>>()
        input.map { line ->
            val split = line.split("-")
            val first = split.first().toInt()
            val others = split.last().split(",").map { it.toInt() }
            grid[first] = grid.getOrDefault(first, mutableListOf()).plus(others)
            others.forEach {
                grid[it] = grid.getOrDefault(it, mutableListOf()).plus(first)
            }
        }
        val corners = grid.entries.filter { it.value.size == 2 }
        val allEnclosedEntries = grid.entries.filter { it.value.size == 4 }
        val result = allEnclosedEntries.filter { entry -> bfs(grid, entry.key, corners.map { it.key }) }
        // find the shortest path to each corner per enclosed entry
        // the one where all 4 paths are the same length is in the middle
        println(result.first().key)
    }

    private fun bfs(all: Map<Int, List<Int>>, start: Int, end: List<Int>): Boolean {
        val visited = mutableListOf<Int>()
        val queue = mutableSetOf(start)
        while (queue.isNotEmpty()) {
            val thisRound = queue.map { it } // make a copy
            queue.removeAll(thisRound.toSet()) // remove all entries from the queue
            thisRound.forEach { node ->
                visited.add(node) // mark this node as visited
                val others = all[node]
                others?.forEach { toVisit ->
                    // filter out those nodes where we already visited
                    if (!visited.contains(toVisit)) {
                        queue.add(toVisit) // add node for visit next round
                    }
                }
            }
            // check if all 4 nodes are in the toVisit list then we found the middle node
            if (queue.containsAll(end)) {
                return true
            } else if (queue.intersect(end.toSet()).isNotEmpty()) {
                // check if one is matching, then we for sure are not in the middle
                return false
            }
        }
        return false
    }


    fun part2(input: List<String>) {
        val grid = mutableMapOf<Int, List<Int>>()
        input.map { line ->
            val split = line.split("-")
            val first = split.first().toInt()
            val others = split.last().split(",").map { it.toInt() }
            grid[first] = grid.getOrDefault(first, mutableListOf()).plus(others)
            others.forEach {
                grid[it] = grid.getOrDefault(it, mutableListOf()).plus(first)
            }
        }
        val corners = grid.entries.filter { it.value.size == 2 }
        val size = sqrt(grid.size.toDouble()).toInt()

        // Create all possible maps by starting from a different corner and with different x and y nodes
        val allMaps = corners.flatMap { corner ->
            val mapOne = createMap(size, corner, corner.value[0], corner.value[1], grid)
            val mapTwo = createMap(size, corner, corner.value[1], corner.value[0], grid)
            listOf(mapOne, mapTwo)
        }

        // find the index of the right map
        val rightMapIndex = allMaps.mapIndexed { index, map -> Pair(checkMap(map), index) }.first { it.first }.second
        // get the right map
        val rightMap = allMaps[rightMapIndex]
        // calculate the diff to calculate coordinates again because we did not return them before
        val id1 = rightMap.filter { it.value == 1 }.entries.first()
        val diffX = idCoordinates[0].first - id1.key.first
        val diffY = idCoordinates[0].second - id1.key.second
        // find the coordinates of the searched ID
        val findSearchId = rightMap.filter { it.value == searchId }.entries.first()
        // Attention, I used (x,y) and the puzzle uses (y,x) so we need to shuffle the result
        println("${findSearchId.key.second + diffY},${findSearchId.key.first + diffX}")
    }

    /*
       Check the given ID 1,2,3 coordinates with the input map to see if their differences
       match and we found the right map to continue with
     */
    private fun checkMap(map: Map<Pair<Int, Int>, Int>): Boolean {
        val diffs = idCoordinates.mapIndexed { index, coord ->
            val id = map.filter { it.value == index + 1 }.entries.first()
            val diffX = coord.first - id.key.first
            val diffY = coord.second - id.key.second
            Pair(diffX, diffY)
        }
        return diffs.map { it.first }.groupBy { it }.size == 1
                && diffs.map { it.second }.groupBy { it }.size == 1
    }

    private fun createMap(
        size: Int,
        firstElement: MutableMap.MutableEntry<Int, List<Int>>,
        firstDown: Int,
        firstRight: Int,
        grid: MutableMap<Int, List<Int>>
    ): MutableMap<Pair<Int, Int>, Int> {
        val map = mutableMapOf<Pair<Int, Int>, Int>()
        (0 until size).forEach { y ->
            (0 until size).forEach { x ->
                if (y == 0 && x == 0) {
                    map[Pair(x, y)] = firstElement.key
                } else if (y == 1 && x == 0) {
                    map[Pair(x, y)] = firstDown
                } else if (y == 0) { // first line is special
                    if (x == 1) { // this is the firstRight from above
                        map[Pair(x, y)] = firstRight
                    } else if (x == size - 1) {
                        // check the entry from before for the options
                        val lastId = map[Pair(x - 1, y)]
                        val beforeLastId = map[Pair(x - 2, y)]
                        val options = grid[lastId]
                        val rest = options?.filter { grid[it]?.size == 2 && it != beforeLastId }
                        map[Pair(x, y)] = rest?.first() ?: -1
                    } else {
                        // check the entry from before for the options
                        val lastId = map[Pair(x - 1, y)]
                        val beforeLastId = map[Pair(x - 2, y)]
                        val options = grid[lastId]
                        val rest = options?.filter { grid[it]?.size == 3 && it != beforeLastId }
                        map[Pair(x, y)] = rest?.first() ?: -1
                    }
                } else {
                    if (x == 0 && y == size - 1) {
                        val topId = map[Pair(x, y - 1)]
                        val beforeTopId = map[Pair(x, y - 2)]
                        val options = grid[topId]
                        val rest = options?.filter { grid[it]?.size == 2 && it != beforeTopId }
                        map[Pair(x, y)] = rest?.first() ?: -1
                    } else if (x == 0) { // first Element on each line is special
                        val topId = map[Pair(x, y - 1)]
                        val beforeTopId = map[Pair(x, y - 2)]
                        val options = grid[topId]
                        val rest = options?.filter { grid[it]?.size == 3 && it != beforeTopId }
                        map[Pair(x, y)] = rest?.first() ?: -1
                    } else if (x == size - 1 && y == size - 1) {
                        // check the entry from before for the options
                        val lastId = map[Pair(x - 1, y)]
                        val beforeLastId = map[Pair(x - 2, y)]
                        val options = grid[lastId]
                        val rest = options?.filter { grid[it]?.size == 2 && it != beforeLastId }
                        map[Pair(x, y)] = rest?.first() ?: -1
                    } else {
                        val lastId = map[Pair(x - 1, y)]
                        val beforeLastId = map[Pair(x - 2, y)]
                        val lastDiagId = map[Pair(x - 1, y - 1)]
                        val topId = map[Pair(x, y - 1)]
                        val options = grid[lastId]
                        val rest = options?.filter {
                            it != beforeLastId &&
                                    it != lastDiagId
                                    && grid[it]?.contains(topId) == true
                        }
                        map[Pair(x, y)] = rest?.first() ?: -1
                    }
                }
            }
        }
        return map
    }


}
