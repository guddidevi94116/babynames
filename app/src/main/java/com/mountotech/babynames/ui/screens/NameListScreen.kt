package com.mountotech.babynames.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mountotech.babynames.data.BabyNameDetail
import com.mountotech.babynames.data.BabyNameSummary
import com.mountotech.babynames.data.FavoritesManager
import com.mountotech.babynames.data.NameRepository
import com.mountotech.babynames.ui.components.BannerAd
import com.mountotech.babynames.ui.components.NameDetailDialog
import com.mountotech.babynames.ui.components.NameItem
import com.mountotech.babynames.ui.theme.BoyPrimary
import com.mountotech.babynames.ui.theme.GirlPrimary
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.Done

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NameListScreen(gender: String, origin: String, letter: String, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var names by remember { mutableStateOf<List<BabyNameSummary>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    var selectedNameDetail by remember { mutableStateOf<BabyNameDetail?>(null) }
    var isDetailLoading by remember { mutableStateOf(false) }
    var nameToUnfavorite by remember { mutableStateOf<BabyNameSummary?>(null) }

    var selectedOriginFilter by remember { mutableStateOf<String?>(null) }

    val favorites by FavoritesManager.favorites.collectAsState()
    val themeColor = if (gender.lowercase() == "boy") BoyPrimary else GirlPrimary
    val context = LocalContext.current
    val tts = remember { TextToSpeech(context) { } }

    val uniqueOrigins = remember(names) {
        names.map { it.origin }.distinct().sorted()
    }

    val filteredNames = remember(names, selectedOriginFilter) {
        if (selectedOriginFilter == null) {
            names
        } else {
            names.filter { it.origin == selectedOriginFilter }
        }
    }

    LaunchedEffect(origin, letter, gender) {
        isLoading = true
        names = NameRepository.getNamesByOriginLetterAndGender(origin, letter, gender)
        isLoading = false
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val originTitle = if (origin.isEmpty()) "All" else origin
                        Text(text = "$originTitle Names", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeColor)
                        Text(text = "Starting with '$letter'", style = MaterialTheme.typography.labelSmall)
                    }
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
        },
        bottomBar = {
            BannerAd(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (!isLoading && names.isNotEmpty() && uniqueOrigins.size > 1) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = selectedOriginFilter == null,
                            onClick = { selectedOriginFilter = null },
                            label = { Text("All Origins") },
                            leadingIcon = if (selectedOriginFilter == null) {
                                { Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = themeColor.copy(alpha = 0.1f),
                                selectedLabelColor = themeColor
                            )
                        )
                    }
                    items(uniqueOrigins) { originName ->
                        FilterChip(
                            selected = selectedOriginFilter == originName,
                            onClick = { selectedOriginFilter = if (selectedOriginFilter == originName) null else originName },
                            label = { Text(originName) },
                            leadingIcon = if (selectedOriginFilter == originName) {
                                { Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = themeColor.copy(alpha = 0.1f),
                                selectedLabelColor = themeColor
                            )
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
            }

            if (isLoading) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = themeColor)
                }
            } else if (filteredNames.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No names found for this criteria.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredNames) { babyName ->
                        val isFav = favorites.any { it.name == babyName.name }
                        NameItem(
                            name = babyName, 
                            themeColor = themeColor, 
                            isFavorite = isFav,
                            onFavoriteToggle = { 
                                if (isFav) {
                                    nameToUnfavorite = babyName
                                } else {
                                    FavoritesManager.toggleFavorite(babyName)
                                }
                            },
                            onClick = {
                                scope.launch {
                                    isDetailLoading = true
                                    selectedNameDetail = NameRepository.getNameDetail(babyName.name)
                                    isDetailLoading = false
                                }
                            }
                        )
                    }
                }
            }
            Text(
                text = "Data provided by babynames.netstudy.in",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .align(Alignment.CenterHorizontally),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }
    }

    if (isDetailLoading) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = { },
            properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            text = { 
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = themeColor)
                }
            }
        )
    }

    selectedNameDetail?.let { detail ->
        NameDetailDialog(detail, themeColor, tts) { selectedNameDetail = null }
    }

    nameToUnfavorite?.let { name ->
        AlertDialog(
            onDismissRequest = { nameToUnfavorite = null },
            title = { Text("Remove from Favorites?") },
            text = { Text("Are you sure you want to remove '${name.name}' from your favorite names?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        FavoritesManager.toggleFavorite(name)
                        nameToUnfavorite = null
                    }
                ) {
                    Text("Remove", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { nameToUnfavorite = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
