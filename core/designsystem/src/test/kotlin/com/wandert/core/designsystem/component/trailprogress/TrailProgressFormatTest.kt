package com.wandert.core.designsystem.component.trailprogress

import org.junit.Assert.assertEquals
import org.junit.Test

class TrailProgressFormatTest {
    @Test
    fun `km shows one decimal with a dot`() {
        assertEquals("2.9", 2.94f.km())
        assertEquals("7.0", 7f.km())
        assertEquals("1.0", 0.96f.km())
        assertEquals("0.0", 0f.km())
        assertEquals("-0.5", (-0.5f).km())
    }

    @Test
    fun `fraction is the walked share and 0 when unknown`() {
        assertEquals(0.25f, trailFraction(1f, 3f), 0.0001f)
        assertEquals(1f, trailFraction(7f, 0f), 0.0001f)
        assertEquals(0f, trailFraction(null, null), 0.0001f)
        assertEquals(0f, trailFraction(0f, 0f), 0.0001f)
        assertEquals(0f, trailFraction(null, 4f), 0.0001f)
    }
}
