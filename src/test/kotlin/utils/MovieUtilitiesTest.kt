package utils

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class MovieUtilitiesTest {

    @Test
    fun isHitTrueWhenBoxOfficeIsAtLeastTwiceBudget() {
        assertTrue(isHit(100.0, 200.0))
        assertTrue(isHit(100.0, 250.0))
    }

    @Test
    fun isHitFalseWhenBoxOfficeIsUnderTwiceBudget() {
        assertFalse(isHit(100.0, 199.9))
        assertFalse(isHit(100.0, 0.0))
    }

    @Test
    fun payShareIsSalaryDividedByBudget() {
        assertEquals(0.1, payShare(10.0, 100.0), 0.0001)
    }

    @Test
    fun payVerdictUnderpaidBelowTwoPercent() {
        assertEquals(PayVerdict.UNDERPAID, payVerdict(1.0, 100.0))
    }

    @Test
    fun payVerdictFairBetweenTwoAndFifteenPercentInclusive() {
        assertEquals(PayVerdict.FAIR, payVerdict(2.0, 100.0))
        assertEquals(PayVerdict.FAIR, payVerdict(15.0, 100.0))
    }

    @Test
    fun payVerdictOverpaidAboveFifteenPercent() {
        assertEquals(PayVerdict.OVERPAID, payVerdict(16.0, 100.0))
    }
}
