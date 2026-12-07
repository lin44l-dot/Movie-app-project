package utils

// A movie is a hit if it earned at least this many times its budget
const val HIT_MULTIPLIER = 2.0

// An actor is underpaid below this share of the budget, overpaid above the other
const val UNDERPAID_BELOW = 0.02
const val OVERPAID_ABOVE = 0.15

enum class PayVerdict { UNDERPAID, FAIR, OVERPAID }

fun isHit(budget: Double, boxOffice: Double): Boolean {
    return boxOffice >= budget * HIT_MULTIPLIER
}

fun payShare(salary: Double, budget: Double): Double {
    return salary / budget
}

fun payVerdict(salary: Double, budget: Double): PayVerdict {
    val share = payShare(salary, budget)
    return if (share < UNDERPAID_BELOW) {
        PayVerdict.UNDERPAID
    } else if (share > OVERPAID_ABOVE) {
        PayVerdict.OVERPAID
    } else {
        PayVerdict.FAIR
    }
}