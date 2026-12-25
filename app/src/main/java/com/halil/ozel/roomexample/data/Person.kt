package com.halil.ozel.roomexample.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** A row of the `person` table. Room gives a new person the next free id when the id is 0. */
@Entity(tableName = "person")
data class Person(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "person_id")
    val id: Int = 0,
    @ColumnInfo(name = "person_name")
    val name: String,
    @ColumnInfo(name = "person_age")
    val age: Int,
)
