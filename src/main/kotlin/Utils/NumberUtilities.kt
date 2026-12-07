package utils

/**
 * Checks if a given integer falls inclusively within a specified minimum and maximum range.
 *
 * @param numberToCheck The integer value to validate.
 * @param min The lower bound of the range (inclusive).
 * @param max The upper bound of the range (inclusive).
 * @return `true` if `numberToCheck` is between `min` and `max` (inclusive), `false` otherwise.
 */
fun validRange(numberToCheck: Int, min: Int, max: Int): Boolean {
    return numberToCheck in min..max
}

/**
 * Checks if a given double-precision floating-point number is strictly positive (greater than zero).
 *
 * @param numberToCheck The number to evaluate.
 * @return `true` if the number is greater than 0.0, `false` otherwise.
 */
fun isPositive(numberToCheck: Double): Boolean {
    return numberToCheck > 0
}

/**
 * Checks if a given double-precision floating-point number is non-negative (greater than or equal to zero).
 *
 * @param numberToCheck The number to evaluate.
 * @return `true` if the number is greater than or equal to 0.0, `false` otherwise.
 */
fun isNotNegative(numberToCheck: Double): Boolean {
    return numberToCheck >= 0
}