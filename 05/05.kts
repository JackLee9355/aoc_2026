val inputLines = java.io.File("05_real.txt").readLines()

val unparsedInstructions = inputLines[0].split(" ")

println(unparsedInstructions)

abstract class Instruction() {
	abstract fun apply(input: Int): Int

	fun floored_apply(input: Int): Int {
		val applied = apply(input)
		return if (applied > 9999) input else applied
	}
}

class Append(val value: Int) : Instruction() {
	override fun apply(input: Int): Int = input * 10 + value
}

class Multiply(val value: Int) : Instruction() {
	override fun apply(input: Int): Int = input * value
}

class Divide(val value: Int) : Instruction() {
	override fun apply(input: Int): Int = input / value
}

class Replace(val value1: Int, val value2: Int) : Instruction() {
	override fun apply(input: Int): Int = "$input".replace("$value1", "$value2").toInt()
}

class Octize() : Instruction() {
	override fun apply(input: Int): Int = input.toString(8).toInt()
}

class Backspace() : Instruction() {
	override fun apply(input: Int): Int = input / 10
}

fun parseInstruction(unparsed: String): Instruction {
	val unwrapped = unparsed.drop(1).dropLast(1)
	val instruction = if (unwrapped == "bksp") {
		Backspace()
	} else if (unwrapped == "oct") {
		Octize()
	} else if (unwrapped[0] >= '0' && unwrapped[0] <= '9') {
		if (unwrapped.contains("->")) {
			val binaryComps = unwrapped.split("->")
			Replace(binaryComps[0].toInt(), binaryComps[1].toInt())
		} else {
			Append(unwrapped.toInt())
		}
	} else if (unwrapped[0] == '/') {
		Divide(unwrapped.drop(1).toInt())
	} else {
		Multiply(unwrapped.drop(1).toInt())
	}

	return instruction
}

val instructions = unparsedInstructions.map { parseInstruction(it) }

val onePress = instructions.map { it.apply(0) }.distinct()
val twoPress = onePress.flatMap { input -> instructions.map { it.apply(input) } }.distinct()
val threePress = twoPress.flatMap { input -> instructions.map { it.apply(input) } }.distinct()
val combined = (onePress + twoPress + threePress).distinct()

println("$combined ${combined.size} ${combined.sum()}")

val discovered = mutableSetOf<Int>()

fun recursivelyPopulate(input: Int, curSum: Int): Int {
	if (input in discovered) {
		return curSum
	}

	discovered.add(input)

	return instructions.fold(input + curSum) { acc, it -> recursivelyPopulate(it.floored_apply(input), acc) }
}


val sum = recursivelyPopulate(0, 0)

println("$discovered ${discovered.size} ${sum} ${discovered.sum()}")


