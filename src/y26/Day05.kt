package y26

private const val DAY = "05"

interface Op {
    fun execute(value: Int): Int
}

class Multiply(val s: String) : Op {
    override fun execute(value: Int) = value * s.dropWhile { it == '*' }.toInt()
}

class Divide(val s: String) : Op {
    override fun execute(value: Int) = value / s.dropWhile { it == '/' }.toInt()
}

class Append(val s: String) : Op {
    override fun execute(value: Int) = when (value) {
        0 -> s.toInt()
        else -> "$value$s".toInt()
    }
}

class Replace(val s: String) : Op {
    override fun execute(value: Int): Int {
        val (x, y) = s.split("->")
        return "$value".replace(x, y).toInt()
    }
}

class Octal : Op {
    override fun execute(value: Int) = value.toString(8).toInt()
}

class Backspace : Op {
    override fun execute(value: Int) = value.toString().dropLast(1).toIntOrNull() ?: 0
}

fun String.parseToOp(): Op {
    val z = this.removeSurrounding("[", "]")
    return when {
        z.startsWith("*") -> Multiply(z)
        z.startsWith("/") -> Divide(z)
        z.contains("->") -> Replace(z)
        z == "oct" -> Octal()
        z == "bksp" -> Backspace()
        else -> Append(z)
    }
}

fun main() {
    fun part1(ops: List<Op>): Int {
        val results = mutableSetOf<Int>()
        for(i in ops.indices) {
            val opi = ops[i]
            for(j in ops.indices) {
                val opj =ops[j]
                for(k in ops.indices) {
                val opk =ops[k]
                    results += opk.execute(opj.execute(opi.execute(0)))
                }
            }
        }
        return results.sum()
    }

    fun part2(ops: List<Op>): Int {
        val range = 0..9999
        val results = mutableSetOf<Int>()
        var current = setOf(0)
        while(current.isNotEmpty()) {
            val next = current.flatMap { number -> ops.map { op -> op.execute(number) } }
            current = next.filter { it in range }.toSet() - results
            results += current
        }
        return results.sum()
    }

    // test if implementation meets criteria from the description
    /* try {
         val testInput = readInput("Day${DAY}_test")
         check(part1(testInput) == 1)
     } catch (e: java.io.FileNotFoundException) {
         // no tests
     }*/

    val input = readInput("Day$DAY").joinToString("").split(" ")
        .map{ it.parseToOp() }
    println(part1(input))
    println(part2(input))
}
