package com.mountotech.babynames.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mountotech.babynames.data.BabyNameDetail
import com.mountotech.babynames.data.BabyNameSummary
import com.mountotech.babynames.data.FavoritesManager
import com.mountotech.babynames.data.NameRepository
import com.mountotech.babynames.ui.components.BannerAd
import com.mountotech.babynames.ui.components.NameDetailDialog
import com.mountotech.babynames.ui.theme.BoyPrimary
import com.mountotech.babynames.ui.theme.GirlPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenderSelectionScreen(onGenderSelected: (String) -> Unit, onMenuClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    val favorites by FavoritesManager.favorites.collectAsState()
    
    var selectedNameDetail by remember { mutableStateOf<BabyNameDetail?>(null) }
    var isDetailLoading by remember { mutableStateOf(false) }
    var nameToUnfavorite by remember { mutableStateOf<BabyNameSummary?>(null) }
    
    val context = LocalContext.current
    val tts = remember { TextToSpeech(context) { } }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Baby Names",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Find the perfect name for your little one",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    GenderCard(
                        label = "Little Boy",
                        icon = Icons.Default.Male,
                        color = BoyPrimary,
                        modifier = Modifier.weight(1f)
                    ) { onGenderSelected("Boy") }
                    
                    GenderCard(
                        label = "Little Girl",
                        icon = Icons.Default.Female,
                        color = GirlPrimary,
                        modifier = Modifier.weight(1f)
                    ) { onGenderSelected("Girl") }
                }

                if (favorites.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.Red, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Favorite Names (${favorites.size})",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(favorites) { fav ->
                            val color = if (fav.gender.lowercase() == "boy" || fav.gender.lowercase() == "male") BoyPrimary else GirlPrimary
                            Surface(
                                onClick = {
                                    scope.launch {
                                        isDetailLoading = true
                                        selectedNameDetail = NameRepository.getNameDetail(fav.name)
                                        isDetailLoading = false
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(color.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = fav.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = color,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(text = fav.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        Text(text = fav.origin, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    IconButton(onClick = { nameToUnfavorite = fav }) {
                                        Icon(Icons.Default.Favorite, contentDescription = "Unfavorite", tint = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }

    if (isDetailLoading) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = { },
            properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            text = { 
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        )
    }

    selectedNameDetail?.let { detail ->
        val color = if (detail.gender.lowercase() == "boy" || detail.gender.lowercase() == "male") BoyPrimary else GirlPrimary
        NameDetailDialog(detail, color, tts) { selectedNameDetail = null }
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

@Composable
fun GenderCard(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(180.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(color.copy(alpha = 0.2f), color.copy(alpha = 0.4f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = color
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
