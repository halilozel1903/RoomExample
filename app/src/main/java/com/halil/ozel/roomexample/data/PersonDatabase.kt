package com.halil.ozel.roomexample.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Person::class], version = 1, exportSchema = false)
abstract class PersonDatabase : RoomDatabase() {
    abstract fun personDao(): PersonDao

    companion object {
        @Volatile
        private var instance: PersonDatabase? = null

        /** Opens the database once. The first start copies the ten people from the assets. */
        fun get(context: Context): PersonDatabase = instance ?: synchronized(this) {
            instance ?: Room
                .databaseBuilder(context.applicationContext, PersonDatabase::class.java, "people.db")
                .createFromAsset("people.db")
                .build()
                .also { instance = it }
        }
    }
}
