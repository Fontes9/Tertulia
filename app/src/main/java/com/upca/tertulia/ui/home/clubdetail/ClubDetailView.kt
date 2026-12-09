package com.upca.tertulia.ui.home.clubdetail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.upca.tertulia.Screen
import com.upca.tertulia.models.Book
import com.upca.tertulia.models.BookClub
import com.upca.tertulia.ui.theme.TertuliaTheme

@Composable
fun ClubDetailView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    clubId: String
) {
    val viewModel: ClubDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(clubId) {
        viewModel.fetchClub(clubId)
    }

    ClubDetailViewContent(
        modifier = modifier,
        uiState = uiState,
        onBookClick = { bookId ->
            navController.navigate(
                Screen.AddBook.route
                    .replace("{clubId}", clubId)
                    .replace("{bookId}", bookId)
            )
        },
        onFinishedChange = { bookId, finished ->
            viewModel.updateBookFinished(bookId, finished)
        },
        onToggleFavorite = viewModel::toggleFavorite,
        onAddBookClick = {
            navController.navigate(
                Screen.AddBook.route
                    .replace("{clubId}", clubId)
                    .replace("{bookId}", "")
            )
        },
        onInviteByEmail = viewModel::inviteMemberByEmail,
        onDismissShareMessage = viewModel::clearShareMessage
    )
}

@Composable
fun ClubDetailViewContent(
    modifier: Modifier = Modifier,
    uiState: ClubDetailViewState,
    onBookClick: (String) -> Unit = {},
    onFinishedChange: (String, Boolean) -> Unit = { _, _ -> },
    onToggleFavorite: (Book) -> Unit = {},
    onAddBookClick: () -> Unit = {},
    onInviteByEmail: (String) -> Unit = {},
    onDismissShareMessage: () -> Unit = {}
) {
    var showInviteDialog by remember { mutableStateOf(false) }
    var inviteEmail by remember { mutableStateOf("") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomEnd
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.club?.name ?: "Clube de Leitura",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (!uiState.club?.description.isNullOrBlank()) {
                                Text(
                                    text = uiState.club?.description ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        OutlinedButton(onClick = {
                            onDismissShareMessage()
                            showInviteDialog = true
                        }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Convidar",
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text("Convidar", maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val memberCount = uiState.club?.owners?.size ?: 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Lidos: ${uiState.finishedBooks}/${uiState.totalBooks}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Páginas: ${uiState.pagesRead}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (memberCount == 1) "1 leitor" else "$memberCount leitores",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            uiState.shareMessage?.let { message ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (uiState.isShareError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    )
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (uiState.isShareError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            when {
                uiState.isLoading && uiState.books.isEmpty() -> {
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
                uiState.books.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ainda não existem livros neste clube.",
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
                            top = 4.dp,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = uiState.books,
                            key = { it.id ?: it.hashCode() }
                        ) { book ->
                            BookViewRow(
                                modifier = Modifier.clickable {
                                    book.id?.let(onBookClick)
                                },
                                book = book,
                                isFavorite = book.id != null && uiState.favoriteIds.contains(book.id),
                                onFavoriteClick = { onToggleFavorite(book) },
                                onFinishedChange = { finished ->
                                    book.id?.let { id ->
                                        onFinishedChange(id, finished)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAddBookClick,
            icon = { Icon(Icons.Default.Add, contentDescription = "Novo livro") },
            text = { Text("Livro") },
            modifier = Modifier.padding(16.dp)
        )
    }

    if (showInviteDialog) {
        AlertDialog(
            onDismissRequest = {
                showInviteDialog = false
                onDismissShareMessage()
            },
            title = { Text("Convidar leitor") },
            text = {
                Column {
                    Text(
                        text = "Introduza o email de outro utilizador registado para partilhar e sincronizar este clube em tempo real.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = inviteEmail,
                        onValueChange = { inviteEmail = it },
                        label = { Text("Email do leitor") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onInviteByEmail(inviteEmail)
                        inviteEmail = ""
                        showInviteDialog = false
                    }
                ) {
                    Text("Adicionar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ClubDetailViewPreview() {
    TertuliaTheme {
        ClubDetailViewContent(
            uiState = ClubDetailViewState(
                club = BookClub(
                    id = "1",
                    name = "Clássicos Portugueses",
                    description = "Leituras mensais",
                    owners = listOf("u1", "u2")
                ),
                books = listOf(
                    Book(id = "b1", title = "Os Maias", author = "Eça de Queirós", pages = 720, suggestedBy = "Sofia", finished = true),
                    Book(id = "b2", title = "Ensaio sobre a Cegueira", author = "José Saramago", pages = 312, suggestedBy = "Miguel", finished = false)
                )
            )
        )
    }
}
