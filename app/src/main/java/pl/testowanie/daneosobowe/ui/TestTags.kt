package pl.testowanie.daneosobowe.ui

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId

/**
 * Udostepnia testTag jako resource-id (UI Automator / Appium).
 * Dialogi sa osobnymi oknami, wiec kazdy z nich potrzebuje tego modyfikatora osobno.
 */
@OptIn(ExperimentalComposeUiApi::class)
fun Modifier.exposeTestTags(): Modifier = semantics { testTagsAsResourceId = true }
