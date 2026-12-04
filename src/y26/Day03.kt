package y26

private const val DAY = "03"

private class Forest(val trees: Set<Position>) {
    private val sortedTrees = trees.sortedBy { it.y }.sortedBy { it.x }
    private val yToTrees: Map<Int, List<Position>> = sortedTrees.groupBy { it.y }

    fun countOrthogonalSquares() = trees.sumOf { countOrthogonalSquaresFrom(it) }

    private fun countOrthogonalSquaresFrom(p: Position): Int {
        val candidates = yToTrees[p.y].orEmpty().filter { it.x > p.x }
        return candidates.count { topRight ->
            val maxX = topRight.x
            val delta = maxX - p.x
            val maxY = p.y + delta
            Position(p.x, maxY) in trees && Position(maxX, maxY) in trees
        }
    }

    fun countAllSquares() = trees
        .flatMap { allSquaresFrom(it) }
        .distinct()
        .count()

    private fun allSquaresFrom(p: Position): List<Set<Position>> {
        val candidates = sortedTrees.dropWhile { it != p }.drop(1)
        val (x1, y1) = p
        return candidates.mapNotNull { p2 ->
            val (x2, y2) = p2
            val dx = x2 - x1
            val dy = y2 - y1
            val p3 = Position(x2 + dy, y2 - dx)
            val p4 = Position(x1 + dy, y1 - dx)
            val bool = p3 in trees && p4 in trees
            if (bool) {
                setOf(p, p2, p3, p4)
            } else null
        }.distinct()
    }
}

private fun List<String>.toForest(): Forest {
    val trees = mutableSetOf<Position>()
    forEachIndexed { y, row ->
        row.forEachIndexed { x, c ->
            if (c == '#')
                trees.add(Position(x, y))
        }
    }
    return Forest(trees)
}

fun main() {
    val input = readInput("Day$DAY").toForest()
    println(input.countOrthogonalSquares())
    println(input.countAllSquares())
}
