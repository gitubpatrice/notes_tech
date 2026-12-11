package com.filestech.notes_tech.ui.home

import com.filestech.notes_tech.domain.model.NoteColor

/**
 * The home list's filters: its colour (3.7.0, D-053) and its tag (D-061) — a value, or `null` for every
 * note. One parameter of `HomeScreen` for both.
 *
 * The defaults do nothing, as `onFiltreCouleur`'s did: the screen's tests that do not filter leave them out.
 */
data class FiltresDeLaListe(val couleur: (NoteColor?) -> Unit = {}, val etiquette: (String?) -> Unit = {})
