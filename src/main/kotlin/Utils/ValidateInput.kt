package utils

fun readNonBlankLine(prompt: String): String {
    var input = readNextLine(prompt).trim()
    do {
        if (input.isNotEmpty())
            return input
        else {
            print("This cannot be empty. ")
            input = readNextLine(prompt).trim()
        }
    } while (true)
}

fun readValidPositiveDouble(prompt: String): Double {
    var input = readNextDouble(prompt)
    do {
        if (isPositive(input))
            return input
        else {
            print("Must be greater than 0. ")
            input = readNextDouble(prompt)
        }
    } while (true)
}

fun readValidNonNegativeDouble(prompt: String): Double {
    var input = readNextDouble(prompt)
    do {
        if (isNotNegative(input))
            return input
        else {
            print("Cannot be negative. ")
            input = readNextDouble(prompt)
        }
    } while (true)
}