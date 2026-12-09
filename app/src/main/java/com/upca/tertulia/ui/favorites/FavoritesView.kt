package com.upca.tertulia.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.upca.tertulia.local.FavoriteBookEntity
import com.upca.tertulia.ui.theme.TertuliaTheme

@Composable
fun FavoritesView(
    modifier: Modifier = Modifier
) {
    val viewModel: FavoritesViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadFavorites()
    }

    FavoritesViewContent(
        modifier = modifier,
        uiState = uiState,
        onRemoveClick = viewModel::removeFavorite
    )
}

@Composable
fun FavoritesViewContent(
    modifier: Modifier = Modifier,
    uiState: FavoritesViewState,
    onRemoveClick: (String) -> Unit = {}
) {
    when {
        uiState.isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        uiState.favorites.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ainda não tem livros guardados nos favoritos locais.\nUse o ícone de coração nos clubes ou em Explorar.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = uiState.favorites,
                    key = { it.id }
                ) { favorite ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = favorite.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (favorite.author.isNotBlank()) {
                                    Text(
                                        text = favorite.author,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                val meta = buildString {
                                    if (favorite.pages > 0) append("${favorite.pages} pág. · ")
                                    append(favorite.source)
                                }
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            IconButton(onClick = { onRemoveClick(favorite.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remover dos favoritos",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritesViewPreview() {
    TertuliaTheme {
        FavoritesViewContent(
            uiState = FavoritesViewState(
                favorites = listOf(
                    FavoriteBookEntity(
                        id = "1",
                        title = "Os Maias",
                        author = "Eça de Queirós",
                        pages = 720,
                        source = "Clássicos Portugueses"
                    ),
                    FavoriteBookEntity(
                        id = "2",
                        title = "Ensaio sobre a Cegueira",
                        author = "José Saramago",
                        pages = 312,
                        source = "Open Library"
                    )
                )
            )
        )
    }
}
