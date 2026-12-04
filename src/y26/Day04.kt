package y26

private const val DAY = "04"

private const val CHARS = "roygbv"

private const val WILD = '?'

private fun String.canBeProducedBy(pattern: String) =
    zip(pattern.repeat(length)).all { (a, b) -> a == b || a == WILD || b == WILD }

private fun String.minPatternLength(): Int {
    val lettersCount = (toList().distinct() - WILD).size
    if (lettersCount <= 1) return 1
    (2..<length).forEach { len ->
        if (take(len).variantsFor(this).any { canBeProducedBy(it) })
            return len
    }
    return length
}

private fun String.variantsFor(s: String): Sequence<String> {
    val index = indexOf(WILD)
    return when {
        index < 0 -> sequenceOf(this)
        else -> CHARS
            .map { c -> take(index) + c + drop(index + 1) }
            .asSequence()
            .filter { s.canBeProducedBy(it) }
            .flatMap { it.variantsFor(s) }
    }
}

fun main() {
    fun part1(input: List<String>) = input.sumOf { it.minPatternLength() }
    fun part2(input: List<String>) = input.joinToString("").minPatternLength()

    val input = readInput("Day$DAY")
    println(part1(input))
    println(part2(input))
}
