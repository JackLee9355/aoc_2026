val inputLines = java.io.File("08_real.txt").readLines()

val seed = inputLines[0].split(" ")[1]
val start = inputLines[1].split(" ")[2].toInt()
val length = inputLines[2].split(" ")[2].toInt()

tailrec fun lengthenPassword(curPass: String, curStep: Int, lengthNeeded: Int): String {
	if (curPass.length >= lengthNeeded) {
		return curPass
	}

	val nextPass = curPass + curPass.substring(curStep - 1, curStep * 2 - 1).reversed()
	return lengthenPassword(nextPass, curStep + 1, lengthNeeded)
}

val lengthed = lengthenPassword(seed, 1, start + length)

// println(lengthed)

val password = lengthed.substring(start - 1, start + length - 1)

println(password)

// \frac{-1+\sqrt{1+8\left(100000000001402\right)}}{2} = 14142135.1238
// Quite a bit larger to accomdate the steps
val requiredExtensionLength = 15000000 * 2
// val requiredExtensionLength = 10000
val extensionRef = lengthenPassword(seed, 1, requiredExtensionLength)

val extendedStart = start.toLong() + 100000000000000L
// val extendedStart = start.toLong()

tailrec fun refPasswordExtract(ref: String, curStep: Int, artificialLength: Long, lengthNeeded: Long, length: Int): String {
	val nextArtificialLength = artificialLength + curStep

	// println("$curStep $artificialLength")

	if (nextArtificialLength >= lengthNeeded) {
		assert(length <= curStep)
		val wouldCopy = ref.substring(curStep - 1, curStep * 2 - 1).reversed()
		val copyStart = artificialLength
		val readStart = lengthNeeded - length
		val passStart = (readStart - copyStart).toInt()
		println("wouldCopy: $wouldCopy, readStart $readStart, copyStart $copyStart, lengthNeeded $lengthNeeded, length $length, passStart $passStart, nextArtificialLength $nextArtificialLength, readStart $readStart")
		val pass = wouldCopy.substring(passStart - 1, passStart + length - 1)
		return pass
	}

	return refPasswordExtract(ref, curStep + 1, nextArtificialLength, lengthNeeded, length)
}

val extendedPassword = refPasswordExtract(extensionRef, 1, seed.length.toLong(), extendedStart + length, length)

println(extendedPassword)
