package utils

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NumberUtilitiesTest {

    @Test
    fun validRangeWorksWithPositiveTestData() {
        // Verifies valid range checks with positive integer bounds (assuming order: value, min, max)
        assertTrue(validRange(1, 1, 1))
        assertTrue(validRange(1, 1, 2))
        assertTrue(validRange(1, 0, 1))
        assertTrue(validRange(-1, -2, -1))
    }

    @Test
    fun validRangeWorksWithNegativeTestData() {
        // Verifies out-of-range or invalid boundary conditions return false
        assertFalse(validRange(1, 0, 0))
        assertFalse(validRange(1, 2, 1))
        assertFalse(validRange(-1, -1, -2))
    }

    @Test
    fun isPositiveOnlyTrueAboveZero() {
        // Verifies that strictly positive numbers return true, while zero and negatives return false
        assertTrue(isPositive(0.1))
        assertFalse(isPositive(0.0))
        assertFalse(isPositive(-1.0))
    }

    @Test
    fun isNotNegativeTrueForZeroAndAbove() {
        // ISSUE: Consider adding edge cases for special floating-point values like Double.NaN or Double.POSITIVE_INFINITY.
        // Verifies that zero and positive numbers pass non-negative checks, while negatives fail
        assertTrue(isNotNegative(0.0))
        assertTrue(isNotNegative(5.0))
        assertFalse(isNotNegative(-0.1))
    }
}