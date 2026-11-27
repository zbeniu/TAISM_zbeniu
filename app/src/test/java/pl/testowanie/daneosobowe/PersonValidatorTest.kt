package pl.testowanie.daneosobowe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.testowanie.daneosobowe.ui.ageLabel
import pl.testowanie.daneosobowe.validation.Field
import pl.testowanie.daneosobowe.validation.PersonInput
import pl.testowanie.daneosobowe.validation.PersonValidator
import pl.testowanie.daneosobowe.validation.ValidationResult
import java.time.LocalDate

class PersonValidatorTest {

    private val today = LocalDate.of(2026, 11, 27)

    private val valid = PersonInput(
        firstName = "Jan",
        lastName = "Kowalski",
        birthDate = "15.03.1990",
        phone = "+48 600 123 456",
        email = "Jan.Kowalski@Example.com",
        address = "ul. Długa 5, 00-001 Warszawa",
    )

    private fun errors(input: PersonInput): Map<Field, String> =
        when (val r = PersonValidator.validate(input, today)) {
            is ValidationResult.Invalid -> r.errors
            is ValidationResult.Valid -> emptyMap()
        }

    @Test
    fun poprawne_dane_przechodza_walidacje_i_sa_normalizowane() {
        val r = PersonValidator.validate(valid, today)
        assertTrue(r is ValidationResult.Valid)
        val p = (r as ValidationResult.Valid).person
        assertEquals("+48600123456", p.phone)
        assertEquals("jan.kowalski@example.com", p.email)
        assertEquals(LocalDate.of(1990, 3, 15), p.birthDate)
    }

    @Test
    fun puste_pola_sa_bledem() {
        val e = errors(PersonInput())
        assertEquals(Field.entries.toSet(), e.keys)
    }

    @Test
    fun pola_ze_spacjami_sa_traktowane_jak_puste() {
        val e = errors(valid.copy(firstName = "   ", address = "   "))
        assertTrue(Field.FIRST_NAME in e)
        assertTrue(Field.ADDRESS in e)
    }

    @Test
    fun imie_akceptuje_polskie_znaki_myslnik_i_apostrof() {
        assertTrue(errors(valid.copy(firstName = "Łucja", lastName = "Kowalska-Żółć")).isEmpty())
        assertTrue(errors(valid.copy(lastName = "O'Brien")).isEmpty())
        assertTrue(errors(valid.copy(firstName = "Anna Maria")).isEmpty())
    }

    @Test
    fun imie_z_cyframi_lub_znakami_specjalnymi_jest_bledem() {
        assertTrue(Field.FIRST_NAME in errors(valid.copy(firstName = "Jan2")))
        assertTrue(Field.LAST_NAME in errors(valid.copy(lastName = "Kowal@ski")))
        assertTrue(Field.LAST_NAME in errors(valid.copy(lastName = "-Kowalski")))
        assertTrue(Field.FIRST_NAME in errors(valid.copy(firstName = "J")))
    }

    @Test
    fun normalizacja_imienia() {
        assertEquals("Jan Maria", PersonValidator.normalizeName("  jan   maria "))
        assertEquals("Kowalska-Nowak", PersonValidator.normalizeName("kowalska-nowak"))
        assertEquals("McDonald", PersonValidator.normalizeName("McDonald"))
    }

    @Test
    fun data_w_przyszlosci_jest_bledem() {
        assertTrue(Field.BIRTH_DATE in errors(valid.copy(birthDate = "28.11.2026")))
        assertFalse(Field.BIRTH_DATE in errors(valid.copy(birthDate = "27.11.2026")))
    }

    @Test
    fun nieistniejaca_data_jest_bledem() {
        assertTrue(Field.BIRTH_DATE in errors(valid.copy(birthDate = "31.02.2000")))
        assertTrue(Field.BIRTH_DATE in errors(valid.copy(birthDate = "29.02.2023")))
        assertFalse(Field.BIRTH_DATE in errors(valid.copy(birthDate = "29.02.2024")))
        assertTrue(Field.BIRTH_DATE in errors(valid.copy(birthDate = "00.01.2000")))
    }

    @Test
    fun zly_format_daty_jest_bledem() {
        assertTrue(Field.BIRTH_DATE in errors(valid.copy(birthDate = "2000-01-01")))
        assertTrue(Field.BIRTH_DATE in errors(valid.copy(birthDate = "1.1.2000")))
        assertTrue(Field.BIRTH_DATE in errors(valid.copy(birthDate = "abc")))
    }

    @Test
    fun zbyt_stara_data_jest_bledem() {
        assertTrue(Field.BIRTH_DATE in errors(valid.copy(birthDate = "01.01.1850")))
    }

    @Test
    fun telefon() {
        assertNull(errors(valid.copy(phone = "600123456"))[Field.PHONE])
        assertNull(errors(valid.copy(phone = "600-123-456"))[Field.PHONE])
        assertNull(errors(valid.copy(phone = "+48 (22) 123 45 67"))[Field.PHONE])
        assertTrue(Field.PHONE in errors(valid.copy(phone = "12345")))
        assertTrue(Field.PHONE in errors(valid.copy(phone = "600abc456")))
        assertTrue(Field.PHONE in errors(valid.copy(phone = "1234567890123456")))
        assertTrue(Field.PHONE in errors(valid.copy(phone = "48+600123456")))
    }

    @Test
    fun email() {
        assertNull(errors(valid.copy(email = "a.b+test@sub.domena.pl"))[Field.EMAIL])
        listOf("jan", "jan@", "@domena.pl", "jan@domena", "jan@@domena.pl", "jan kowalski@wp.pl", "jan@domena.p")
            .forEach { assertTrue(it, Field.EMAIL in errors(valid.copy(email = it))) }
    }

    @Test
    fun adres() {
        assertTrue(Field.ADDRESS in errors(valid.copy(address = "ul.")))
        assertTrue(Field.ADDRESS in errors(valid.copy(address = "12345 67")))
        assertTrue(Field.ADDRESS in errors(valid.copy(address = "a".repeat(201))))
        assertNull(errors(valid.copy(address = "Kraków"))[Field.ADDRESS])
    }

    @Test
    fun odmiana_wieku() {
        assertEquals("1 rok", ageLabel(1))
        assertEquals("2 lata", ageLabel(2))
        assertEquals("5 lat", ageLabel(5))
        assertEquals("12 lat", ageLabel(12))
        assertEquals("22 lata", ageLabel(22))
        assertEquals("0 lat", ageLabel(0))
    }
}
