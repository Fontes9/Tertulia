package com.upca.tertulia.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.upca.tertulia.Screen
import com.upca.tertulia.ui.theme.TertuliaTheme

data class BottomBarItem(
    val icon: ImageVector,
    val label: String,
    val route: String
)

@Composable
fun MyBottomBar(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    val items = listOf(
        BottomBarItem(Icons.Default.Home, "Clubes", Screen.Home.route),
        BottomBarItem(Icons.Default.Search, "Explorar", Screen.Explore.route),
        BottomBarItem(Icons.Default.Favorite, "Favoritos", Screen.Favorites.route)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(modifier = modifier) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(Screen.Home.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyBottomBarPreview() {
    TertuliaTheme {
        MyBottomBar()
    }
}
