val inputLines = java.io.File("07_real.txt").readLines()

val pointToVertex = mutableMapOf<Pair<Int, Int>, String>()
val vertexToPoint = mutableMapOf<String, Pair<Int, Int>>()

fun addVertex(vertex: String, point: Pair<Int, Int>) {
	pointToVertex[point] = vertex
	vertexToPoint[vertex] = point
}


fun maybeAddLine(line: String): Boolean {
	val splitLine = line.split(" ")
	if ("at" in line) {
		val vertex = splitLine[0]
		val pointList = splitLine[3].split(",").map { it.toInt() }
		val x = pointList[0]
		val y = pointList[1]
		assert(!(vertex in vertexToPoint))
		addVertex(vertex, x to y)
		return tru
	} else if ("+" in line || "-" in line) {
		val vertex1 = splitLine[0]
		val vertex2 = splitLine[4]
		if (!(vertex1 in vertexToPoint) && !(vertex2 in vertexToPoint)) {
			return false
		}
		val (vertex, referenceVertex) = if (vertex1 in vertexToPoint) (vertex2 to vertex1) else (vertex1 to vertex2)
		assert(!(vertex in vertexToPoint))
		val pointList = splitLine[2].split(",").map { it.toInt() }
		val offsetSwap = if (vertex1 in vertexToPoint) -1 else 1
		val xOffset = pointList[0] * offsetSwap
		val yOffset = pointList[1] * offsetSwap
		val refPoint = vertexToPoint[referenceVertex]!!
		println("Add vertex $vertex via offset with offsetSwap $offsetSwap refVertex $referenceVertex")
		addVertex(vertex, refPoint.first + xOffset to refPoint.second + yOffset)
		return true
	} else {
		assert("between" in line)
		val vertex = splitLine[0]
		val ref1 = splitLine[3]
		val ref2 = splitLine[5]
		if (ref1 in vertexToPoint && ref2 in vertexToPoint) {
			assert(!(vertex in vertexToPoint))
			val (x1, y1) = vertexToPoint[ref1]!!
			val (x2, y2) = vertexToPoint[ref2]!!
			val avgX = (x1 + x2) / 2
			val avgY = (y1 + y2) / 2
			println("Doing average vertex add adding $vertex from $ref1 and $ref2")
			addVertex(vertex, avgX to avgY)
			return true
		} else if (vertex in vertexToPoint && (ref1 in vertexToPoint || ref2 in vertexToPoint)) {
			println("doing backwards logic")
			val (backwardRef, addRef) = if (ref1 in vertexToPoint) ref1 to ref2 else ref2 to ref1
			assert(!(addRef in vertexToPoint))
			val (backX, backY) = vertexToPoint[backwardRef]!!
			val (avgX, avgY) = vertexToPoint[vertex]!!
			val inverseX = (2 * avgX) - backX
			val inverseY = (2 * avgY) - backY
			println("Doing inverse average vertex add adding $addRef from $backwardRef and $vertex")
			addVertex(addRef, inverseX to inverseY)
			return true
		} else {
			return false
		}
	}
}


tailrec fun recursivelyFilter(lines: List<String>, depth: Int) {
	println("curDepth $depth")
	val nextPass = lines.filter { !maybeAddLine(it) }
	if (nextPass.size == lines.size) {
		println("Unused $nextPass")
		return
	}
	if ("SHOVEL" in vertexToPoint) {
		println("Shovel found")
	}
	recursivelyFilter(nextPass, depth + 1)
}

recursivelyFilter(inputLines, 0)

// println(vertexToPoint)

println(vertexToPoint["SHOVEL"]!!)

println(vertexToPoint["X"]!!)
