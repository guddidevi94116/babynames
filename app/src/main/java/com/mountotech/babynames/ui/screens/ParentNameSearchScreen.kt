package com.mountotech.babynames.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.mountotech.babynames.data.HistoryManager
import com.mountotech.babynames.ui.theme.BoyPrimary
import com.mountotech.babynames.ui.theme.GirlPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentNameSearchScreen(gender: String, onFindSuggestions: (String, String) -> Unit, onBack: () -> Unit) {
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    val themeColor = if (gender.lowercase() == "boy") BoyPrimary else GirlPrimary
    val context = LocalContext.current

    var expandedFather by remember { mutableStateOf(false) }
    var expandedMother by remember { mutableStateOf(false) }
    
    var history by remember { mutableStateOf(HistoryManager.getParentHistory()) }
    
    val filteredFatherHistory = remember(fatherName, history) {
        if (fatherName.isEmpty()) history else history.filter { it.contains(fatherName, ignoreCase = true) }
    }
    val filteredMotherHistory = remember(motherName, history) {
        if (motherName.isEmpty()) history else history.filter { it.contains(motherName, ignoreCase = true) }
    }

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Parent Mix",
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
                text = "Combine your names",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Text(
                text = "We'll suggest names that share characteristics or letters from both parents.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.Start).padding(bottom = 32.dp)
            )

            // Father Name with History
            ExposedDropdownMenuBox(
                expanded = expandedFather,
                onExpandedChange = { expandedFather = it }
            ) {
                OutlinedTextField(
                    value = fatherName,
                    onValueChange = { 
                        fatherName = it 
                        expandedFather = true
                    },
                    label = { Text("Father's Name") },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor
                    )
                )
                if (filteredFatherHistory.isNotEmpty()) {
                    ExposedDropdownMenu(
                        expanded = expandedFather,
                        onDismissRequest = { expandedFather = false }
                    ) {
                        filteredFatherHistory.forEach { entry ->
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(entry)
                                    }
                                },
                                onClick = {
                                    fatherName = entry
                                    expandedFather = false
                                },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        HistoryManager.deleteParentName(entry)
                                        history = HistoryManager.getParentHistory()
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp), tint = Color.Gray)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mother Name with History
            ExposedDropdownMenuBox(
                expanded = expandedMother,
                onExpandedChange = { expandedMother = it }
            ) {
                OutlinedTextField(
                    value = motherName,
                    onValueChange = { 
                        motherName = it 
                        expandedMother = true
                    },
                    label = { Text("Mother's Name") },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor
                    )
                )
                if (filteredMotherHistory.isNotEmpty()) {
                    ExposedDropdownMenu(
                        expanded = expandedMother,
                        onDismissRequest = { expandedMother = false }
                    ) {
                        filteredMotherHistory.forEach { entry ->
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(entry)
                                    }
                                },
                                onClick = {
                                    motherName = entry
                                    expandedMother = false
                                },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        HistoryManager.deleteParentName(entry)
                                        history = HistoryManager.getParentHistory()
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp), tint = Color.Gray)
                                    }
                                }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = { 
                    HistoryManager.saveParentName(fatherName)
                    HistoryManager.saveParentName(motherName)
                    AdManager.showInterstitial(context as Activity) {
                        onFindSuggestions(fatherName, motherName)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                enabled = fatherName.isNotBlank() && motherName.isNotBlank()
            ) {
                Text("Find Suggestions", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
