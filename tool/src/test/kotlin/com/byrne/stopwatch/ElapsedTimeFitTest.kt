package com.byrne.stopwatch

import kotlin.test.Test
import kotlin.test.assertEquals

class ElapsedTimeFitTest {
    @Test
    fun contentThatFitsIsNotScaled() {
        assertEquals(1f, fitScale(contentWidth = 900, targetWidth = 1_000))
        assertEquals(1f, fitScale(contentWidth = 1_000, targetWidth = 1_000))
    }

    @Test
    fun wideContentShrinksToTheTargetWidth() {
        assertEquals(0.8f, fitScale(contentWidth = 1_000, targetWidth = 800))
        assertEquals(800, (1_000 * fitScale(contentWidth = 1_000, targetWidth = 800)).toInt())
    }

    @Test
    fun degenerateWidthsNeverEnlargeOrGoNegative() {
        assertEquals(1f, fitScale(contentWidth = 0, targetWidth = 800))
        assertEquals(0f, fitScale(contentWidth = 1_000, targetWidth = -5))
    }
}
