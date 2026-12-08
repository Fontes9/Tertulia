package com.upca.tertulia.ui.home.clubdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.upca.tertulia.ui.theme.TertuliaTheme

@Composable
fun AddBookView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    clubId: String,
    bookId: String? = null
) {
    val viewModel: AddBookViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val isEdit = !bookId.isNullOrEmpty()

    LaunchedEffect(bookId) {
        if (!bookId.isNullOrEmpty()) {
            viewModel.fetchBook(clubId, bookId)
        }
    }

    AddBookViewContent(
        modifier = modifier,
        uiState = uiState,
        isEdit = isEdit,
        onTitleChange = viewModel::editTitle,
        onAuthorChange = viewModel::editAuthor,
        onPagesChange = viewModel::editPages,
        onSuggestedByChange = viewModel::editSuggestedBy,
        onSaveClick = {
            viewModel.saveBook(clubId, bookId) {
                navController.popBackStack()
            }
        },
        onDeleteClick = {
            if (!bookId.isNullOrEmpty()) {
                viewModel.deleteBook(clubId, bookId) {
                    navController.popBackStack()
                }
            }
        }
    )
}

@Composable
fun AddBookViewContent(
    modifier: Modifier = Modifier,
    uiState: AddBookViewState,
    isEdit: Boolean = false,
    onTitleChange: (String) -> Unit = {},
    onAuthorChange: (String) -> Unit = {},
    onPagesChange: (String) -> Unit = {},
    onSuggestedByChange: (String) -> Unit = {},
    onSaveClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            label = { Text("Título do livro") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.author,
            onValueChange = onAuthorChange,
            label = { Text("Autor") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.pagesText,
            onValueChange = onPagesChange,
            label = { Text("Número de páginas") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.suggestedBy,
            onValueChange = onSuggestedByChange,
            label = { Text("Sugerido por (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onSaveClick,
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(if (isEdit) "Guardar alterações" else "Adicionar livro")
            }
        }

        if (isEdit) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onDeleteClick,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Remover livro", color = MaterialTheme.colorScheme.error)
            }
        }

        uiState.error?.let { errorMessage ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddBookViewPreview() {
    TertuliaTheme {
        AddBookViewContent(
            uiState = AddBookViewState(
                title = "Memorial do Convento",
                author = "José Saramago",
                pagesText = "368",
                suggestedBy = "Sofia"
            ),
            isEdit = true
        )
    }
}
