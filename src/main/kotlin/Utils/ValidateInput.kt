package utils

/**
 * Prompts the user and loops until a non-blank string of text is entered.
 *
 * @param prompt The message displayed to the user before reading input.
 * @return The entered non-blank [String].
 */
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

/**
 * Prompts the user and loops until a strictly positive double-precision number (greater than 0) is entered.
 *
 * @param prompt The message displayed to the user before reading input.
 * @return A valid positive [Double].
 */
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

/**
 * Prompts the user and loops until a non-negative double-precision number (greater than or equal to 0) is entered.
 *
 * @param prompt The message displayed to the user before reading input.
 * @return A valid non-negative [Double].
 */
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