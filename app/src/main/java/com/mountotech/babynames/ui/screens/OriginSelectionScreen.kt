package com.mountotech.babynames.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import com.mountotech.babynames.data.AdManager
import com.mountotech.babynames.data.BabyNameOrigins
import com.mountotech.babynames.data.HistoryManager
import com.mountotech.babynames.ui.theme.BoyPrimary
import com.mountotech.babynames.ui.theme.GirlPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OriginSelectionScreen(
    gender: String,
    onSearchTriggered: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var startingLetter by remember { mutableStateOf("") }
    var expandedOrigin by remember { mutableStateOf(false) }
    var expandedHistory by remember { mutableStateOf(false) }
    var originSearchQuery by remember { mutableStateOf("") }
    val themeColor = if (gender.lowercase() == "boy") BoyPrimary else GirlPrimary
    
    var history by remember { mutableStateOf(HistoryManager.getPrefixHistory()) }
    val filteredHistory = remember(startingLetter, history) {
        if (startingLetter.isEmpty()) {
            history
        } else {
            history.filter { it.contains(startingLetter, ignoreCase = true) }
        }
    }

    val filteredOrigins = remember(originSearchQuery) {
        if (originSearchQuery.isEmpty()) {
            BabyNameOrigins
        } else {
            BabyNameOrigins.filter { it.contains(originSearchQuery, ignoreCase = true) }
        }
    }

    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Search Names",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = themeColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Manual Search",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Text(
                text = "Filter names by starting letter and origin.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.Start).padding(bottom = 32.dp)
            )

            // Starting Character or Word Input with History
            ExposedDropdownMenuBox(
                expanded = expandedHistory,
                onExpandedChange = { expandedHistory = it }
            ) {
                OutlinedTextField(
                    value = startingLetter,
                    onValueChange = { 
                        startingLetter = it 
                        expandedHistory = true
                    },
                    label = { Text("Search by Letter or Word") },
                    placeholder = { Text("e.g. A, An, or Aar") },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    trailingIcon = {
                        if (startingLetter.isNotEmpty()) {
                            IconButton(onClick = { startingLetter = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor
                    )
                )

                if (filteredHistory.isNotEmpty()) {
                    ExposedDropdownMenu(
                        expanded = expandedHistory,
                        onDismissRequest = { expandedHistory = false }
                    ) {
                        filteredHistory.forEach { entry ->
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(entry)
                                    }
                                },
                                onClick = {
                                    startingLetter = entry
                                    expandedHistory = false
                                },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        HistoryManager.deletePrefix(entry)
                                        history = HistoryManager.getPrefixHistory()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            modifier = Modifier.size(18.dp),
                                            tint = Color.Gray
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Origin Selection Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedOrigin,
                onExpandedChange = { expandedOrigin = !expandedOrigin }
            ) {
                OutlinedTextField(
                    value = originSearchQuery,
                    onValueChange = { 
                        originSearchQuery = it
                        expandedOrigin = true 
                    },
                    label = { Text("Select Origin (Optional)") },
                    placeholder = { Text("e.g. Indian, Arabic") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedOrigin) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor
                    )
                )

                if (filteredOrigins.isNotEmpty()) {
                    ExposedDropdownMenu(
                        expanded = expandedOrigin,
                        onDismissRequest = { expandedOrigin = false }
                    ) {
                        filteredOrigins.take(30).forEach { origin ->
                            DropdownMenuItem(
                                text = { Text(origin.replaceFirstChar { it.uppercase() }) },
                                onClick = {
                                    originSearchQuery = origin
                                    expandedOrigin = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = { 
                    HistoryManager.savePrefix(startingLetter)
                    AdManager.showInterstitial(context as Activity) {
                        onSearchTriggered(originSearchQuery, startingLetter)
                    }
                },
                enabled = startingLetter.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = themeColor,
                    disabledContainerColor = themeColor.copy(alpha = 0.3f)
                )
            ) {
                Text("Show Names", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
