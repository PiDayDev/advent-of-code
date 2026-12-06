package y26

import y26.Direction.*
import y26.WireGraph.Companion.fromEdges

private const val DAY = "06"

private typealias Node = Int

private val clockwise = listOf(N, E, S, W)

private class WireGraph {
    private val nodes = mutableSetOf<Node>()
    private val adjacencyMap: MutableMap<Node, MutableSet<Node>> = mutableMapOf()

    fun nodes() = nodes.toSet()

    private fun addEdges(string: String) {
        val (from, tos) = string.split("-")
        tos.split(",").forEach { to ->
            addEdge(from.toInt(), to.toInt())
        }
    }

    private fun addEdge(from: Node, to: Node) {
        nodes += from
        nodes += to
        adjacencyMap.getOrPut(from) { mutableSetOf() }.add(to)
        adjacencyMap.getOrPut(to) { mutableSetOf() }.add(from)
    }

    fun removeExternals() {
        removeNodes(getExternals())
    }

    private fun getExternals() = nodes.filter { countNeighbors(it) < 4 }.toSet()

    fun neighbors(node: Node): MutableSet<Node> = adjacencyMap[node]!!

    fun commonNeighbors(a: Node, b: Node) = neighbors(a).intersect(neighbors(b))

    private fun countNeighbors(node: Node) = neighbors(node).size

    private fun removeNodes(toRemove: Set<Node>) {
        nodes -= toRemove
        adjacencyMap -= toRemove
        adjacencyMap.values.forEach { it -= toRemove }
    }

    companion object {
        fun fromEdges(edges: List<String>) = WireGraph().also { graph ->
            edges.forEach(graph::addEdges)
        }

    }
}

private fun MutableList<Node>.addPair(a: Node, b: Node) {
    when {
        isEmpty() -> addAll(listOf(b, a))
        a in this && b in this -> {}
        first() == a -> addFirst(b)
        first() == b -> addFirst(a)
        last() == a -> addLast(b)
        last() == b -> addLast(a)
        else -> throw IllegalArgumentException("$a - $b can't be added")
    }
}

private class Grid(private val node2Pos: MutableMap<Node, Position> = mutableMapOf()) :
    Map<Node, Position> by node2Pos {
    private val pos2Node = mutableMapOf<Position, Node>()
    val xRange: IntRange
        get() = values.map { it.x }.sorted().let { it.first()..it.last() }
    val yRange: IntRange
        get() = values.map { it.y }.sorted().let { it.first()..it.last() }

    init {
        node2Pos.forEach { (n, p) -> pos2Node[p] = n }
    }

    operator fun set(node: Node, position: Position) {
        node2Pos[node] = position
        pos2Node[position] = node
    }

    operator fun get(pos: Position) = pos2Node[pos]

    fun startGrid(graph: WireGraph) {
        check(size == 1)
        keys.forEach { node ->
            val nodes = graph.neighbors(node)
            val order = mutableListOf<Node>()
            nodes.forEach { k ->
                nodes.forEach { kOther ->
                    if (kOther != k) {
                        val commonNeighbors = graph.commonNeighbors(k, kOther)
                        if (commonNeighbors.size == 2) {
                            order.addPair(k, kOther)
                        }
                    }
                }
            }
            order.zip(clockwise).forEach { (n, direction) ->
                this[n] = this[node]!! + direction
            }
        }
    }

    fun fillCorners(graph: WireGraph): Boolean {
        val tmp = mutableMapOf<Node, Position>()
        for (x in xRange) {
            for (y in yRange) {
                val pos = Position(x, y)
                val aroundPos = clockwise.map { pos + it }.intersect(values.toSet())
                if (pos !in values && aroundPos.size == 2) {
                    val (a, b) = aroundPos.mapNotNull { this[it] }
                    val cn: Set<Node> = graph.commonNeighbors(a, b) - keys
                    cn.singleOrNull()?.let { tmp[it] = pos }
                }
            }
        }
        tmp.forEach { (n, p) -> this[n] = p }
        return tmp.isNotEmpty()
    }

    fun extendFromSides(graph: WireGraph) {
        val tmp = mutableMapOf<Node, Position>()
        fun tryExtend(x: Int, y: Int) {
            val pos = Position(x, y)
            val aroundPos = clockwise.map { pos + it }.intersect(values.toSet())
            if (pos !in values && aroundPos.size == 1) {
                val p = this[aroundPos.single()]!!
                val n = graph.neighbors(p)
                if (n.count { it in keys } == 3) {
                    (n - keys).singleOrNull()?.let { tmp[it] = pos }
                }
            }
        }
        for (y in yRange) {
            tryExtend(xRange.first - 1, y)
            tryExtend(xRange.last + 1, y)
        }
        for (x in xRange) {
            tryExtend(x, yRange.first - 1)
            tryExtend(x, yRange.last + 1)
        }
        tmp.forEach { (n, p) -> this[n] = p }
    }

    override fun toString(): String {
        val b = StringBuilder()
        b.append("".padStart(4) + " | ")
        xRange.forEach { x ->
            b.append("$x".padStart(5))
        }
        val len = b.length
        b.appendLine()
        b.appendLine("-".repeat(len))
        yRange.forEach { y ->
            b.append("$y".padStart(4) + " | ")
            xRange.forEach { x ->
                val v = pos2Node[Position(x, y)] ?: "."
                b.append("$v".padStart(5))
            }
            b.appendLine()
        }
        return b.toString()
    }
}


fun main() {
    fun part1(graph: WireGraph): Int {
        while (graph.nodes().size > 1) {
            graph.removeExternals()
        }
        return graph.nodes().single()
    }

    fun part2(graph: WireGraph): String {
        val expected1 = Position(47, 30)
        val expected2 = Position(29, 59)
        val expected3 = Position(56, 35)

        val grid = Grid()
        grid[1] = expected1

        grid.startGrid(graph)
        while (grid.fillCorners(graph)) {
            grid.extendFromSides(graph)
        }

        val p2 = grid[2]!!
        val transform: (Position) -> Position = when {
            p2 == expected2 -> { q: Position -> q }
            p2.x == expected2.x && p2.y - expected1.y == expected1.y - expected2.y -> {/* flip y */ q: Position ->
                val dy = q.y - expected1.y
                q.copy(y = q.y - 2 * dy)
            }

            else -> throw NotImplementedError("Not my case")
        }

        val goal2 = transform(grid[2]!!)
        check(goal2 == expected2)

        val goal3 = transform(grid[3]!!)
        check(goal3 == expected3)

        val destination = transform(grid[2026]!!)
        return "${destination.x},${destination.y}"
    }

    val input = readInput("Day$DAY")

    println(part1(fromEdges(input)))
    println(part2(fromEdges(input)))
}
