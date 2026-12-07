package utils

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class MovieUtilitiesTest {

    @Test
    fun isHitTrueWhenBoxOfficeIsAtLeastTwiceBudget() {
        // Verifies that a box office double or more than the budget correctly registers as a hit
        assertTrue(isHit(100.0, 200.0))
        assertTrue(isHit(100.0, 250.0))
    }

    @Test
    fun isHitFalseWhenBoxOfficeIsUnderTwiceBudget() {
        // Verifies that box office values below twice the budget are correctly marked as non-hits
        assertFalse(isHit(100.0, 199.9))
        assertFalse(isHit(100.0, 0.0))
    }

    @Test
    fun payShareIsSalaryDividedByBudget() {
        // ISSUE: Consider adding tests for edge cases like zero or negative budgets to prevent division-by-zero errors.
        // Verifies correct floating-point calculation of salary share relative to the budget using a delta
        assertEquals(0.1, payShare(10.0, 100.0), 0.0001)
    }

    @Test
    fun payVerdictUnderpaidBelowTwoPercent() {
        // Verifies UNDERPAID classification threshold (< 2%)
        assertEquals(PayVerdict.UNDERPAID, payVerdict(1.0, 100.0))
    }

    @Test
    fun payVerdictFairBetweenTwoAndFifteenPercentInclusive() {
        // Verifies FAIR classification boundaries (inclusive range between 2% and 15%)
        assertEquals(PayVerdict.FAIR, payVerdict(2.0, 100.0))
        assertEquals(PayVerdict.FAIR, payVerdict(15.0, 100.0))
    }

    @Test
    fun payVerdictOverpaidAboveFifteenPercent() {
        // ISSUE: Add tests for exact boundary points just above/below percentage thresholds.
        // Verifies OVERPAID classification threshold (> 15%)
        assertEquals(PayVerdict.OVERPAID, payVerdict(16.0, 100.0))
    }
}