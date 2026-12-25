package com.halil.ozel.roomexample

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Delete
import com.halil.ozel.roomexample.data.Person
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleScreen(viewModel: PeopleViewModel) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val people by viewModel.people.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var editing by remember { mutableStateOf<Person?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("People") },
                actions = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                val person = viewModel.random() ?: return@launch
                                snackbar.showSnackbar("${person.name} is ${person.age} years old")
                            }
                        },
                    ) { Text("Random") }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { editing = Person(name = "", age = 0) }) { Text("Add a person") }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::search,
                label = { Text("Search") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp)) {
                items(people, key = Person::id) { person ->
                    PersonRow(
                        person = person,
                        onClick = { editing = person },
                        onDelete = {
                            viewModel.delete(person)
                            scope.launch {
                                val result = snackbar.showSnackbar("${person.name} was deleted", actionLabel = "Undo")
                                if (result == SnackbarResult.ActionPerformed) viewModel.restore(person)
                            }
                        },
                        modifier = Modifier.animateItem(),
                    )
                }
                if (people.isEmpty() && query.isNotBlank()) {
                    item { Text("No one is called \"${query.trim()}\".", Modifier.padding(16.dp)) }
                }
            }
        }
    }

    editing?.let { person ->
        PersonDialog(person, onSave = viewModel::save, onDismiss = { editing = null })
    }
}

@Composable
private fun PersonRow(person: Person, onClick: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    ListItem(
        supportingContent = { Text("${person.age} years old") },
        trailingContent = { TextButton(onClick = onDelete) { Text("Delete") } },
        modifier = modifier.clickable(onClickLabel = "Edit", onClick = onClick),
    ) {
        Text(person.name)
    }
}

@Composable
private fun PersonDialog(person: Person, onSave: suspend (Person) -> Boolean, onDismiss: () -> Unit) {
    val isNew = person.id == 0
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf(person.name) }
    var age by rememberSaveable { mutableStateOf(if (isNew) "" else person.age.toString()) }
    var nameIsTaken by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "New person" else "Edit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameIsTaken = false
                    },
                    label = { Text("Name") },
                    singleLine = true,
                    isError = nameIsTaken,
                    supportingText = if (nameIsTaken) ({ Text("This person is already in the list.") }) else null,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Age") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = isValidPerson(name, age),
                onClick = {
                    val edited = person.copy(name = name.trim(), age = parseAge(age) ?: return@TextButton)
                    scope.launch { if (onSave(edited)) onDismiss() else nameIsTaken = true }
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
