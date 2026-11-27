# Dane Osobowe – aplikacja mobilna (Testowanie Oprogramowania, ćw. 4 i 5)

Aplikacja Android do przechowywania danych osobowych: imię, nazwisko, data urodzenia,
numer telefonu, e-mail, adres.

## Technologie
- **Kotlin** 1.9.24
- **Jetpack Compose** (BOM 2024.09.00, Material 3)
- **SQLite** (`SQLiteOpenHelper`, bez dodatkowych bibliotek ORM)
- **Kotlin Coroutines** (operacje na bazie poza wątkiem UI)
- **Android Gradle Plugin** 8.5.2, Gradle 8.9, JDK 17+
- **JUnit 4** – testy jednostkowe walidacji
- minSdk 26 (Android 8.0), targetSdk 34

## Funkcje
- **Ekran główny** z trzema przyciskami: *Dodaj osobę*, *Wyświetl listę danych*, *Usuń osobę*
  oraz licznikiem zapisanych osób.
- **Bottom tab bar** (Dodaj / Lista / Usuń) – te same opcje co przyciski.
- **Back button** w górnym pasku + obsługa systemowego przycisku „wstecz”.
- **Dodawanie osoby** – formularz z walidacją:
  - imię / nazwisko: 2–50 znaków, litery (w tym polskie), spacja, myślnik, apostrof;
  - data urodzenia: format `DD.MM.RRRR` lub wybór z kalendarza, data musi istnieć,
    nie może być z przyszłości ani starsza niż 130 lat;
  - telefon: 9–15 cyfr, opcjonalnie `+` (spacje, myślniki i nawiasy są usuwane);
  - e-mail: poprawny format, unikalny w bazie (bez rozróżniania wielkości liter);
  - adres: 5–200 znaków, musi zawierać litery;
  - blokada duplikatów (ta sama osoba: imię + nazwisko + data urodzenia);
  - pytanie o porzucenie niezapisanych zmian przy wyjściu.
- **Lista osób** – sortowanie po nazwisku, wyszukiwarka, wiek liczony z daty urodzenia,
  komunikat przy pustej liście.
- **Usuwanie** – usuwanie pojedynczych rekordów lub wszystkich, z potwierdzeniem
  w oknie dialogowym i możliwością cofnięcia (*Cofnij* w snackbarze).
- Dane przetrwają zamknięcie aplikacji (SQLite), a formularz – obrót ekranu.
- Elementy UI mają `testTag` widoczne jako `resource-id` (do testów Espresso / Appium / UI Automator).

## Budowanie
```bash
./gradlew testDebugUnitTest   # testy jednostkowe
./gradlew assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease     # app/build/outputs/apk/release/app-release.apk
```

## Instalacja przez adb
```bash
adb install -r app-release.apk
adb shell am start -n pl.testowanie.daneosobowe/.MainActivity
```
