package com.halil.ozel.roomexample

import android.content.Context
import androidx.compose.foundation.layout.size
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.halil.ozel.roomexample.data.Person
import com.halil.ozel.roomexample.data.PersonDao
import com.halil.ozel.roomexample.data.PersonDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Runs against the real database file with the ten people from the assets. */
@RunWith(RobolectricTestRunner::class)
class PeopleViewModelTest {
    private val database = Room
        .databaseBuilder(ApplicationProvider.getApplicationContext<Context>(), PersonDatabase::class.java, "test.db")
        .createFromAsset("people.db")
        .allowMainThreadQueries()
        .build()
    private val dao: PersonDao = database.personDao()
    private val viewModel = PeopleViewModel(dao)

    private suspend fun names(query: String = "") = dao.search(query).first().map(Person::name)

    @After
    fun close() = database.close()

    @Test
    fun `starts with the people from the assets, sorted by name`() = runTest {
        val names = names()

        assertEquals(10, names.size)
        assertEquals(names.sortedBy(String::lowercase), names)
    }

    @Test
    fun `search ignores upper and lower case`() = runTest {
        assertEquals(listOf("Taylor Swift"), names("SWIFT"))
        assertEquals(emptyList<String>(), names("nobody"))
    }

    @Test
    fun `adds, changes and deletes a person`() = runTest {
        assertTrue(viewModel.save(Person(name = "Hilary Duff", age = 35)))
        val added = dao.search("Hilary").first().single()
        assertTrue(viewModel.save(added.copy(age = 36)))
        assertEquals(36, dao.search("Hilary").first().single().age)

        dao.delete(added)
        assertEquals(10, names().size)
    }

    @Test
    fun `a name can only be used once`() = runTest {
        assertFalse(viewModel.save(Person(name = "taylor swift", age = 20)))
        assertEquals(10, names().size)
    }
}
