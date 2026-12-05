val inputLines = java.io.File("04_real.txt").readLines()

// functionally a loop
fun windowNeeded(line: String, n: Int): Int {
	val paddedLine = line + "?".repeat(n - line.length % n)
	val chunks = paddedLine.chunked(n)
	val combined = chunks.reduce { acc, chunk ->
		(acc zip chunk).map { 
			val (combined, new) = it
			if (new == '?' || new == combined) {
				combined
			} else if (combined == '?') {
				new
			} else {
				'x'
			}
		}.joinToString("")
	}

	val valid = !combined.contains('x')

	println("$line $paddedLine $chunks $combined $valid")

	return if (valid) n else windowNeeded(line, n + 1)
}

val perLineValues = inputLines.map { line ->
	windowNeeded(line, 1)
}

println(perLineValues)
println(perLineValues.sum())

println(windowNeeded(inputLines.reduce { acc, line -> acc + line }, 1))
