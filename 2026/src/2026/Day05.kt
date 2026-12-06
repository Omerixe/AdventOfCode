package `2026`

import java.io.File

fun main() {
    val inputs = File(ClassLoader.getSystemResource("2026/dummy05.txt").toURI()).readLines()

    //val inputs = File(ClassLoader.getSystemResource("2026/input05.txt").toURI()).readLines()

    // Sample [9] [*9] [/2] [1->9] [oct] [bksp]
    val sampleOperations = listOf<Operation>(
        Operation({ (it.toString() + "9").toLong() }, "[9]"),
        Operation({ it * 9 }, "[*9]"),
        Operation({ if (it != 0L) it / 2 else 0 }, "[/2]"),
        Operation({ it.toString().replace('1', '9').toLong() }, "[1->9]"),
        Operation({ Integer.toOctalString(it.toInt()).toLong() }, "[oct]"),
        Operation({ if (it.toString().length == 1) 0 else it.toString().dropLast(1).toLong() }, "[bksp]")
    )

    // Real [1->9] [oct] [*9] [3] [0->9] [bksp] [/2] [*8] [7]
    val realOperations = listOf<Operation>(
        Operation({ it.toString().replace('1', '9').toLong() }, "[1->9]"),
        Operation({ Integer.toOctalString(it.toInt()).toLong() }, "[oct]"),
        Operation({ it * 9 }, "[*9]"),
        Operation({ (it.toString() + "3").toLong() }, "[3]"),
        Operation({ it.toString().replace('0', '9').toLong() }, "[0->9]"),
        Operation({ if (it.toString().length == 1) 0 else it.toString().dropLast(1).toLong() }, "[bksp]"),
        Operation({ if (it != 0L) it / 2 else 0 }, "[/2]"),
        Operation({ it * 8 }, "[*8]"),
        Operation({ (it.toString() + "7").toLong() }, "[7]"),
    )
    Day05.part1(realOperations)
    Day05.part2(realOperations)
}

/**
 * This class with toString was only used for debugging purposes
 */
class Operation(val op: (Long) -> Long, private val description: String) {
    operator fun invoke(input: Long): Long {
        return op(input)
    }

    override fun toString() = description
}

object Day05 {
    fun part1(operations: List<Operation>) {
        val singleOp = operations.map { listOf(it) }
        val doubleOp = operations.flatMap { op1 ->
            operations.map { op2 ->
                listOf(op1, op2)
            }
        }
        val tripeOp = operations.flatMap { op1 ->
            operations.flatMap { op2 ->
                operations.map { op3 ->
                    listOf(op1, op2, op3)
                }
            }
        }
        val possibleOperations = singleOp + doubleOp + tripeOp
        val result = possibleOperations.map {
            it.fold(0L) { acc, op ->
                val result = op(acc)
                op(acc)
            }
        }
        println(result.toSet().sum())
    }

    fun part2(operations: List<Operation>) {
        val validNumberSet = mutableSetOf(0L)
        var sizeBefore = 0
        while (validNumberSet.size != sizeBefore) {
            sizeBefore = validNumberSet.size
            operations.forEach { operation ->
                val newList = validNumberSet.map { it }
                newList.forEach { oldValue ->
                    val newValue = operation(oldValue)
                    if (newValue.toString().length <= 4) {
                        validNumberSet.add(newValue)
                    }
                }
            }
        }
        println(validNumberSet.sum())
    }


}
