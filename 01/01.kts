val inputLines = java.io.File("01_real.txt").readLines()
val inputInts = inputLines.map { it.toInt() }

val counts = inputInts.distinct().map { key -> Pair(key, inputInts.count { it == key}) }.sortedByDescending { it.second }
println(counts[0].first * counts[1].first * counts[2].first)

val finalCounts = counts.takeLast(3)
println(finalCounts[0].first * finalCounts[1].first * finalCounts[2].first)
