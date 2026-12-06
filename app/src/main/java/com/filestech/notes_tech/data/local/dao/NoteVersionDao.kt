package com.filestech.notes_tech.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.filestech.notes_tech.data.local.entity.NoteVersionEntity

/** The earlier versions of the notes (3.7.0, D-057) — see [NoteVersionEntity]. */
@Dao
interface NoteVersionDao {

    /** ⚠️ `ABORT`, never `REPLACE`: an id drawn twice is a bug to see, not a version to overwrite. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(version: NoteVersionEntity)

    /** A note's versions, the most recent first. */
    @Query("SELECT * FROM note_versions WHERE note_id = :noteId ORDER BY state_at DESC, rowid DESC")
    suspend fun listForNote(noteId: String): List<NoteVersionEntity>

    /** Keeps a note's [keep] most recent versions; returns how many older ones were deleted. */
    @Query(
        "DELETE FROM note_versions WHERE note_id = :noteId AND id NOT IN (" +
            "SELECT id FROM note_versions WHERE note_id = :noteId ORDER BY state_at DESC, rowid DESC LIMIT :keep)",
    )
    suspend fun keepMostRecent(noteId: String, keep: Int): Int

    /** Every version of a note: a lifetime set, a vault entered or left. */
    @Query("DELETE FROM note_versions WHERE note_id = :noteId")
    suspend fun deleteForNote(noteId: String): Int

    /**
     * The versions in clear of a folder's notes — for a vault, where none may stay: an empty note is never
     * sealed, so converting its folder does not reach it, and a version written while its folder became a
     * vault would come in clear. Returns how many were deleted.
     */
    @Query(
        "DELETE FROM note_versions WHERE encrypted_content IS NULL AND note_id IN " +
            "(SELECT id FROM notes WHERE folder_id = :folderId)",
    )
    suspend fun deleteClearInFolder(folderId: String): Int
}
