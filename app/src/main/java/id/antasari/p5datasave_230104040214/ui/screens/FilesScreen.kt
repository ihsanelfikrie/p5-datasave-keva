package id.antasari.p5datasave_230104040214.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.antasari.p5datasave_230104040214.data.files.FilesRepository
import id.antasari.p5datasave_230104040214.data.files.NoteMeta
import java.text.SimpleDateFormat
import java.util.*

class FilesViewModel(private val repository: FilesRepository) {
    var currentId by mutableStateOf<String?>(null)
    var title by mutableStateOf("")
    var note by mutableStateOf("")
    var isNewFileMode by mutableStateOf(false)  // ⬅️ UBAH NAMA
    var notes by mutableStateOf<List<NoteMeta>>(emptyList())
    var message by mutableStateOf("")
    var showReadDialog by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)

    fun refreshList() {
        notes = repository.listNotes()
    }

    fun toggleNewFileMode(enabled: Boolean) {  // ⬅️ UBAH NAMA FUNGSI
        isNewFileMode = enabled
        if (enabled) {
            currentId = null
            title = ""
            note = ""
            message = "New file mode: enter title and note"
        }
    }

    fun loadNote(id: String) {
        val data = repository.readNote(id)
        if (data != null) {
            currentId = id
            title = data.first
            note = data.second
            isNewFileMode = false
            message = "Loaded: ${data.first}"
        } else {
            message = "Failed to load note"
        }
    }

    fun save() {
        if (title.isBlank() || note.isBlank()) {
            message = "Title and Note are required!"
            return
        }

        val savedId = repository.saveNote(title, note, currentId)
        currentId = savedId
        isNewFileMode = false
        refreshList()
        message = "Note saved: $title"
    }

    fun read() {
        if (notes.isEmpty()) {
            message = "No saved files"
            return
        }
        showReadDialog = true
    }

    fun delete() {
        if (notes.isEmpty()) {
            message = "No files to delete"
            return
        }
        showDeleteDialog = true
    }

    fun deleteById(id: String) {
        val success = repository.deleteNote(id)
        if (success) {
            if (currentId == id) {
                currentId = null
                title = ""
                note = ""
            }
            refreshList()
            message = "Note deleted"
        } else {
            message = "Failed to delete note"
        }
        showDeleteDialog = false
    }
}

@Composable
fun FilesScreen() {
    val context = LocalContext.current
    val repository = remember { FilesRepository(context) }
    val viewModel = remember { FilesViewModel(repository) }

    LaunchedEffect(Unit) {
        viewModel.refreshList()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "File Handling Demo",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            text = "Saved files: ${viewModel.notes.size}",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Form Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = viewModel.title,
                            onValueChange = { viewModel.title = it },
                            label = { Text("Title") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.note,
                            onValueChange = { viewModel.note = it },
                            label = { Text("Note") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            maxLines = 8
                        )

                        Text(
                            text = "Characters: ${viewModel.note.length}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("New File")
                            Switch(
                                checked = viewModel.isNewFileMode,  // ⬅️ UPDATE
                                onCheckedChange = { viewModel.toggleNewFileMode(it) }  // ⬅️ UPDATE
                            )
                        }
                    }
                }
            }

            // Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.save() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("SAVE")
                    }

                    OutlinedButton(
                        onClick = { viewModel.read() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("READ")
                    }

                    OutlinedButton(
                        onClick = { viewModel.delete() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("DELETE")
                    }
                }
            }

            // Message
            if (viewModel.message.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                viewModel.message.contains("saved") || viewModel.message.contains("Loaded") ->
                                    MaterialTheme.colorScheme.primaryContainer
                                viewModel.message.contains("deleted") || viewModel.message.contains("Failed") ->
                                    MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.tertiaryContainer
                            }
                        )
                    ) {
                        Text(
                            text = viewModel.message,
                            modifier = Modifier.padding(16.dp),
                            color = when {
                                viewModel.message.contains("saved") || viewModel.message.contains("Loaded") ->
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                viewModel.message.contains("deleted") || viewModel.message.contains("Failed") ->
                                    MaterialTheme.colorScheme.onErrorContainer
                                else -> MaterialTheme.colorScheme.onTertiaryContainer
                            }
                        )
                    }
                }
            }

            // Saved Files List
            if (viewModel.notes.isNotEmpty()) {
                item {
                    Text(
                        text = "Saved Files",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(viewModel.notes) { note ->
                    FileRowItem(
                        note = note,
                        isSelected = viewModel.currentId == note.id,
                        onClick = { viewModel.loadNote(note.id) }
                    )
                }
            }
        }

        // Read Dialog
        if (viewModel.showReadDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.showReadDialog = false },
                title = { Text("Select File to Read") },
                text = {
                    Column {
                        viewModel.notes.forEach { note ->
                            FilePickerRowItem(
                                note = note,
                                onClick = {
                                    viewModel.loadNote(note.id)
                                    viewModel.showReadDialog = false
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.showReadDialog = false }) {
                        Text("CANCEL")
                    }
                }
            )
        }

        // Delete Dialog
        if (viewModel.showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.showDeleteDialog = false },
                title = { Text("Select File to Delete") },
                text = {
                    Column {
                        viewModel.notes.forEach { note ->
                            FilePickerRowItem(
                                note = note,
                                onClick = { viewModel.deleteById(note.id) }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.showDeleteDialog = false }) {
                        Text("CANCEL")
                    }
                }
            )
        }
    }
}

@Composable
fun FileRowItem(
    note: NoteMeta,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = if (isSelected)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${note.length} chars • ${formatDate(note.updatedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun FilePickerRowItem(
    note: NoteMeta,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${note.length} chars • ${formatDate(note.updatedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}