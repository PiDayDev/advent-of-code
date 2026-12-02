package y26

private const val DAY = "02"

private const val LOOP = "roygbv"

private data class Pointer(val pattern: String = LOOP, val currentPos: Int = 0, val cost: Int = 0) {
    fun next(c: Char): Pointer {
        val search = pattern.repeat(2)
        val goal = search.indexOf(c, currentPos + 1)
        val dist = goal - currentPos
        return copy(currentPos = goal % pattern.length, cost = cost + dist)
    }
}

private fun String.execute(): Pointer = fold(Pointer()) { pointer, char ->
    pointer.next(char)
}

fun main() {

    fun part1(program: String) = program.execute().cost

    fun part2(program: String): Int {
        fun score(char: Char): Int = LOOP.indexOf(char).takeIf { it > 0 } ?: 99
        return program.toList()
            .sortedByDescending { score(it) }
            .joinToString("")
            .execute()
            .cost
    }

    val program = readInput("Day$DAY").first()
    println(part1(program))
    println(part2(program))
}
