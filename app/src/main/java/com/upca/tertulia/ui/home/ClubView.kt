package com.upca.tertulia.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.upca.tertulia.Screen
import com.upca.tertulia.models.BookClub
import com.upca.tertulia.ui.theme.TertuliaTheme

@Composable
fun ClubView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    val viewModel: ClubViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchClubs()
    }

    ClubViewContent(
        modifier = modifier,
        uiState = uiState,
        onClubClick = { clubId ->
            navController.navigate(
                Screen.ClubDetail.route.replace("{clubId}", clubId)
            )
        },
        onAddClubClick = {
            navController.navigate(Screen.AddClub.route)
        }
    )
}

@Composable
fun ClubViewContent(
    modifier: Modifier = Modifier,
    uiState: ClubViewState,
    onClubClick: (String) -> Unit = {},
    onAddClubClick: () -> Unit = {}
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomEnd
    ) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            uiState.clubs.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ainda não pertence a nenhum clube de leitura.\nToque em \"Novo clube\" para começar.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.clubs,
                        key = { it.id ?: it.hashCode() }
                    ) { club ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    club.id?.let(onClubClick)
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = club.name ?: "Clube sem nome",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (!club.description.isNullOrBlank()) {
                                    Text(
                                        text = club.description ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                val memberCount = club.owners?.size ?: 1
                                Text(
                                    text = if (memberCount == 1) "1 leitor" else "$memberCount leitores",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAddClubClick,
            icon = { Icon(Icons.Default.Add, contentDescription = "Novo clube") },
            text = { Text("Novo clube") },
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ClubViewPreview() {
    TertuliaTheme {
        ClubViewContent(
            uiState = ClubViewState(
                clubs = listOf(
                    BookClub(
                        id = "1",
                        name = "Clássicos Portugueses",
                        description = "Leituras mensais de Eça, Saramago e Pessoa",
                        owners = listOf("u1", "u2", "u3")
                    ),
                    BookClub(
                        id = "2",
                        name = "Ficção Científica",
                        description = "Um livro por mês",
                        owners = listOf("u1")
                    )
                )
            )
        )
    }
}
