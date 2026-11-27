package pl.testowanie.daneosobowe.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pl.testowanie.daneosobowe.validation.ValidPerson

sealed interface AddResult {
    data class Added(val person: Person) : AddResult
    data object DuplicateEmail : AddResult
    data object DuplicatePerson : AddResult
}

/** Dostep do bazy poza watkiem UI. */
class PersonRepository(private val db: PersonDatabase) {

    suspend fun getAll(): List<Person> = withContext(Dispatchers.IO) { db.getAll() }

    suspend fun add(valid: ValidPerson): AddResult = withContext(Dispatchers.IO) {
        when {
            db.emailExists(valid.email) -> AddResult.DuplicateEmail
            db.personExists(valid.firstName, valid.lastName, valid.birthDate) -> AddResult.DuplicatePerson
            else -> {
                val person = Person(
                    firstName = valid.firstName,
                    lastName = valid.lastName,
                    birthDate = valid.birthDate,
                    phone = valid.phone,
                    email = valid.email,
                    address = valid.address,
                )
                AddResult.Added(person.copy(id = db.insert(person)))
            }
        }
    }

    suspend fun delete(person: Person): Boolean = withContext(Dispatchers.IO) { db.delete(person.id) }

    /** Przywraca usuniety rekord (akcja "Cofnij"). */
    suspend fun restore(person: Person): Unit = withContext(Dispatchers.IO) {
        if (!db.emailExists(person.email)) db.insert(person)
    }

    suspend fun deleteAll(): Int = withContext(Dispatchers.IO) { db.deleteAll() }
}
