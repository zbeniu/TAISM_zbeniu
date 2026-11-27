package pl.testowanie.daneosobowe.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

/**
 * Baza SQLite z jedna tabela `persons`.
 * Data urodzenia zapisywana jest w formacie ISO (yyyy-MM-dd).
 */
class PersonDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FIRST_NAME TEXT NOT NULL,
                $COL_LAST_NAME TEXT NOT NULL,
                $COL_BIRTH_DATE TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL COLLATE NOCASE UNIQUE,
                $COL_ADDRESS TEXT NOT NULL,
                $COL_CREATED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }

    fun getAll(): List<Person> {
        val result = mutableListOf<Person>()
        readableDatabase.query(
            TABLE, null, null, null, null, null,
            "$COL_LAST_NAME COLLATE LOCALIZED ASC, $COL_FIRST_NAME COLLATE LOCALIZED ASC"
        ).use { c ->
            while (c.moveToNext()) {
                result += Person(
                    id = c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                    firstName = c.getString(c.getColumnIndexOrThrow(COL_FIRST_NAME)),
                    lastName = c.getString(c.getColumnIndexOrThrow(COL_LAST_NAME)),
                    birthDate = LocalDate.parse(c.getString(c.getColumnIndexOrThrow(COL_BIRTH_DATE))),
                    phone = c.getString(c.getColumnIndexOrThrow(COL_PHONE)),
                    email = c.getString(c.getColumnIndexOrThrow(COL_EMAIL)),
                    address = c.getString(c.getColumnIndexOrThrow(COL_ADDRESS)),
                )
            }
        }
        return result
    }

    /** @return id nowego rekordu */
    fun insert(person: Person): Long {
        val values = ContentValues().apply {
            if (person.id > 0) put(COL_ID, person.id) // przywracanie usunietego rekordu (Cofnij)
            put(COL_FIRST_NAME, person.firstName)
            put(COL_LAST_NAME, person.lastName)
            put(COL_BIRTH_DATE, person.birthDate.toString())
            put(COL_PHONE, person.phone)
            put(COL_EMAIL, person.email)
            put(COL_ADDRESS, person.address)
            put(COL_CREATED_AT, System.currentTimeMillis())
        }
        return writableDatabase.insertOrThrow(TABLE, null, values)
    }

    fun delete(id: Long): Boolean =
        writableDatabase.delete(TABLE, "$COL_ID = ?", arrayOf(id.toString())) > 0

    fun deleteAll(): Int = writableDatabase.delete(TABLE, null, null)

    fun emailExists(email: String): Boolean =
        readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLE WHERE $COL_EMAIL = ? COLLATE NOCASE LIMIT 1", arrayOf(email)
        ).use { it.moveToFirst() }

    fun personExists(firstName: String, lastName: String, birthDate: LocalDate): Boolean =
        readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLE WHERE $COL_FIRST_NAME = ? COLLATE NOCASE " +
                "AND $COL_LAST_NAME = ? COLLATE NOCASE AND $COL_BIRTH_DATE = ? LIMIT 1",
            arrayOf(firstName, lastName, birthDate.toString())
        ).use { it.moveToFirst() }

    companion object {
        const val DB_NAME = "dane_osobowe.db"
        const val DB_VERSION = 1
        const val TABLE = "persons"
        const val COL_ID = "id"
        const val COL_FIRST_NAME = "first_name"
        const val COL_LAST_NAME = "last_name"
        const val COL_BIRTH_DATE = "birth_date"
        const val COL_PHONE = "phone"
        const val COL_EMAIL = "email"
        const val COL_ADDRESS = "address"
        const val COL_CREATED_AT = "created_at"
    }
}
