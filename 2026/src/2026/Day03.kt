package `2026`

import java.io.File

fun main() {
    //val inputs = File(ClassLoader.getSystemResource("2026/dummy03.txt").toURI()).readLines()

    val inputs = File(ClassLoader.getSystemResource("2026/input03.txt").toURI()).readLines()

    Day03.part1(inputs)
    Day03.part2(inputs)
}

object Day03 {
    fun part1(input: List<String>) {
        val checks = input.flatMapIndexed { y, line ->
            (2..input.first().length).flatMap { size ->
                val map = (0 until input.first().length).windowed(size).mapNotNull {
                    if (y + (size - 1) < input.first().length) {
                        listOf(it.first(), it.last(), y, y + (size - 1))
                    } else {
                        null
                    }
                }
                map
            }
        }
        val result = checks.map {
            input[it[0]][it[2]] == '#'
                    && input[it[0]][it[3]] == '#'
                    && input[it[1]][it[2]] == '#'
                    && input[it[1]][it[3]] == '#'
        }.count { it }
        println(result)
    }

    fun part2(input: List<String>) {
        val checks = input.flatMapIndexed { y, _ ->
            val maxLength = input.first().length
            (2..maxLength).flatMap { size ->
                val map = (0 until maxLength).windowed(size).flatMap {
                    (1 until size).map { rotation ->
                        // (x1, x2, x3, x4, y1, y2, y3, y4)
                        // (0,  1 ,  2,  3,  4,  5,  6,  7)
                        // (x1, y1) (x2, y2)
                        // (x3, y3) (x4, y4)
                        // rotate as often as distance (.) between x1 & x2

                        // x1, y1 -> +n right
                        val x1 = it.first() + rotation
                        val y1 = y
                        // x2, y2 -> +n down
                        val x2 = it.last()
                        val y2 = y + rotation
                        // x3, y3 -> -n up
                        val x3 = it.first()
                        val y3 = y + size - 1 - rotation
                        // x4, y4 -> -n left
                        val x4 = it.last() - rotation
                        val y4 = y + size - 1


                        if (
                            x1 in 0 until maxLength
                            && x2 in 0 until maxLength
                            && x3 in 0 until maxLength
                            && x4 in 0 until maxLength
                            && y1 in 0 until maxLength
                            && y2 in 0 until maxLength
                            && y3 in 0 until maxLength
                            && y4 in 0 until maxLength
                        ) {
                            listOf(x1, x2, x3, x4, y1, y2, y3, y4)
                        } else {
                            emptyList()
                        }
                    }
                }
                map
            }
        }.toSet().filter { it.isNotEmpty() }
        // (x1, x2, x3, x4, y1, y2, y3, y4)
        // (0,  1 ,  2,  3,  4,  5,  6,  7)
        val result = checks.map {
            input[it[0]][it[4]] == '#'
                    && input[it[1]][it[5]] == '#'
                    && input[it[2]][it[6]] == '#'
                    && input[it[3]][it[7]] == '#'
        }.count { it }
        println(result)
    }


}
