package com.halil.ozel.roomexample

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.halil.ozel.roomexample.data.Person
import com.halil.ozel.roomexample.data.PersonDao
import com.halil.ozel.roomexample.data.PersonDatabase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PeopleViewModel(private val dao: PersonDao) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    val people: StateFlow<List<Person>> = _query
        .flatMapLatest { dao.search(it.trim()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun search(text: String) {
        _query.value = text
    }

    /** Returns false, and saves nothing, when another person already has this name. */
    suspend fun save(person: Person): Boolean {
        if (dao.nameExists(person.name, exceptId = person.id)) return false
        dao.save(person)
        return true
    }

    fun delete(person: Person) {
        viewModelScope.launch { dao.delete(person) }
    }

    /** Puts a deleted person back with the same id. */
    fun restore(person: Person) {
        viewModelScope.launch { dao.save(person) }
    }

    suspend fun random(): Person? = dao.random()

    companion object {
        val Factory = viewModelFactory {
            initializer { PeopleViewModel(PersonDatabase.get(checkNotNull(this[APPLICATION_KEY])).personDao()) }
        }
    }
}
