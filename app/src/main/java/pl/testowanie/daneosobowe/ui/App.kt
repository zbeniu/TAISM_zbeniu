package pl.testowanie.daneosobowe.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import kotlinx.coroutines.launch
import pl.testowanie.daneosobowe.data.AddResult
import pl.testowanie.daneosobowe.data.Person
import pl.testowanie.daneosobowe.data.PersonRepository
import pl.testowanie.daneosobowe.validation.PersonInput
import pl.testowanie.daneosobowe.validation.ValidPerson

enum class Screen(val title: String, val tabLabel: String, val icon: ImageVector?, val tag: String) {
    HOME("Dane Osobowe", "Start", null, "home"),
    ADD("Dodaj osobę", "Dodaj", Icons.Filled.Add, "add"),
    LIST("Lista osób", "Lista", Icons.AutoMirrored.Filled.List, "list"),
    DELETE("Usuń osobę", "Usuń", Icons.Filled.Delete, "delete"),
}

private val TABS = listOf(Screen.ADD, Screen.LIST, Screen.DELETE)

private val BackStackSaver = listSaver<SnapshotStateList<Screen>, String>(
    save = { stack -> stack.map { it.name } },
    restore = { names -> names.map { Screen.valueOf(it) }.toMutableStateList() },
)

private val InputSaver = listSaver<PersonInput, String>(
    save = { listOf(it.firstName, it.lastName, it.birthDate, it.phone, it.email, it.address) },
    restore = { PersonInput(it[0], it[1], it[2], it[3], it[4], it[5]) },
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun App(repository: PersonRepository) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    // stos ekranow - przetrwa obrot ekranu
    val backStack = rememberSaveable(saver = BackStackSaver) { mutableListOfScreens(Screen.HOME) }
    val current = backStack.last()

    // dane z bazy
    var persons by remember { mutableStateOf<List<Person>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    suspend fun reload() {
        persons = repository.getAll()
        loaded = true
    }
    LaunchedEffect(Unit) { reload() }

    // szkic formularza dodawania - nie ginie przy przelaczaniu zakladek ani obrocie ekranu
    var draft by rememberSaveable(stateSaver = InputSaver) { mutableStateOf(PersonInput()) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    fun navigateTo(screen: Screen) {
        if (current == screen) return
        backStack.clear()
        backStack.add(Screen.HOME)
        if (screen != Screen.HOME) backStack.add(screen)
    }

    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    // systemowy przycisk "wstecz" (na ekranie glownym zamyka aplikacje)
    BackHandler(enabled = backStack.size > 1) { goBack() }

    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(current.title, modifier = Modifier.testTag("screen_title")) },
                navigationIcon = {
                    if (backStack.size > 1) {
                        // przechodzi przez BackHandler-y (np. pytanie o porzucenie formularza)
                        IconButton(
                            onClick = { backDispatcher?.onBackPressed() ?: goBack() },
                            modifier = Modifier.testTag("btn_back"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        bottomBar = {
            NavigationBar(modifier = Modifier.testTag("bottom_bar")) {
                TABS.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab,
                        onClick = { navigateTo(tab) },
                        icon = { Icon(tab.icon!!, contentDescription = null) },
                        label = { Text(tab.tabLabel) },
                        modifier = Modifier.testTag("tab_${tab.tag}"),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.testTag("snackbar")) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (current) {
                Screen.HOME -> HomeScreen(
                    personCount = persons.size,
                    loaded = loaded,
                    onAdd = { navigateTo(Screen.ADD) },
                    onList = { navigateTo(Screen.LIST) },
                    onDelete = { navigateTo(Screen.DELETE) },
                )

                Screen.ADD -> AddPersonScreen(
                    input = draft,
                    showErrors = showErrors,
                    onInputChange = { draft = it },
                    onShowErrors = { showErrors = true },
                    onDiscard = {
                        draft = PersonInput()
                        showErrors = false
                        goBack()
                    },
                    onSave = { valid: ValidPerson, onDuplicate: (AddResult) -> Unit ->
                        scope.launch {
                            when (val result = repository.add(valid)) {
                                is AddResult.Added -> {
                                    draft = PersonInput()
                                    showErrors = false
                                    reload()
                                    snackbar.currentSnackbarData?.dismiss()
                                    snackbar.showSnackbar(
                                        "Dodano: ${result.person.fullName}",
                                        duration = SnackbarDuration.Short,
                                    )
                                }
                                else -> onDuplicate(result)
                            }
                        }
                    },
                )

                Screen.LIST -> PersonListScreen(
                    persons = persons,
                    loaded = loaded,
                    onAddClick = { navigateTo(Screen.ADD) },
                )

                Screen.DELETE -> DeletePersonScreen(
                    persons = persons,
                    loaded = loaded,
                    onDelete = { person ->
                        scope.launch {
                            repository.delete(person)
                            reload()
                            snackbar.currentSnackbarData?.dismiss()
                            val res = snackbar.showSnackbar(
                                message = "Usunięto: ${person.fullName}",
                                actionLabel = "Cofnij",
                                duration = SnackbarDuration.Long,
                            )
                            if (res == SnackbarResult.ActionPerformed) {
                                repository.restore(person)
                                reload()
                            }
                        }
                    },
                    onDeleteAll = {
                        scope.launch {
                            val removed = persons
                            val count = repository.deleteAll()
                            reload()
                            snackbar.currentSnackbarData?.dismiss()
                            val res = snackbar.showSnackbar(
                                message = "Usunięto wszystkie rekordy ($count)",
                                actionLabel = "Cofnij",
                                duration = SnackbarDuration.Long,
                            )
                            if (res == SnackbarResult.ActionPerformed) {
                                removed.forEach { repository.restore(it) }
                                reload()
                            }
                        }
                    },
                )
            }
        }
    }
}

private fun mutableListOfScreens(vararg screens: Screen): SnapshotStateList<Screen> =
    screens.toList().toMutableStateList()
