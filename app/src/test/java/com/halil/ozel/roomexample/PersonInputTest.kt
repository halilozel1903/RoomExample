package com.halil.ozel.roomexample

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonInputTest {
    @Test
    fun `an age is a whole number that a person can reach`() {
        assertEquals(35, parseAge(" 35 "))
        listOf("", "abc", "-1", "131", "3.5").forEach { assertNull(it, parseAge(it)) }
    }

    @Test
    fun `a person needs a name and an age`() {
        assertTrue(isValidPerson("Hannah Waddingham", "48"))
        assertFalse(isValidPerson("  ", "48"))
        assertFalse(isValidPerson("Hannah Waddingham", ""))
    }
}
