import kotlin.math.abs
import kotlin.math.sqrt

val inputLines = java.io.File("06_real.txt").readLines()

val unidirectionalEdges = inputLines.associate { line ->
	val origin = line.split("-")[0].toInt()
	val dests = line.split("-")[1].split(",").map { it.toInt() }
	origin to dests
}

// println(unidirectionalEdges)

val vertices = unidirectionalEdges.toList().flatMap { 
	listOf(it.first) + it.second
}.distinct()

val width = sqrt(vertices.size.toDouble())

println("${vertices.size} $width")

val edges = vertices.associate { vertex ->
	vertex to unidirectionalEdges.flatMap {
		val (origin, dests) = it
		if (origin == vertex) {
			dests
		} else if (vertex in dests) {
			listOf<Int>(origin)
		} else {
			emptyList<Int>()
		}
	}.toSet()
}

// println(edges)

// println(edges.toList().groupingBy { it.second.size }.eachCount())


// This really should be a loop
tailrec fun distancesToAll(vertex: Int, curDist: Int, visited: MutableMap<Int, Int>, frontier: List<Pair<Int, Int>>) {
	if (vertex in visited) {
		assert(curDist >= visited[vertex]!!)
		if (frontier.size == 0) {
			return
		}

		distancesToAll(frontier[0].first, frontier[0].second, visited, frontier.drop(1))
		return
	}

	visited[vertex] = curDist

	// println("$vertex $curDist $visited $frontier")

	val nextFrontier = frontier + edges[vertex]!!.map { it to curDist + 1 }
	val (nextVertex, nextDist) = nextFrontier[0]
	val trimmedFrontier = nextFrontier.drop(1)

	distancesToAll(nextVertex, nextDist, visited, trimmedFrontier)
}

val distancesFrom = vertices.associate { vertex ->
	val resultsMap = mutableMapOf<Int, Int>()
	distancesToAll(vertex, 0, resultsMap, emptyList())
	vertex to resultsMap
}

// println(distancesFrom)

val maxDistances = distancesFrom.mapValues { (origin, dests) ->
	dests.values.max()
}

// println(maxDistances)

val minMax = maxDistances.minBy { it.value }

println(minMax)


// val specialDistances = distancesFrom[7]!!
val specialDistances = distancesFrom[2026]!!

val distFrom1 = specialDistances[1]!!
val distFrom2 = specialDistances[2]!!
val distFrom3 = specialDistances[3]!!

println("$distFrom1 $distFrom2 $distFrom3")
// 
// val x1 = 11
// val y1 = 20
// val x2 = 10
// val y2 = 22
// val x3 = 12
// val y3 = 20

val x1 = 47
val y1 = 30
val x2 = 29
val y2 = 59
val x3 = 56
val y3 = 35

val boundary1 = (-distFrom1..distFrom1).toList().flatMap{ xTransform ->
	val yTransform = distFrom1 - abs(xTransform)
	val transformedX = x1 + xTransform
	if (yTransform == 0) {
		listOf(transformedX to y1)
	} else {
		listOf(transformedX to y1 + yTransform, transformedX to y1 - yTransform)
	}
}

// println(boundary1)

fun manhattanDist(x1: Int, y1: Int, x2: Int, y2: Int): Int {
	return abs(x1 - x2) + abs(y1 - y2)
}

val boundary2 = boundary1.filter { manhattanDist(it.first, it.second, x2, y2) == distFrom2 }

// println(boundary2)

val boundary3 = boundary2.filter { manhattanDist(it.first, it.second, x3, y3) == distFrom3 }

// Adversial case I think. Things line up on the diagonal 
println(boundary3)


val corners = edges.toList().mapNotNull { (origin, dests) -> 
	if (dests.size == 2) {
		origin
	} else {
		null
	}
}

println("corners $corners")


val sidesVertices = edges.toList().mapNotNull { (origin, dests) -> 
	if (dests.size == 3) {
		origin
	} else {
		null
	}
}


val distFromCorner0 = listOf(
	corners[1] to distancesFrom[corners[0]]!![corners[1]]!!,
	corners[2] to distancesFrom[corners[0]]!![corners[2]]!!,
	corners[3] to distancesFrom[corners[0]]!![corners[3]]!!,
)
val oppositeCorners = listOf(corners[0], distFromCorner0.maxBy { it.second }.first)
val contraCorners = corners.filter { !(it in oppositeCorners) }

println("$distFromCorner0, opposite $oppositeCorners, contra $contraCorners")

tailrec fun walkSide(vertex: Int, visited: MutableSet<Int>) {
	assert(!(vertex in visited))
	visited.add(vertex)

	val curEdges = edges[vertex]!!

	if (curEdges.size == 3) {
		val nextVertex = curEdges.find {
			val numEdges = edges[it]!!.size
			val isSide = numEdges == 3 || numEdges == 2
			val isNotVisited = !(it in visited)
			isSide && isNotVisited
		}!!

		walkSide(nextVertex, visited)
	}
}

val sides = oppositeCorners.flatMap { corner ->
	val sideSet1 = mutableSetOf<Int>(corner)
	walkSide(edges[corner]!!.elementAt(0), sideSet1)
	val sideSet2 = mutableSetOf<Int>(corner)
	walkSide(edges[corner]!!.elementAt(1), sideSet2)
	listOf(sideSet1.toList(), sideSet2.toList())
}

println("sides ${sides.map { it.size } }")

// p1 closest to origin point


val origin = corners.find { corner ->
	val dist1 = distancesFrom[corner]!![1]!!
	val dist2 = distancesFrom[corner]!![2]!!
	val dist3 = distancesFrom[corner]!![3]!!
	dist1 < dist2 && dist1 < dist3
}!!


val topRight = corners.find { corner ->
	val dist1 = distancesFrom[corner]!![1]!!
	val dist2 = distancesFrom[corner]!![2]!!
	val dist3 = distancesFrom[corner]!![3]!!
	dist3 < dist1 && dist3 < dist2
}!!

val bottomLeft = corners.find {
	it != topRight && distancesFrom[origin]!![it]!! == 40
}!!


println("origin $origin, top right $topRight, bottom left $bottomLeft")

assert(topRight != origin && origin != bottomLeft && topRight != bottomLeft)

val cornerSides = sides.filter { origin in it }

println(cornerSides)

val leftSide = sides.find {
	origin in it && bottomLeft in it
}!!

val topSide = sides.find {
	origin in it && topRight in it
}!!

println("top side $topSide\nleft side $leftSide")

val p1DistanceToTop = topSide.map {
	distancesFrom[it]!![1]!!
}.min()

val p1DistanceToLeft = leftSide.map {
	distancesFrom[it]!![1]!!
}.min()

println("distanec to top $p1DistanceToTop distance to left $p1DistanceToLeft")

val originY = y1 - p1DistanceToTop
val originX = x1 - p1DistanceToLeft

println("origin $originX, $originY")

val originDist = specialDistances[origin]!!

val boundary4 = boundary3.filter { manhattanDist(it.first, it.second, originX, originY) == originDist }

// No answers...
println(boundary4)



