package utils

/**
 * Prompts the user and safely reads a valid integer from standard input,
 * looping until a valid integer is entered.
 *
 * @param prompt The message displayed to the user before reading input.
 * @return The parsed [Int] value.
 */
fun readNextInt(prompt: String = ""): Int {
    while (true) {
        print(prompt)

        // Attempt to read, trim, and convert the input string to an integer safely
        val value = readln().trim().toIntOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid integer.")
    }
}

/**
 * Prompts the user and safely reads a valid double-precision floating-point number from standard input,
 * looping until a valid double is entered.
 *
 * @param prompt The message displayed to the user before reading input.
 * @return The parsed [Double] value.
 */
fun readNextDouble(prompt: String = ""): Double {
    while (true) {
        print(prompt)

        // Attempt to read, trim, and convert the input string to a double safely
        val value = readln().trim().toDoubleOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid double.")
    }
}

/**
 * Prompts the user and safely reads a valid single-precision floating-point number from standard input,
 * looping until a valid float is entered.
 *
 * @param prompt The message displayed to the user before reading input.
 * @return The parsed [Float] value.
 */
fun readNextFloat(prompt: String = ""): Float {
    while (true) {
        print(prompt)

        // Attempt to read, trim, and convert the input string to a float safely
        val value = readln().trim().toFloatOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid float.")
    }
}

/**
 * Prompts the user and reads a full line of text from standard input.
 *
 * @param prompt The message displayed to the user before reading input.
 * @return The entered [String].
 */
fun readNextLine(prompt: String = ""): String {
    print(prompt)
    return readln()
}

/**
 * Prompts the user and reads exactly a single character from standard input,
 * looping until a string of length 1 is provided.
 *
 * @param prompt The message displayed to the user before reading input.
 * @return The entered [Char].
 */
fun readNextChar(prompt: String = ""): Char {
    while (true) {
        print(prompt)
        val input = readln().trim()

        // Ensure the trimmed input consists of exactly one character
        if (input.length == 1) {
            return input[0]
        }

        println("Please enter exactly one character.")
    }
}

/**
 * Prompts the user and reads a boolean value based on common affirmative text inputs.
 * Inputs such as "y", "yes", or "true" evaluate to `true`; anything else evaluates to `false`.
 *
 * @param prompt The message displayed to the user before reading input.
 * @return `true` if the input indicates affirmation, `false` otherwise.
 */
fun readNextBoolean(prompt: String = ""): Boolean {
    print(prompt)
    return when (readlnOrNull()?.lowercase()) {
        "y", "yes", "true" -> true
        else -> false
    }
}