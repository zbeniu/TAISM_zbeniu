package pl.testowanie.daneosobowe.validation

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

/** Surowe dane wpisane w formularzu. */
data class PersonInput(
    val firstName: String = "",
    val lastName: String = "",
    val birthDate: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
)

enum class Field { FIRST_NAME, LAST_NAME, BIRTH_DATE, PHONE, EMAIL, ADDRESS }

/** Dane po walidacji i normalizacji (gotowe do zapisu). */
data class ValidPerson(
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate,
    val phone: String,
    val email: String,
    val address: String,
)

sealed interface ValidationResult {
    data class Valid(val person: ValidPerson) : ValidationResult
    data class Invalid(val errors: Map<Field, String>) : ValidationResult
}

/**
 * Walidacja danych osobowych. Czysta logika (bez Androida) - testowana jednostkowo.
 */
object PersonValidator {

    const val NAME_MAX = 50
    const val ADDRESS_MIN = 5
    const val ADDRESS_MAX = 200
    const val EMAIL_MAX = 254
    const val MAX_AGE_YEARS = 130L

    val DATE_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT)

    // litery (w tym polskie), spacja, myslnik, apostrof; musi zaczynac i konczyc sie litera
    private val NAME_REGEX = Regex("^\\p{L}(?:[\\p{L}' -]*\\p{L})?$")
    private val PHONE_REGEX = Regex("^\\+?[0-9]{9,15}$")
    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*" +
            "@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$"
    )

    fun validate(input: PersonInput, today: LocalDate = LocalDate.now()): ValidationResult {
        val errors = linkedMapOf<Field, String>()

        val firstName = normalizeName(input.firstName)
        validateName(firstName, "Imię")?.let { errors[Field.FIRST_NAME] = it }

        val lastName = normalizeName(input.lastName)
        validateName(lastName, "Nazwisko")?.let { errors[Field.LAST_NAME] = it }

        val birthDate = parseDate(input.birthDate.trim())
        when {
            input.birthDate.isBlank() -> errors[Field.BIRTH_DATE] = "Data urodzenia jest wymagana"
            birthDate == null -> errors[Field.BIRTH_DATE] = "Niepoprawna data (format DD.MM.RRRR)"
            birthDate.isAfter(today) -> errors[Field.BIRTH_DATE] = "Data urodzenia nie może być z przyszłości"
            birthDate.isBefore(today.minusYears(MAX_AGE_YEARS)) ->
                errors[Field.BIRTH_DATE] = "Data urodzenia nie może być wcześniejsza niż $MAX_AGE_YEARS lat temu"
        }

        val phone = normalizePhone(input.phone)
        when {
            input.phone.isBlank() -> errors[Field.PHONE] = "Numer telefonu jest wymagany"
            !PHONE_REGEX.matches(phone) ->
                errors[Field.PHONE] = "Niepoprawny numer (9–15 cyfr, opcjonalnie z + na początku)"
        }

        val email = input.email.trim().lowercase()
        when {
            email.isEmpty() -> errors[Field.EMAIL] = "Adres e-mail jest wymagany"
            email.length > EMAIL_MAX || !EMAIL_REGEX.matches(email) ->
                errors[Field.EMAIL] = "Niepoprawny adres e-mail"
        }

        val address = input.address.trim().replace(Regex("\\s+"), " ")
        when {
            address.isEmpty() -> errors[Field.ADDRESS] = "Adres jest wymagany"
            address.length < ADDRESS_MIN -> errors[Field.ADDRESS] = "Adres jest za krótki (min. $ADDRESS_MIN znaków)"
            address.length > ADDRESS_MAX -> errors[Field.ADDRESS] = "Adres jest za długi (max $ADDRESS_MAX znaków)"
            address.none { it.isLetter() } -> errors[Field.ADDRESS] = "Adres musi zawierać nazwę ulicy lub miejscowości"
        }

        return if (errors.isEmpty()) {
            ValidationResult.Valid(
                ValidPerson(firstName, lastName, birthDate!!, phone, email, address)
            )
        } else {
            ValidationResult.Invalid(errors)
        }
    }

    fun parseDate(text: String): LocalDate? =
        try {
            LocalDate.parse(text, DATE_FORMAT)
        } catch (e: DateTimeParseException) {
            null
        }

    /**
     * Usuwa nadmiarowe spacje i zamienia pierwsza litere kazdego czlonu na wielka
     * (reszta liter bez zmian, zeby nie psuc nazwisk typu "McDonald" / "O'Brien").
     */
    fun normalizeName(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ")
            .split(" ").joinToString(" ") { word ->
                word.split("-").joinToString("-") { part ->
                    part.replaceFirstChar { it.titlecase() }
                }
            }

    /** Usuwa spacje, myslniki i nawiasy z numeru telefonu. */
    fun normalizePhone(raw: String): String = raw.trim().replace(Regex("[\\s()-]"), "")

    private fun validateName(value: String, label: String): String? = when {
        value.isEmpty() -> "$label jest wymagane"
        value.length < 2 -> "$label musi mieć co najmniej 2 znaki"
        value.length > NAME_MAX -> "$label może mieć maksymalnie $NAME_MAX znaków"
        !NAME_REGEX.matches(value) -> "$label może zawierać tylko litery, spację, myślnik i apostrof"
        else -> null
    }
}
