package com.grameenlight.app

import com.grameenlight.app.utils.ComplaintIdGenerator
import org.junit.Assert.*
import org.junit.Test

class ComplaintIdGeneratorTest {
    @Test
    fun `generated ID starts with GRL prefix`() {
        val id = ComplaintIdGenerator.generate()
        assertTrue(id.startsWith("GRL-"))
    }

    @Test
    fun `generated IDs are unique`() {
        val ids = (1..50).map { ComplaintIdGenerator.generate() }.toSet()
        assertEquals(50, ids.size)
    }
}
