package utils

fun validRange(numberToCheck: Int, min: Int, max: Int): Boolean {
    return numberToCheck in min..max
}

fun isPositive(numberToCheck: Double): Boolean {
    return numberToCheck > 0
}

fun isNotNegative(numberToCheck: Double): Boolean {
    return numberToCheck >= 0
}