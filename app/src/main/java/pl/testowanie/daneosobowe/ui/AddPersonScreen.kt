package pl.testowanie.daneosobowe.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pl.testowanie.daneosobowe.data.AddResult
import pl.testowanie.daneosobowe.validation.Field
import pl.testowanie.daneosobowe.validation.PersonInput
import pl.testowanie.daneosobowe.validation.PersonValidator
import pl.testowanie.daneosobowe.validation.ValidPerson
import pl.testowanie.daneosobowe.validation.ValidationResult
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPersonScreen(
    input: PersonInput,
    showErrors: Boolean,
    onInputChange: (PersonInput) -> Unit,
    onShowErrors: () -> Unit,
    onDiscard: () -> Unit,
    onSave: (ValidPerson, (AddResult) -> Unit) -> Unit,
) {
    val focus = LocalFocusManager.current
    val validation = PersonValidator.validate(input)
    val errors: Map<Field, String> =
        if (showErrors && validation is ValidationResult.Invalid) validation.errors else emptyMap()

    var duplicateError by rememberSaveable { mutableStateOf<String?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }

    val isDirty = input != PersonInput()

    // niezapisane dane -> zapytaj przed wyjsciem (back w systemie i w pasku)
    BackHandler(enabled = isDirty) { confirmDiscard = true }

    fun update(newInput: PersonInput) {
        duplicateError = null
        onInputChange(newInput)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            "Wszystkie pola są wymagane.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FormField(
            value = input.firstName, label = "Imię", icon = Icons.Filled.Person, tag = "input_first_name",
            error = errors[Field.FIRST_NAME],
            keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            onNext = { focus.moveFocus(FocusDirection.Down) },
            onChange = { update(input.copy(firstName = it.take(PersonValidator.NAME_MAX))) },
        )
        FormField(
            value = input.lastName, label = "Nazwisko", icon = Icons.Filled.Person, tag = "input_last_name",
            error = errors[Field.LAST_NAME],
            keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            onNext = { focus.moveFocus(FocusDirection.Down) },
            onChange = { update(input.copy(lastName = it.take(PersonValidator.NAME_MAX))) },
        )
        FormField(
            value = input.birthDate, label = "Data urodzenia (DD.MM.RRRR)", icon = Icons.Filled.DateRange,
            tag = "input_birth_date",
            error = errors[Field.BIRTH_DATE],
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
            onNext = { focus.moveFocus(FocusDirection.Down) },
            onChange = { update(input.copy(birthDate = autoFormatDate(it))) },
            trailing = {
                IconButton(onClick = { showDatePicker = true }, modifier = Modifier.testTag("btn_date_picker")) {
                    Icon(Icons.Filled.DateRange, contentDescription = "Wybierz datę z kalendarza")
                }
            },
        )
        FormField(
            value = input.phone, label = "Numer telefonu", icon = Icons.Filled.Call, tag = "input_phone",
            error = errors[Field.PHONE],
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            onNext = { focus.moveFocus(FocusDirection.Down) },
            onChange = { update(input.copy(phone = it.take(20))) },
        )
        FormField(
            value = input.email, label = "E-mail", icon = Icons.Filled.Email, tag = "input_email",
            error = errors[Field.EMAIL] ?: duplicateError,
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            onNext = { focus.moveFocus(FocusDirection.Down) },
            onChange = { update(input.copy(email = it.take(PersonValidator.EMAIL_MAX).replace(" ", ""))) },
        )
        FormField(
            value = input.address, label = "Adres (ulica, nr, kod, miasto)", icon = Icons.Filled.Home,
            tag = "input_address",
            error = errors[Field.ADDRESS],
            keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            onNext = { focus.clearFocus() },
            onChange = { update(input.copy(address = it.take(PersonValidator.ADDRESS_MAX))) },
            singleLine = false,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = { update(PersonInput()) },
                enabled = isDirty,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("btn_clear"),
            ) { Text("Wyczyść") }
            Button(
                onClick = {
                    focus.clearFocus()
                    onShowErrors()
                    if (validation is ValidationResult.Valid) {
                        onSave(validation.person) { result ->
                            duplicateError = when (result) {
                                AddResult.DuplicateEmail -> "Osoba z tym adresem e-mail już istnieje"
                                AddResult.DuplicatePerson -> "Ta osoba (imię, nazwisko, data urodzenia) już istnieje"
                                else -> null
                            }
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("btn_save"),
            ) { Text("Zapisz") }
        }
    }

    if (showDatePicker) {
        val today = LocalDate.now()
        val initial = PersonValidator.parseDate(input.birthDate)
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initial,
            yearRange = (today.year - PersonValidator.MAX_AGE_YEARS.toInt())..today.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    !Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate().isAfter(today)

                override fun isSelectableYear(year: Int): Boolean = year <= today.year
            },
        )
        DatePickerDialog(
            modifier = Modifier.exposeTestTags(),
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { ms ->
                            val date = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                            update(input.copy(birthDate = date.format(PersonValidator.DATE_FORMAT)))
                        }
                        showDatePicker = false
                    },
                    enabled = pickerState.selectedDateMillis != null,
                    modifier = Modifier.testTag("btn_date_ok"),
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }, modifier = Modifier.testTag("btn_date_cancel")) { Text("Anuluj") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (confirmDiscard) {
        AlertDialog(
            modifier = Modifier.exposeTestTags(),
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Porzucić zmiany?") },
            text = { Text("Wprowadzone dane nie zostały zapisane i zostaną utracone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDiscard = false
                        duplicateError = null
                        onDiscard()
                    },
                    modifier = Modifier.testTag("btn_discard_confirm"),
                ) { Text("Porzuć") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }, modifier = Modifier.testTag("btn_discard_cancel")) { Text("Zostań") }
            },
        )
    }
}

/** "01022000" -> "01.02.2000" (ulatwia wpisywanie daty z klawiatury numerycznej). */
private fun autoFormatDate(raw: String): String {
    val text = raw.take(10)
    return if (Regex("^\\d{8}$").matches(text)) {
        "${text.substring(0, 2)}.${text.substring(2, 4)}.${text.substring(4)}"
    } else {
        text
    }
}

@Composable
private fun FormField(
    value: String,
    label: String,
    icon: ImageVector,
    tag: String,
    error: String?,
    keyboard: KeyboardOptions,
    onNext: () -> Unit,
    onChange: (String) -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        trailingIcon = trailing,
        isError = error != null,
        supportingText = {
            if (error != null) {
                Text(error, modifier = Modifier.testTag("${tag}_error"))
            }
        },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 3,
        keyboardOptions = keyboard,
        keyboardActions = KeyboardActions(onNext = { onNext() }, onDone = { onNext() }),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
    )
}
