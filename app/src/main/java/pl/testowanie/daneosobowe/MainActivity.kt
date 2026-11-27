package pl.testowanie.daneosobowe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import pl.testowanie.daneosobowe.data.PersonDatabase
import pl.testowanie.daneosobowe.data.PersonRepository
import pl.testowanie.daneosobowe.ui.App
import pl.testowanie.daneosobowe.ui.DaneOsoboweTheme

class MainActivity : ComponentActivity() {

    private lateinit var database: PersonDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        database = PersonDatabase(applicationContext)
        val repository = PersonRepository(database)
        setContent {
            DaneOsoboweTheme {
                App(repository)
            }
        }
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }
}
