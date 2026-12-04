val inputLines = java.io.File("03_real.txt").readLines()

println(inputLines)

val potentialWidths = inputLines.mapIndexed { lineIndex, line -> line.mapIndexed { start, startChar ->
		if (startChar == '#') {
			line.substring(start + 1).flatMapIndexed { end, endChar ->
				if (endChar == '#' && lineIndex + end < inputLines.size - 1) listOf<Int>(end + 1) else emptyList<Int>()
			}
		} else {
			emptyList<Int>()
		}
	}
}

println(potentialWidths)

val perStartCounts = potentialWidths.mapIndexed { x, it -> it.mapIndexed { y, it ->
		it.fold(0) { acc, width -> 
			val toCheck = listOf(inputLines[x + width][y], inputLines[x][y + width], inputLines[x + width][y + width])
			val isSquare = toCheck.count { it == '#' } == 3
			acc + if (isSquare) 1 else 0
		}
	}
}

println(perStartCounts)

val sum = perStartCounts.fold(0) { acc, it -> acc + it.sum() }

println(sum)

val indexList = inputLines.map { it.mapIndexedNotNull { index, it -> if (it == '#') index else null } }

println(indexList)

val vertices = indexList.flatMapIndexed { index, it -> it.map { 
	index to it
}}

println(vertices)

val edges = vertices.flatMap { p1 -> vertices.mapNotNull { p2 ->
	if (p1 != p2) p1 to p2 else null
}}

println(edges)

val edgesSet = edges.toHashSet()

val contraEdges = edges.fold(0) { acc, it ->
	val p1 = it.first
	val p2 = it.second
	val yOffset = p2.first - p1.first
	val xOffset = p2.second - p1.second

	val positiveP3 = p1.first + xOffset to p1.second - yOffset
	val positiveP4 = p2.first + xOffset to p2.second - yOffset

	val hasPositive = (positiveP3 to positiveP4) in edgesSet

	val negativeP3 = p1.first - xOffset to p1.second + yOffset
	val negativeP4 = p2.first - xOffset to p2.second + yOffset

	val hasNegative = (negativeP3 to negativeP4) in edgesSet

	acc + listOf(hasPositive, hasNegative).count { it == true }
}

println(contraEdges)

// 4 edges and we count both p1 to p2 and p2 to p1
val solution = contraEdges / 8

println(solution)
