package pl.testowanie.daneosobowe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pl.testowanie.daneosobowe.data.Person

@Composable
fun PersonListScreen(
    persons: List<Person>,
    loaded: Boolean,
    onAddClick: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = filterPersons(persons, query)

    Column(Modifier.fillMaxSize()) {
        if (persons.isNotEmpty()) {
            SearchField(query, onChange = { query = it })
            Text(
                "Wyświetlono ${filtered.size} z ${persons.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .testTag("list_count"),
            )
        }
        when {
            !loaded -> CenteredBox { CircularProgressIndicator() }
            persons.isEmpty() -> EmptyState(
                text = "Brak zapisanych osób.",
                action = { Button(onClick = onAddClick, modifier = Modifier.testTag("btn_empty_add")) { Text("Dodaj osobę") } },
            )
            filtered.isEmpty() -> EmptyState("Brak wyników dla „$query”.")
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("person_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { person ->
                    PersonCard(person)
                }
            }
        }
    }
}

fun filterPersons(persons: List<Person>, query: String): List<Person> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return persons
    return persons.filter { p ->
        listOf(p.firstName, p.lastName, p.fullName, p.email, p.phone, p.address, p.birthDateText)
            .any { it.lowercase().contains(q) }
    }
}

@Composable
fun SearchField(query: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text("Szukaj osoby…") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Wyczyść wyszukiwanie")
                }
            }
        },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)
            .testTag("input_search"),
    )
}

@Composable
fun PersonCard(person: Person, trailing: (@Composable () -> Unit)? = null) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("person_card_${person.id}"),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Person, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        person.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("person_name"),
                    )
                }
                Spacer(Modifier.height(8.dp))
                InfoRow(Icons.Filled.DateRange, "${person.birthDateText} (${ageLabel(person.age())})")
                InfoRow(Icons.Filled.Call, person.phone)
                InfoRow(Icons.Filled.Email, person.email)
                InfoRow(Icons.Filled.Home, person.address)
            }
            trailing?.invoke()
        }
    }
}

/** 1 rok, 2-4 lata, 5-21 lat, 22-24 lata ... */
fun ageLabel(age: Int): String {
    val word = when {
        age == 1 -> "rok"
        age % 10 in 2..4 && age % 100 !in 12..14 -> "lata"
        else -> "lat"
    }
    return "$age $word"
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
        Icon(
            icon, contentDescription = null, modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun EmptyState(text: String, action: (@Composable () -> Unit)? = null) {
    CenteredBox {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("empty_state"),
            )
            if (action != null) {
                Spacer(Modifier.height(16.dp))
                action()
            }
        }
    }
}

@Composable
fun CenteredBox(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}
