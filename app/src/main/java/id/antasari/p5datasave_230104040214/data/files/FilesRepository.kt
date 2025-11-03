package id.antasari.p5datasave_230104040214.data.files

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class NoteMeta(
    val id: String,
    val title: String,
    val fileName: String,
    val createdAt: Long,
    val updatedAt: Long,
    val length: Int
)

class FilesRepository(private val context: Context) {
    private val notesDir = File(context.filesDir, "keva_notes").apply { mkdirs() }
    private val indexFile = File(notesDir, "_index.json")
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private fun readIndex(): List<NoteMeta> {
        return runCatching {
            if (indexFile.exists()) {
                json.decodeFromString<List<NoteMeta>>(indexFile.readText())
            } else {
                emptyList()
            }
        }.getOrElse { emptyList() }
    }

    private fun writeIndex(notes: List<NoteMeta>) {
        runCatching {
            indexFile.writeText(json.encodeToString(notes))
        }
    }

    private fun slugify(text: String): String {
        return text.trim()
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .take(50)
            .trimEnd('_')
            .ifEmpty { "untitled" }
    }

    fun listNotes(): List<NoteMeta> {
        return readIndex().sortedByDescending { it.updatedAt }
    }

    fun readNote(id: String): Pair<String, String>? {
        val notes = readIndex()
        val note = notes.find { it.id == id } ?: return null
        val file = File(notesDir, note.fileName)
        return if (file.exists()) {
            note.title to file.readText()
        } else {
            null
        }
    }

    fun saveNote(title: String, content: String, id: String? = null): String {
        val notes = readIndex().toMutableList()
        val now = System.currentTimeMillis()

        val noteId = id ?: "note_${now}"
        val fileName = "${slugify(title)}_${noteId}.txt"

        val existingIndex = notes.indexOfFirst { it.id == noteId }

        val meta = if (existingIndex >= 0) {
            // Update existing
            val old = notes[existingIndex]
            notes[existingIndex] = old.copy(
                title = title,
                fileName = fileName,
                updatedAt = now,
                length = content.length
            )
            notes[existingIndex]
        } else {
            // Create new
            val newMeta = NoteMeta(
                id = noteId,
                title = title,
                fileName = fileName,
                createdAt = now,
                updatedAt = now,
                length = content.length
            )
            notes.add(newMeta)
            newMeta
        }

        // Write file
        File(notesDir, fileName).writeText(content)

        // Clean up old file if filename changed
        if (existingIndex >= 0) {
            val oldFileName = readIndex()[existingIndex].fileName
            if (oldFileName != fileName) {
                File(notesDir, oldFileName).delete()
            }
        }

        writeIndex(notes)
        return noteId
    }

    fun deleteNote(id: String): Boolean {
        val notes = readIndex().toMutableList()
        val note = notes.find { it.id == id } ?: return false

        File(notesDir, note.fileName).delete()
        notes.removeAll { it.id == id }
        writeIndex(notes)

        return true
    }
}