package com.mountotech.babynames

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.android.gms.ads.MobileAds
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ContactSupport
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mountotech.babynames.data.AdManager
import com.mountotech.babynames.data.FavoritesManager
import com.mountotech.babynames.data.HistoryManager
import com.mountotech.babynames.ui.screens.*
import com.mountotech.babynames.ui.theme.BabyNamesTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this) { }
        AdManager.loadInterstitial(this)
        FavoritesManager.init(this)
        HistoryManager.init(this)
        enableEdgeToEdge()
        setContent {
            BabyNamesTheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            modifier = Modifier.fillMaxWidth(0.7f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Baby Names",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { scope.launch { drawerState.close() } }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Drawer")
                                }
                            }
                            HorizontalDivider()
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                label = { Text("Dashboard") },
                                selected = false,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate("gender_selection") {
                                        popUpTo(0)
                                    }
                                }
                            )
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Default.PrivacyTip, contentDescription = null) },
                                label = { Text("Privacy Policy") },
                                selected = false,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://mountotechprivacypolicy.blogspot.com/2026/05/privacy-policy-formountotech.html"))
                                    startActivity(intent)
                                }
                            )
                            NavigationDrawerItem(
                                icon = { Icon(Icons.Default.Star, contentDescription = null) },
                                label = { Text("Rate Us") },
                                selected = false,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
                                    try {
                                        startActivity(intent)
                                    } catch (_: Exception) {
                                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")))
                                    }
                                }
                            )
                            NavigationDrawerItem(
                                icon = { Icon(Icons.AutoMirrored.Filled.ContactSupport, contentDescription = null) },
                                label = { Text("Contact Us") },
                                selected = false,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:mounto.tech@gmail.com")
                                        putExtra(Intent.EXTRA_SUBJECT, "Query about Baby Names App")
                                    }
                                    startActivity(intent)
                                }
                            )

                            Spacer(modifier = Modifier.weight(1f))
                            
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Version 1.0.0",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Developer: Sandip Jha",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Mounto Tech Pvt Ltd",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                ) {
                    NavHost(navController = navController, startDestination = "gender_selection") {
                        composable("gender_selection") {
                            GenderSelectionScreen(
                                onGenderSelected = { gender ->
                                    navController.navigate("action_selection/$gender")
                                },
                                onMenuClick = {
                                    scope.launch { drawerState.open() }
                                }
                            )
                        }
                        composable(
                            "action_selection/{gender}",
                            arguments = listOf(navArgument("gender") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val gender = backStackEntry.arguments?.getString("gender") ?: ""
                            ActionSelectionScreen(
                                gender = gender,
                                onSearchManually = { navController.navigate("origin_selection/$gender") },
                                onSearchByParents = { navController.navigate("parent_search/$gender") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            "parent_search/{gender}",
                            arguments = listOf(navArgument("gender") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val gender = backStackEntry.arguments?.getString("gender") ?: ""
                            ParentNameSearchScreen(
                                gender = gender,
                                onFindSuggestions = { father, mother ->
                                    navController.navigate("parent_search_result/$gender/$father/$mother")
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            "parent_search_result/{gender}/{father}/{mother}",
                            arguments = listOf(
                                navArgument("gender") { type = NavType.StringType },
                                navArgument("father") { type = NavType.StringType },
                                navArgument("mother") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val gender = backStackEntry.arguments?.getString("gender") ?: ""
                            val father = backStackEntry.arguments?.getString("father") ?: ""
                            val mother = backStackEntry.arguments?.getString("mother") ?: ""
                            ParentSearchResultScreen(
                                gender = gender,
                                fatherName = father,
                                motherName = mother,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            "origin_selection/{gender}",
                            arguments = listOf(navArgument("gender") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val gender = backStackEntry.arguments?.getString("gender") ?: ""
                            OriginSelectionScreen(
                                gender = gender,
                                onSearchTriggered = { origin, letter ->
                                    val encodedOrigin = origin.ifEmpty { "none" }
                                    val encodedLetter = letter.ifEmpty { "any" }
                                    navController.navigate("name_list/$gender/$encodedOrigin/$encodedLetter")
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            "name_list/{gender}/{origin}/{letter}",
                            arguments = listOf(
                                navArgument("gender") { type = NavType.StringType },
                                navArgument("origin") { type = NavType.StringType },
                                navArgument("letter") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val gender = backStackEntry.arguments?.getString("gender") ?: ""
                            val origin = backStackEntry.arguments?.getString("origin").let { 
                                if (it == "none") "" else it ?: "" 
                            }
                            val letter = backStackEntry.arguments?.getString("letter").let {
                                if (it == "any") "" else it ?: ""
                            }
                            NameListScreen(
                                gender = gender,
                                origin = origin,
                                letter = letter,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
