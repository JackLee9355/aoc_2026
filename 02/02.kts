val input = java.io.File("02_real.txt").readText().trim()

val pattern = "roygbv"

val distances = pattern.associateBy({it}, { start -> 
	pattern.associateBy({it}, { end ->
		val startIndex = pattern.indexOf(start)
		(pattern + pattern).indexOf(end, startIndex + 1) - startIndex
	})
})

println(distances)

println(input)

val distanceCovered = input.fold('r' to 0) { acc, instruction ->
	val newSum = acc.second + (distances[acc.first]!!)[instruction]!!
	instruction to newSum
}

println(distanceCovered)

val reversePattern = "rvbgyo"
val counts = reversePattern.map { cur -> cur to input.count { cur == it } }
val rearranged = counts.flatMap { count ->
	CharArray(count.second) { count.first }.asIterable()
}

println(counts)

val rearrangedDistanceCovered = rearranged.fold('r' to 0) { acc, instruction ->
	val newSum = acc.second + (distances[acc.first]!!)[instruction]!!
	instruction to newSum
}

println(rearrangedDistanceCovered)

