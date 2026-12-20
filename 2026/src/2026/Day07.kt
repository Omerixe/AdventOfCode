package `2026`

import java.io.File
import kotlin.math.absoluteValue


fun main() {
    val dummy = false

    val inputs = if (dummy) {
        File(ClassLoader.getSystemResource("2026/dummy07.txt").toURI()).readLines()
    } else {
        File(ClassLoader.getSystemResource("2026/input07.txt").toURI()).readLines()
    }

    Day07.part1(inputs)
    Day07.part2(inputs)
}

object Day07 {

    fun part1(input: List<String>) {
        val operations = input.map { line ->
            line.transformLineToOperation()
        }
        val map = mutableMapOf<String, Pair<Int, Int>>()
        while (!map.contains("SHOVEL")) {
            operations.filter { !map.contains(it.name) }.forEach { operation ->
                when (operation) {
                    is Operation.Direct -> {
                        map[operation.name] = Pair(operation.x, operation.y)
                    }

                    is Operation.Between -> {
                        val from = map.entries.firstOrNull() { it.key == operation.from }
                        val to = map.entries.firstOrNull() { it.key == operation.to }
                        if (from != null && to != null) {
                            val diffX = from.value.first - to.value.first
                            val diffY = from.value.second - to.value.second
                            val newXCoord = from.value.first - (diffX / 2)
                            val newYCoord = from.value.second - (diffY / 2)
                            map[operation.name] = Pair(newXCoord, newYCoord)
                        }
                    }

                    is Operation.Difference -> {
                        val from = map.entries.firstOrNull() { it.key == operation.from }
                        from?.let {
                            val newXCoord = from.value.first + operation.diffX
                            val newYCoord = from.value.second + operation.diffY
                            map[operation.name] = Pair(newXCoord, newYCoord)
                        }
                    }
                }
            }
        }
        println("${map["SHOVEL"]!!.second},${map["SHOVEL"]!!.first}")
    }

    private sealed class Operation(open val name: String) {
        data class Direct(override val name: String, val x: Int, val y: Int) : Operation(name)
        data class Difference(override val name: String, val from: String, val diffX: Int, val diffY: Int) :
            Operation(name)

        data class Between(override val name: String, val from: String, val to: String) : Operation(name)
    }

    private fun String.transformLineToOperation(): Operation {
        return when {
            this.contains("at") -> {
                val blub = this.split(" is at ")
                val name = blub[0]
                val coords = blub[1].split(",").map { it.toInt() }
                Operation.Direct(name, coords[1], coords[0])
            }

            this.contains("from") -> {
                val regex = Regex("(\\w+) is (.\\d*),(.\\d*) from (\\w+)")
                val groups = regex.find(this)?.groups?.map { it?.value }
                Operation.Difference(groups?.get(1)!!, groups[4]!!, groups[3]?.toInt()!!, groups[2]?.toInt()!!)
            }

            this.contains("between") -> {
                val blub = this.split(" is between ")
                val name = blub[0]
                val others = blub[1].split(" and ")
                Operation.Between(name, others[0], others[1])
            }

            else -> {
                throw IllegalArgumentException()
            }
        }
    }

    fun part2(input: List<String>) {
        val operations = input.map { line ->
            line.transformLineToOperation()
        }
        val allNodesMentioned = allNodesMentioned(operations)
        val operationX = operations.find { it.name == "X" }!!
        val allOperationsAroundX = findAllOperationsConnectedToStartOperation(operationX, allNodesMentioned)
        val allNodesAroundX = allNodesMentioned(allOperationsAroundX.toList()).map { it.first }
        val equations = getEquationsFromOperations(allOperationsAroundX)

        val result = gaussianElimination(equations, allNodesAroundX.toSet(), "X")
        println("${result?.second!!},${result.first}")
    }

    private data class Equation(val coefficients: Map<String, Long>, val valueX: Long, val valueY: Long)

    private fun getEquationsFromOperations(operations: Set<Operation>): List<Equation> {
        return operations.map {
            when (it) {
                is Operation.Direct -> {
                    val coefficientMap = mapOf(
                        Pair(it.name, 1L),
                    )
                    Equation(coefficients = coefficientMap, valueX = it.x.toLong(), valueY = it.y.toLong())
                }

                is Operation.Difference -> {
                    val coefficientMap = mapOf(
                        Pair(it.name, 1L),
                        Pair(it.from, -1L)
                    )
                    Equation(coefficients = coefficientMap, valueX = it.diffX.toLong(), valueY = it.diffY.toLong())
                }

                is Operation.Between -> {
                    val coefficientMap = mapOf(
                        Pair(it.name, 2L),
                        Pair(it.from, -1L),
                        Pair(it.to, -1L)
                    )
                    Equation(coefficients = coefficientMap, valueX = 0L, valueY = 0L)
                }
            }
        }
    }

    private fun gaussianElimination(
        equations: List<Equation>,
        columns: Set<String>,
        search: String
    ): Pair<Long, Long>? {
        var columnIndex = -1
        val columnsList = columns.toList()
        val workingEquations = equations.toMutableList()

        // forward elimination
        for (pivotIndex in equations.indices) {
            // check how many non-zero rows the current column contains
            var rows = listOf<Pair<Int, Equation>>()
            while (rows.isEmpty() && columnIndex < columnsList.size - 1) {
                columnIndex++
                val currentCoefficient = columnsList[columnIndex]
                rows = workingEquations.mapIndexedNotNull { index, equation ->
                    if (index >= pivotIndex && equation.coefficients.contains(currentCoefficient)) {
                        Pair(index, equation)
                    } else null
                }
            }
            if (rows.isEmpty()) break
            val currentCoefficient = columnsList[columnIndex]
            // find best row to start with
            val startRow = rows.minByOrNull { it.second.coefficients[currentCoefficient]?.absoluteValue!! }

            // swap pivot line with this row
            val currentPivotRow = workingEquations[pivotIndex]
            workingEquations[pivotIndex] = startRow!!.second
            workingEquations[startRow.first] = currentPivotRow

            // now eliminate the coefficient in the following rows
            val newPivotRow = workingEquations[pivotIndex]
            (pivotIndex + 1 until workingEquations.size).forEach { workIndex ->
                eliminateEquation(
                    pivotRow = newPivotRow,
                    targetEquation = workingEquations[workIndex],
                    currentCoefficient = currentCoefficient
                )?.let { workingEquations[workIndex] = it }
            }
        }

        // backwards elimination
        (workingEquations.size - 1 downTo 0).forEach { pivotIndex ->
            val pivotRow = workingEquations[pivotIndex]
            if (pivotRow.coefficients.isEmpty()) return@forEach
            val lowestCoefficientIndex = pivotRow.coefficients.minOf { columnsList.indexOf(it.key) }
            val lowestCoefficient = columnsList[lowestCoefficientIndex]
            val allRowsWithCoefficient = (0 until pivotIndex).mapNotNull { rowIndex ->
                val equation = workingEquations[rowIndex]
                if (equation.coefficients.contains(lowestCoefficient)) Pair(rowIndex, equation) else null
            }
            allRowsWithCoefficient.forEach { (index, equation) ->
                eliminateEquation(pivotRow, equation, lowestCoefficient)?.let {
                    workingEquations[index] = it
                }
            }
        }

        // backwards substitution
        val solvedCoordinates = mutableMapOf<String, Pair<Long, Long>>()
        (workingEquations.size - 1 downTo 0).forEach { pivotIndex ->
            val pivotEquation = workingEquations[pivotIndex]
            // if all but one coefficient are in the solved list we can solve this equation
            val solvedCoefficients = pivotEquation.coefficients.keys.intersect(solvedCoordinates.keys)
            if (solvedCoefficients.size == pivotEquation.coefficients.size - 1) {
                val remainingCoefficient = (pivotEquation.coefficients.keys - solvedCoefficients).first()
                val remainingCoefficientValue = pivotEquation.coefficients[remainingCoefficient]!!
                val newX = solvedCoefficients.fold(pivotEquation.valueX) { valueX, coefficient ->
                    valueX - pivotEquation.coefficients[coefficient]!! * solvedCoordinates[coefficient]!!.first
                } / remainingCoefficientValue
                val newY = solvedCoefficients.fold(pivotEquation.valueY) { valueY, coefficient ->
                    valueY - pivotEquation.coefficients[coefficient]!! * solvedCoordinates[coefficient]!!.second
                } / remainingCoefficientValue
                solvedCoordinates[remainingCoefficient] = Pair(newX, newY)
            }
        }
        return solvedCoordinates[search]
    }

    private fun eliminateEquation(
        pivotRow: Equation,
        targetEquation: Equation,
        currentCoefficient: String
    ): Equation? {
        if (targetEquation.coefficients.contains(currentCoefficient)) {
            val p = pivotRow.coefficients[currentCoefficient]!!
            val t = targetEquation.coefficients[currentCoefficient]!!
            val changedPivotEquation = Equation(
                coefficients = pivotRow.coefficients.mapValues { it.value * t },
                valueX = pivotRow.valueX * t,
                valueY = pivotRow.valueY * t
            )
            val changedTargetEquation = Equation(
                coefficients = targetEquation.coefficients.mapValues { it.value * p },
                valueX = targetEquation.valueX * p,
                valueY = targetEquation.valueY * p
            )
            val newTargetCoefficients =
                (changedPivotEquation.coefficients.keys + changedTargetEquation.coefficients.keys).associateWith { coefficient ->
                    changedTargetEquation.coefficients.getOrDefault(
                        coefficient,
                        0L
                    ) - changedPivotEquation.coefficients.getOrDefault(coefficient, 0L)
                }
            return normalizeEquation(
                Equation(
                    coefficients = newTargetCoefficients.filter { it.value != 0L },
                    valueX = changedTargetEquation.valueX - changedPivotEquation.valueX,
                    valueY = changedTargetEquation.valueY - changedPivotEquation.valueY
                )
            )
        } else return null
    }

    private fun normalizeEquation(equation: Equation): Equation {
        val allNumbers = equation.coefficients.values + listOf(equation.valueX, equation.valueY)
        val divisor = gcd(allNumbers)
        return if (divisor > 1) {
            Equation(
                coefficients = equation.coefficients.mapValues { it.value / divisor },
                valueX = equation.valueX / divisor,
                valueY = equation.valueY / divisor
            )
        } else equation
    }


    private fun gcd(allNumbers: List<Long>): Long {
        return allNumbers.fold(0L) { acc, number -> gcd(a = acc, b = number) }
    }

    private fun gcd(a: Long, b: Long): Long {
        if (a == 0L) return b.absoluteValue
        if (b == 0L) return a.absoluteValue

        var newA = a
        var newB = b

        do {
            val h = newA % newB
            newA = newB
            newB = h
        } while (newB != 0L)

        return newA.absoluteValue
    }

    private fun allNodesMentioned(operations: List<Operation>): List<Pair<String, Operation>> {
        return operations.flatMap { operation ->
            when (operation) {
                is Operation.Direct -> {
                    listOf(Pair(operation.name, operation))
                }

                is Operation.Between -> {
                    listOf(
                        Pair(operation.name, operation),
                        Pair(operation.from, operation),
                        Pair(operation.to, operation)
                    )
                }

                is Operation.Difference -> {
                    listOf(
                        Pair(operation.name, operation),
                        Pair(operation.from, operation)
                    )
                }
            }
        }
    }


    private fun findAllOperationsConnectedToStartOperation(
        startOperation: Operation,
        allNodesMentioned: List<Pair<String, Operation>>
    ): Set<Operation> {
        val allOperationsAroundX = mutableSetOf(startOperation)
        var operationSize = 0
        while (allOperationsAroundX.size != operationSize) {
            operationSize = allOperationsAroundX.size
            allOperationsAroundX.map { it }.forEach { operation ->
                when (operation) {
                    is Operation.Between -> {
                        val start = allNodesMentioned.filter { it.first == operation.name }
                        val from = allNodesMentioned.filter { it.first == operation.from }
                        val to = allNodesMentioned.filter { it.first == operation.to }
                        start.forEach {
                            allOperationsAroundX.add(it.second)
                        }
                        from.forEach {
                            allOperationsAroundX.add(it.second)
                        }
                        to.forEach {
                            allOperationsAroundX.add(it.second)
                        }
                    }

                    is Operation.Direct -> {
                        // No-Op
                    }

                    is Operation.Difference -> {
                        val start = allNodesMentioned.filter { it.first == operation.name }
                        val from = allNodesMentioned.filter { it.first == operation.from }
                        start.forEach {
                            allOperationsAroundX.add(it.second)
                        }
                        from.forEach {
                            allOperationsAroundX.add(it.second)
                        }
                    }
                }

            }
        }
        return allOperationsAroundX
    }

}
