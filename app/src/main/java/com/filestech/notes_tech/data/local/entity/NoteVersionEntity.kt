package com.filestech.notes_tech.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * **An earlier version of a note** (3.7.0, D-057; issue #10, point 2): the title and the text a note had
 * before a writing session changed them.
 *
 * - **Goes with its note**: `ON DELETE CASCADE` — erasing a note for good erases its versions, by the same
 *   `DELETE`, under the same `secure_delete` and the same checkpoint (audit 2026-12-06, P-3).
 * - **A vault note's version is sealed** with the vault's key, as the note is: [title] and [content] are
 *   then empty, and [encryptedContent] holds both — under its own authenticated data (see
 *   `FolderVaultService.sealVersion`), so that a version's blob cannot pass for the note's, nor for
 *   another version's.
 * - **Never in a backup nor an export**: both read `notes` only.
 * - [stateAt]: when the note had this text — its last change before the session —, what the list shows.
 */
@Entity(
    tableName = "note_versions",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(name = "idx_note_versions_note", value = ["note_id", "state_at"])],
)
data class NoteVersionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "note_id")
    val noteId: String,
    @ColumnInfo(name = "state_at")
    val stateAt: Long,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "content")
    val content: String,
    @ColumnInfo(name = "encrypted_content", typeAffinity = ColumnInfo.BLOB)
    val encryptedContent: ByteArray?,
) {
    // A ByteArray compares by reference in a data class: this one compares by content.
    override fun equals(other: Any?): Boolean = other is NoteVersionEntity &&
        id == other.id &&
        noteId == other.noteId &&
        stateAt == other.stateAt &&
        title == other.title &&
        content == other.content &&
        encryptedContent.contentEqualsOrBothNull(other.encryptedContent)

    override fun hashCode(): Int = id.hashCode()

    /** Never the text, even sealed: an entity may end up in a log. */
    override fun toString(): String = "NoteVersion(id=$id, note=$noteId, scellee=${encryptedContent != null})"
}

private fun ByteArray?.contentEqualsOrBothNull(other: ByteArray?): Boolean =
    if (this == null || other == null) this === other else contentEquals(other)
