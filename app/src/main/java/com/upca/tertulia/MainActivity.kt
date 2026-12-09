package com.upca.tertulia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.upca.tertulia.ui.components.MyBottomBar
import com.upca.tertulia.ui.components.MyTopBar
import com.upca.tertulia.ui.explore.ExploreBooksView
import com.upca.tertulia.ui.favorites.FavoritesView
import com.upca.tertulia.ui.home.AddClubView
import com.upca.tertulia.ui.home.ClubView
import com.upca.tertulia.ui.home.clubdetail.AddBookView
import com.upca.tertulia.ui.home.clubdetail.ClubDetailView
import com.upca.tertulia.ui.login.LoginView
import com.upca.tertulia.ui.theme.TertuliaTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

const val TAG = "Tertulia"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            var title by remember { mutableStateOf("Tertúlia") }
            var isBaseScreen by remember { mutableStateOf(true) }
            var showBottomBar by remember { mutableStateOf(false) }
            var topBarActions by remember { mutableStateOf<@Composable () -> Unit>({}) }

            val startDestination = if (auth.currentUser?.uid != null) {
                Screen.Home.route
            } else {
                Screen.Login.route
            }

            val logoutAction: @Composable () -> Unit = {
                TextButton(
                    onClick = {
                        auth.signOut()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                ) {
                    Text("Sair")
                }
            }

            TertuliaTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        MyTopBar(
                            navController = navController,
                            title = title,
                            isBaseScreen = isBaseScreen,
                            actions = topBarActions
                        )
                    },
                    bottomBar = {
                        if (showBottomBar) {
                            MyBottomBar(navController = navController)
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(route = Screen.Login.route) {
                            isBaseScreen = true
                            showBottomBar = false
                            title = "Tertúlia"
                            topBarActions = {}
                            LoginView(navController = navController)
                        }
                        composable(route = Screen.Home.route) {
                            isBaseScreen = true
                            showBottomBar = true
                            title = "Os meus clubes"
                            topBarActions = logoutAction
                            ClubView(navController = navController)
                        }
                        composable(route = Screen.Explore.route) {
                            isBaseScreen = true
                            showBottomBar = true
                            title = "Explorar livros"
                            topBarActions = logoutAction
                            ExploreBooksView()
                        }
                        composable(route = Screen.Favorites.route) {
                            isBaseScreen = true
                            showBottomBar = true
                            title = "Favoritos (Room)"
                            topBarActions = logoutAction
                            FavoritesView()
                        }
                        composable(route = Screen.AddClub.route) {
                            isBaseScreen = false
                            showBottomBar = false
                            title = "Novo clube"
                            topBarActions = {}
                            AddClubView(navController = navController)
                        }
                        composable(route = Screen.ClubDetail.route) { backStackEntry ->
                            val clubId = backStackEntry.arguments?.getString("clubId") ?: return@composable
                            isBaseScreen = false
                            showBottomBar = false
                            title = "Leituras"
                            topBarActions = {}
                            ClubDetailView(
                                navController = navController,
                                clubId = clubId
                            )
                        }
                        composable(route = Screen.AddBook.route) { backStackEntry ->
                            val clubId = backStackEntry.arguments?.getString("clubId") ?: return@composable
                            val rawBookId = backStackEntry.arguments?.getString("bookId")
                            val bookId = if (rawBookId.isNullOrEmpty()) null else rawBookId
                            isBaseScreen = false
                            showBottomBar = false
                            title = if (bookId == null) "Novo livro" else "Editar livro"
                            topBarActions = {}
                            AddBookView(
                                navController = navController,
                                clubId = clubId,
                                bookId = bookId
                            )
                        }
                    }
                }
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Explore : Screen("explore")
    object Favorites : Screen("favorites")
    object AddClub : Screen("add_club")
    object ClubDetail : Screen("club_detail/{clubId}")
    object AddBook : Screen("add_book/{clubId}/{bookId}")
}
