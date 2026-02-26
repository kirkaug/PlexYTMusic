package com.example.plexytmusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.plexytmusic.playback.PlayerViewModel
import com.example.plexytmusic.ui.browse.BrowseScreen
import com.example.plexytmusic.ui.browse.BrowseViewModel
import com.example.plexytmusic.ui.navigation.Screen
import com.example.plexytmusic.ui.nowplaying.MiniPlayer
import com.example.plexytmusic.ui.nowplaying.NowPlayingScreen
import com.example.plexytmusic.ui.queue.QueueScreen
import com.example.plexytmusic.ui.settings.SettingsScreen
import com.example.plexytmusic.ui.theme.PlexYTMusicTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlexYTMusicTheme {
                PlexYTMusicApp()
            }
        }
    }
}

@Composable
private fun PlexYTMusicApp() {
    val navController = rememberNavController()
    val playerViewModel: PlayerViewModel = hiltViewModel()
    val browseViewModel: BrowseViewModel = hiltViewModel()

    val bottomNavItems = listOf(
        Triple(Screen.Browse, "Browse", Icons.Default.LibraryMusic),
        Triple(Screen.Queue, "Queue", Icons.Default.QueueMusic),
        Triple(Screen.Settings, "Settings", Icons.Default.Settings),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isNowPlayingScreen = currentRoute == Screen.NowPlaying.route

    Scaffold(
        bottomBar = {
            Column {
                // Mini player sits above the nav bar when not on NowPlaying screen
                if (!isNowPlayingScreen) {
                    MiniPlayer(
                        viewModel = playerViewModel,
                        onClick = { navController.navigate(Screen.NowPlaying.route) },
                    )
                }
                if (!isNowPlayingScreen) {
                    NavigationBar {
                        bottomNavItems.forEach { (screen, label, icon) ->
                            NavigationBarItem(
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                selected = navBackStackEntry?.destination?.hierarchy
                                    ?.any { it.route == screen.route } == true,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Browse.route,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(Screen.Browse.route) {
                    BrowseScreen(
                        browseViewModel = browseViewModel,
                        playerViewModel = playerViewModel,
                        onAlbumClick = { /* navigate to album detail */ },
                        onArtistClick = { /* navigate to artist detail */ },
                    )
                }

                composable(Screen.Queue.route) {
                    QueueScreen(viewModel = playerViewModel)
                }

                composable(Screen.NowPlaying.route) {
                    NowPlayingScreen(
                        viewModel = playerViewModel,
                        onQueueClick = { navController.navigate(Screen.Queue.route) },
                    )
                }

                composable(Screen.Settings.route) {
                    SettingsScreen()
                }
            }
        }
    }
}
