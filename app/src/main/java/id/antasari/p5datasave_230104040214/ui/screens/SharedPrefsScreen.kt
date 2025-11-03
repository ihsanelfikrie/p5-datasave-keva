package id.antasari.p5datasave_230104040214.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.antasari.p5datasave_230104040214.R
import id.antasari.p5datasave_230104040214.data.prefs.PreferencesRepository

class SharedPrefsViewModel(private val repository: PreferencesRepository) {
    var name by mutableStateOf("")
    var nim by mutableStateOf("")
    var rememberMe by mutableStateOf(false)
    var darkMode by mutableStateOf(false)
    var message by mutableStateOf("")

    var savedName by mutableStateOf("")
    var savedNim by mutableStateOf("")
    var savedRemember by mutableStateOf(false)
    var savedDarkMode by mutableStateOf(false)

    fun save() {
        if (name.isBlank() || nim.isBlank()) {
            message = "Name and NIM are required!"
            return
        }
        if (!nim.all { it.isDigit() }) {
            message = "NIM must be numeric!"
            return
        }

        repository.saveName(name)
        repository.saveNim(nim)
        repository.saveRemember(rememberMe)
        repository.saveDarkMode(darkMode)

        savedName = name
        savedNim = nim
        savedRemember = rememberMe
        savedDarkMode = darkMode

        message = "Data saved successfully!"
    }

    fun load() {
        name = repository.getName()
        nim = repository.getNim()
        rememberMe = repository.getRemember()
        darkMode = repository.getDarkMode()

        savedName = name
        savedNim = nim
        savedRemember = rememberMe
        savedDarkMode = darkMode

        message = if (name.isNotBlank()) "Data loaded!" else "No saved data"
    }

    fun clear() {
        repository.clearAll()
        name = ""
        nim = ""
        rememberMe = false
        darkMode = false
        savedName = ""
        savedNim = ""
        savedRemember = false
        savedDarkMode = false
        message = "All data cleared!"
    }
}

@Composable
fun SharedPrefsScreen(
    onDarkModeChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { PreferencesRepository(context) }
    val viewModel = remember { SharedPrefsViewModel(repository) }

    LaunchedEffect(Unit) {
        viewModel.load()
        onDarkModeChange(viewModel.darkMode)
    }

    LaunchedEffect(viewModel.darkMode) {
        onDarkModeChange(viewModel.darkMode)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header dengan Logo
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.mipmap.ic_launcher),
                contentDescription = "Keva Logo",
                modifier = Modifier.size(80.dp)
            )

            Text(
                text = "Keva",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "SharedPreferences Demo",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Form Section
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
                Text(
                    text = "Input Data",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = viewModel.name,
                    onValueChange = { viewModel.name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = viewModel.nim,
                    onValueChange = { viewModel.nim = it },
                    label = { Text("NIM") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Remember Me")
                    Switch(
                        checked = viewModel.rememberMe,
                        onCheckedChange = { viewModel.rememberMe = it }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Mode")
                    Switch(
                        checked = viewModel.darkMode,
                        onCheckedChange = {
                            viewModel.darkMode = it
                            onDarkModeChange(it)
                        }
                    )
                }
            }
        }

        // Buttons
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
                onClick = { viewModel.load() },
                modifier = Modifier.weight(1f)
            ) {
                Text("LOAD")
            }

            OutlinedButton(
                onClick = { viewModel.clear() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("CLEAR")
            }
        }

        // Message
        if (viewModel.message.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (viewModel.message.contains("success"))
                        MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = viewModel.message,
                    modifier = Modifier.padding(16.dp),
                    color = if (viewModel.message.contains("success"))
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        // Saved Data Preview (Tabel Format)
        if (viewModel.savedName.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Saved Data Preview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )

                    Divider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.3f))

                    // Tabel Format: Label kiri, Nilai kanan
                    SavedDataRow("Name", viewModel.savedName)
                    SavedDataRow("NIM", viewModel.savedNim)
                    SavedDataRow("Remember", if (viewModel.savedRemember) "Yes" else "No")
                    SavedDataRow("Dark Mode", if (viewModel.savedDarkMode) "ON" else "OFF")
                }
            }
        }
    }
}

@Composable
fun SavedDataRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}