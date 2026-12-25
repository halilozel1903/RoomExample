package com.halil.ozel.roomexample

private val Ages = 0..130

/** The age in the text, or null when it is not a possible age. */
fun parseAge(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in Ages }

fun isValidPerson(name: String, age: String): Boolean = name.isNotBlank() && parseAge(age) != null
