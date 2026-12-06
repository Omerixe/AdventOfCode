package `2026`

import java.io.File

fun main() {
    //val inputs = File(ClassLoader.getSystemResource("2026/dummy04.txt").toURI()).readLines()

    val inputs = File(ClassLoader.getSystemResource("2026/input04.txt").toURI()).readLines()

    Day04.part1(inputs)
    Day04.part2(inputs)
}

object Day04 {
    fun part1(input: List<String>) {
        val result = input.sumOf { line ->
            //print(line)
            val option = line.groupBy { it }.map { it.key }
            if (option.size == 1 && option.first() == '?') {
                //println("-> 1")
                1
            } else if (option.size == 2 && option.contains('?')) {
                //println("-> 1")
                1
            } else if (option.filter { it != '?' }.size == line.length) {
                //println("-> ${line.length}")
                line.length
            } else {
                val optionSize = option.filter { it != '?' }.size
                val res = (optionSize until line.length).map { chunksize ->
                    val chunks = line.chunked(chunksize)
                    val pattern = chunks.first()
                    pattern.replaceWithValidOptionsBasedOnOriginal('?', line).map { subPattern ->
                        val correct = chunks.drop(1).fold(true) { acc, nextChunk ->
                            if (acc) {
                                var correct = true
                                nextChunk.forEachIndexed { index, currentChar ->
                                    correct = (correct && (currentChar == '?' || currentChar == subPattern[index]))
                                }
                                correct
                            } else {
                                false
                            }
                        }
                        if (correct) {
                            chunksize
                        } else {
                            line.length
                        }
                    }.minOf { it }
                }
                //println("-> ${res.minOf { it }}")
                res.minOf { it }
            }
        }
        println(result)
    }

    private fun String.replaceWithValidOptionsBasedOnOriginal(replace: Char, original: String): List<String> {
        val validOptions = original.groupBy { it }.map { it.key }.filter { it != '?' }
        return this.replaceCharWithOptions(replace, validOptions)
    }

    private fun String.replaceCharWithOptions(replace: Char, options: List<Char>): List<String> {
        val indexOfReplace = this.indexOfFirst { it == replace }
        if (indexOfReplace == -1) {
            return listOf(this)
        }
        return options.flatMap { option ->
            this.replaceFirst(replace, option).replaceCharWithOptions(replace, options)
        }
    }

    fun part2(input: List<String>) {
        val line = input.joinToString("")
        (1 until line.length).forEach outer@{ chunkSize ->
            line.chunked(chunkSize).transform().forEach { chunk ->
                if (chunk.groupBy { it }.entries.filter { it.key != '?' }.size > 1) {
                    return@outer
                }
            }
            println(chunkSize)
            return
        }
    }

    private fun List<String>.transform(): List<String> {
        return this.first().mapIndexed { columnIndex, _ ->
            this.mapNotNull { it.getOrNull(columnIndex) }.joinToString("")
        }
    }
}
