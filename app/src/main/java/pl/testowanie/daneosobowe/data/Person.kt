package pl.testowanie.daneosobowe.data

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

/** Rekord danych osobowych przechowywany w bazie SQLite. */
data class Person(
    val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate,
    val phone: String,
    val email: String,
    val address: String,
) {
    val fullName: String get() = "$firstName $lastName"

    fun age(today: LocalDate = LocalDate.now()): Int = Period.between(birthDate, today).years

    val birthDateText: String get() = birthDate.format(DISPLAY_DATE)

    companion object {
        val DISPLAY_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    }
}
