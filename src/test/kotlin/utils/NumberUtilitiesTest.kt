package utils

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NumberUtilitiesTest {

    @Test
    fun validRangeWorksWithPositiveTestData() {
        assertTrue(validRange(1, 1, 1))
        assertTrue(validRange(1, 1, 2))
        assertTrue(validRange(1, 0, 1))
        assertTrue(validRange(-1, -2, -1))
    }

    @Test
    fun validRangeWorksWithNegativeTestData() {
        assertFalse(validRange(1, 0, 0))
        assertFalse(validRange(1, 2, 1))
        assertFalse(validRange(-1, -1, -2))
    }

    @Test
    fun isPositiveOnlyTrueAboveZero() {
        assertTrue(isPositive(0.1))
        assertFalse(isPositive(0.0))
        assertFalse(isPositive(-1.0))
    }

    @Test
    fun isNotNegativeTrueForZeroAndAbove() {
        assertTrue(isNotNegative(0.0))
        assertTrue(isNotNegative(5.0))
        assertFalse(isNotNegative(-0.1))
    }
}
