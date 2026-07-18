package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import com.example.ExpenseFlowApplication
import com.example.data.repository.BackupManager
import com.example.ui.viewmodel.ExpenseViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun SettingsScreen(
    viewModel: ExpenseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val profileName by viewModel.profileName.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val themeAccent by viewModel.themeAccent.collectAsState()
    val amoledBlack by viewModel.amoledBlack.collectAsState()
    val firstDayOfWeek by viewModel.firstDayOfWeek.collectAsState()
    val appLockEnabled by viewModel.appLockEnabled.collectAsState()

    var nameInput by remember { mutableStateOf(profileName) }
    var showAppLockDialog by remember { mutableStateOf(false) }

    val accentOptions = listOf(
        Triple("EMERALD", "Classic Emerald", Color(0xFF006C4C)),
        Triple("COSMIC_SLATE", "Cosmic Slate", Color(0xFF3B5BA9)),
        Triple("LAVENDER", "Calming Lavender", Color(0xFF7545A9)),
        Triple("SUNSET_CORAL", "Sunset Coral", Color(0xFFA53C1B)),
        Triple("MIDNIGHT_ROYAL", "Midnight Royal", Color(0xFF1A237E)),
        Triple("OCEAN_BREEZE", "Ocean Breeze", Color(0xFF006064)),
        Triple("ROSE_BLOSSOM", "Rose Blossom", Color(0xFF880E4F)),
        Triple("YELLOW", "Amber Gold", Color(0xFFE4C54A))
    )

    // Setup file picker for JSON backup restore!
    val restoreFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val jsonText = stream.bufferedReader().use { it.readText() }
                        val app = context.applicationContext as ExpenseFlowApplication
                        val success = BackupManager.importBackup(
                            jsonString = jsonText,
                            categoryDao = app.database.categoryDao(),
                            expenseDao = app.database.expenseDao(),
                            incomeDao = app.database.incomeDao(),
                            groupDao = app.database.groupDao(),
                            settings = app.settingsRepository
                        )
                        if (success) {
                            Toast.makeText(context, "Backup restored successfully! Please restart the app.", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Failed to restore backup. Invalid file format.", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Setup file picker for SQLite DB backup restore!
    val restoreDbLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    val app = context.applicationContext as ExpenseFlowApplication
                    val dbFile = context.getDatabasePath("expenseflow_database")
                    
                    // Close the database to release file locks
                    app.database.close()
                    
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        dbFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    
                    // Delete wal and shm files so that the new db file takes priority
                    val walFile = context.getDatabasePath("expenseflow_database-wal")
                    val shmFile = context.getDatabasePath("expenseflow_database-shm")
                    if (walFile.exists()) walFile.delete()
                    if (shmFile.exists()) shmFile.delete()
                    
                    Toast.makeText(context, "Database restored successfully! Please restart the app.", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Failed to restore database: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        // ==================== Card 1: Profile settings ====================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Local Profile",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        viewModel.updateProfileName(it)
                    },
                    label = { Text("Display Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_name_input")
                )
            }
        }

        // ==================== Card 2: Theme Settings ====================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Theming & Appearance",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                // Theme Mode (System, Light, Dark)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Theme Mode",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modes = listOf("SYSTEM", "LIGHT", "DARK")
                        modes.forEach { mode ->
                            val isSel = themeMode == mode
                            Button(
                                onClick = { viewModel.updateTheme(mode, themeAccent) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(mode.lowercase().capitalize(), fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Theme Accent Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Color Accent",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        accentOptions.chunked(4).forEach { rowOptions ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rowOptions.forEach { (code, name, color) ->
                                    val isSel = themeAccent == code
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(color)
                                            .border(
                                                width = if (isSel) 3.dp else 0.dp,
                                                color = if (isSel) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { viewModel.updateTheme(themeMode, code) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSel) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(Color.White, CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                // AMOLED Black Toggle
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("settings_amoled_black_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "AMOLED Black", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Pure black background in dark theme to save battery on OLED screens",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = amoledBlack,
                        onCheckedChange = { checked ->
                            viewModel.updateAmoledBlack(checked)
                        },
                        modifier = Modifier.testTag("settings_amoled_black_switch")
                    )
                }
            }
        }

        // ==================== Card 3: Week & Lock Preferences ====================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Preferences",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                // First Day of Week row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "First Day of Week", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Used for weekly chart aggregates", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { viewModel.updateFirstDayOfWeek(Calendar.MONDAY) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (firstDayOfWeek == Calendar.MONDAY) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = if (firstDayOfWeek == Calendar.MONDAY) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Mon", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { viewModel.updateFirstDayOfWeek(Calendar.SUNDAY) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (firstDayOfWeek == Calendar.SUNDAY) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = if (firstDayOfWeek == Calendar.SUNDAY) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Sun", fontSize = 11.sp)
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                // Passcode App Lock Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Passcode App Lock", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Require 4-digit PIN on app startup", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = appLockEnabled,
                        onCheckedChange = { checked ->
                            if (checked) {
                                showAppLockDialog = true
                            } else {
                                viewModel.setAppLock(false, null)
                            }
                        }
                    )
                }

                val showSavings by viewModel.showSavings.collectAsState()

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                // Show/Hide Savings Calculation Row
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("settings_show_savings_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Calculate & Show Savings", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Display savings based on your salary & expenses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = showSavings,
                        onCheckedChange = { checked ->
                            viewModel.updateShowSavings(checked)
                        },
                        modifier = Modifier.testTag("settings_show_savings_switch")
                    )
                }
            }
        }

        // ==================== Card 4: Backup, Restore & Export ====================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Backup & Portability",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Your data never leaves your device unless you manually back it up here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // ------------------ SQLite DB BACKUP (.db) ------------------
                Text(
                    text = "Recommended SQLite Backup (.db)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                // Export SQLite Database .db File Button
                Button(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                val app = context.applicationContext as ExpenseFlowApplication
                                val db = app.database
                                // Force checkpoint to flush WAL changes to main DB file
                                try {
                                    db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { it.moveToFirst() }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                                
                                val dbFile = context.getDatabasePath("expenseflow_database")
                                if (dbFile.exists()) {
                                    val cachePath = File(context.cacheDir, "backups")
                                    cachePath.mkdirs()
                                    val backupFile = File(cachePath, "expenseflow_backup.db")
                                    
                                    dbFile.inputStream().use { input ->
                                        backupFile.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    
                                    // Share .db file via Android Action Send
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", backupFile)
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        type = "application/octet-stream"
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Save or Export Database File")
                                    context.startActivity(shareIntent)
                                } else {
                                    Toast.makeText(context, "Database file not found!", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Export failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null)
                        Text("Export SQLite Database (.db)")
                    }
                }

                // Import SQLite Database .db File Button
                OutlinedButton(
                    onClick = { restoreDbLauncher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.FileOpen, contentDescription = null)
                        Text("Import SQLite Database (.db)")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // ------------------ JSON BACKUP (Legacy) ------------------
                Text(
                    text = "Text-based Backup (JSON)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Backup Button (JSON)
                Button(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                val app = context.applicationContext as ExpenseFlowApplication
                                val jsonString = BackupManager.exportBackup(
                                    categoryDao = app.database.categoryDao(),
                                    expenseDao = app.database.expenseDao(),
                                    incomeDao = app.database.incomeDao(),
                                    groupDao = app.database.groupDao(),
                                    settings = app.settingsRepository
                                )

                                // Share backup JSON via Android Action Send
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, jsonString)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Share ExpenseFlow Backup")
                                context.startActivity(shareIntent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Export failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null)
                        Text("Export JSON Backup")
                    }
                }

                // Restore Button (JSON)
                OutlinedButton(
                    onClick = { restoreFileLauncher.launch("application/json") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null)
                        Text("Import JSON Backup")
                    }
                }
            }
        }

        // About / Licensing Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "ExpenseFlow v1.0",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Offline personal finance tracking built with Jetpack Compose.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // ==================== DIALOG PIN: Set Passcode PIN Dialog ====================
    if (showAppLockDialog) {
        var pinInput by remember { mutableStateOf("") }
        var confirmPinInput by remember { mutableStateOf("") }
        var isConfirmMode by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showAppLockDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (!isConfirmMode) "Set App Lock PIN" else "Confirm Your PIN",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = if (!isConfirmMode) pinInput else confirmPinInput,
                        onValueChange = { text ->
                            if (text.length <= 4 && text.all { it.isDigit() }) {
                                if (!isConfirmMode) pinInput = text else confirmPinInput = text
                            }
                        },
                        label = { Text("4-digit PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAppLockDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (!isConfirmMode) {
                                    if (pinInput.length == 4) {
                                        isConfirmMode = true
                                    }
                                } else {
                                    if (pinInput == confirmPinInput) {
                                        viewModel.setAppLock(true, pinInput)
                                        showAppLockDialog = false
                                        Toast.makeText(context, "Passcode lock enabled!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "PINs do not match. Try again.", Toast.LENGTH_SHORT).show()
                                        confirmPinInput = ""
                                        isConfirmMode = false
                                    }
                                }
                            },
                            enabled = if (!isConfirmMode) pinInput.length == 4 else confirmPinInput.length == 4,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (!isConfirmMode) "Next" else "Save")
                        }
                    }
                }
            }
        }
    }
}
