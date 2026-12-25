package com.halil.ozel.roomexample.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {
    /** Emits the matching people, and emits them again whenever the table changes. */
    @Query("SELECT * FROM person WHERE person_name LIKE '%' || :name || '%' ORDER BY person_name COLLATE NOCASE")
    fun search(name: String): Flow<List<Person>>

    @Query("SELECT * FROM person ORDER BY RANDOM() LIMIT 1")
    suspend fun random(): Person?

    @Query("SELECT EXISTS(SELECT 1 FROM person WHERE person_name = :name COLLATE NOCASE AND person_id != :exceptId)")
    suspend fun nameExists(name: String, exceptId: Int): Boolean

    /** Inserts a new person, or updates the one with the same id. */
    @Upsert
    suspend fun save(person: Person)

    @Delete
    suspend fun delete(person: Person)
}
