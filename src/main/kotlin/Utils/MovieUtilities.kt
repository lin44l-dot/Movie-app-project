
package utils

const val HIT_MULTIPLIER = 2.0

const val UNDERPAID_BELOW = 0.02
const val OVERPAID_ABOVE = 0.15

enum class PayVerdict {
    UNDERPAID, FAIR, OVERPAID
}

fun isHit(budget: Double, boxOffice: Double): Boolean {
    return boxOffice >= budget * HIT_MULTIPLIER
}

fun payShare(salary: Double, budget: Double): Double {
    if (budget <= 0) {
        return 0.0
    }

    return salary / budget
}

fun payVerdict(salary: Double, budget: Double): PayVerdict {

    val share = payShare(salary, budget)

    if (share < UNDERPAID_BELOW) {
        return PayVerdict.UNDERPAID
    } else if (share > OVERPAID_ABOVE) {
        return PayVerdict.OVERPAID
    }

    return PayVerdict.FAIR
}
