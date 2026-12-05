package com.byrne.stopwatch

import kotlin.test.Test
import kotlin.test.assertEquals

class ElapsedTimeFitTest {
    @Test
    fun contentThatFitsIsNotScaled() {
        assertEquals(1f, fitScale(size = 900, available = 1_000))
        assertEquals(1f, fitScale(size = 1_000, available = 1_000))
    }

    @Test
    fun oversizedContentShrinksToTheAvailableSpace() {
        assertEquals(0.8f, fitScale(size = 1_000, available = 800))
        assertEquals(800, (1_000 * fitScale(size = 1_000, available = 800)).toInt())
    }

    @Test
    fun unboundedSpaceNeverScales() {
        assertEquals(1f, fitScale(size = 1_000, available = Int.MAX_VALUE))
    }

    @Test
    fun degenerateSizesNeverEnlargeOrGoNegative() {
        assertEquals(1f, fitScale(size = 0, available = 800))
        assertEquals(0f, fitScale(size = 1_000, available = -5))
    }
}
