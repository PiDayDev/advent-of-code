package y26

private const val DAY = "01"

fun main() {

    fun List<Int>.sortedByAscendingFrequency(): List<Int> = groupingBy { it }
        .eachCount()
        .asSequence()
        .sortedBy { (_, quantity) -> quantity }
        .map { (id) -> id }
        .toList()

    fun List<Int>.product( ) =fold(1) { acc, i -> acc * i }

    fun part1(ids: List<Int>): Int =
        ids.sortedByAscendingFrequency().takeLast(3).product()

    fun part2(ids: List<Int>): Int =
        ids.sortedByAscendingFrequency().take(3).product()

    val ids = readInput("Day$DAY").map { it.toInt() }

    println(part1(ids))
    println(part2(ids))
}

