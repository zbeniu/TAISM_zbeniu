package pl.testowanie.daneosobowe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import pl.testowanie.daneosobowe.data.Person

@Composable
fun DeletePersonScreen(
    persons: List<Person>,
    loaded: Boolean,
    onDelete: (Person) -> Unit,
    onDeleteAll: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var toDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmAll by rememberSaveable { mutableStateOf(false) }
    val filtered = filterPersons(persons, query)
    val toDelete = persons.firstOrNull { it.id == toDeleteId }

    Column(Modifier.fillMaxSize()) {
        if (persons.isNotEmpty()) {
            SearchField(query, onChange = { query = it })
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Wybierz osobę do usunięcia (${filtered.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = { confirmAll = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_delete_all"),
                ) { Text("Usuń wszystkie") }
            }
        }
        when {
            !loaded -> CenteredBox { CircularProgressIndicator() }
            persons.isEmpty() -> EmptyState("Brak rekordów do usunięcia.")
            filtered.isEmpty() -> EmptyState("Brak wyników dla „$query”.")
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("delete_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { person ->
                    PersonCard(person) {
                        IconButton(
                            onClick = { toDeleteId = person.id },
                            modifier = Modifier.testTag("btn_delete_${person.id}"),
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Usuń ${person.fullName}",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }

    if (toDelete != null) {
        AlertDialog(
            modifier = Modifier.exposeTestTags(),
            onDismissRequest = { toDeleteId = null },
            icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
            title = { Text("Usunąć osobę?") },
            text = { Text("Czy na pewno chcesz usunąć: ${toDelete.fullName} (${toDelete.email})?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        toDeleteId = null
                        onDelete(toDelete)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_confirm_delete"),
                ) { Text("Usuń") }
            },
            dismissButton = {
                TextButton(onClick = { toDeleteId = null }, modifier = Modifier.testTag("btn_cancel_delete")) {
                    Text("Anuluj")
                }
            },
        )
    }

    if (confirmAll) {
        AlertDialog(
            modifier = Modifier.exposeTestTags(),
            onDismissRequest = { confirmAll = false },
            title = { Text("Usunąć wszystkie rekordy?") },
            text = { Text("Zostanie usuniętych ${persons.size} rekordów.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmAll = false
                        onDeleteAll()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_confirm_delete_all"),
                ) { Text("Usuń wszystkie") }
            },
            dismissButton = {
                TextButton(onClick = { confirmAll = false }, modifier = Modifier.testTag("btn_cancel_delete_all")) { Text("Anuluj") }
            },
        )
    }
}
