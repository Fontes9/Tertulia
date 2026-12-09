package com.upca.tertulia.ui.home.clubdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.upca.tertulia.models.Book
import com.upca.tertulia.ui.theme.TertuliaTheme

@Composable
fun BookViewRow(
    modifier: Modifier = Modifier,
    book: Book,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
    onFinishedChange: (Boolean) -> Unit = {}
) {
    val isFinished = book.finished == true
    val pagesLabel = book.pages?.takeIf { it > 0 }?.let { "$it pág." } ?: ""

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = book.title ?: "Livro sem título",
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (isFinished) TextDecoration.LineThrough else TextDecoration.None
                )
                if (!book.author.isNullOrBlank()) {
                    Text(
                        text = book.author ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!book.suggestedBy.isNullOrBlank()) {
                    Text(
                        text = "Sugerido por ${book.suggestedBy}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (pagesLabel.isNotEmpty()) {
                Text(
                    text = pagesLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isFinished) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remover favorito" else "Guardar favorito",
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Checkbox(
                checked = isFinished,
                onCheckedChange = onFinishedChange
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookViewRowPreview() {
    TertuliaTheme {
        BookViewRow(
            book = Book(
                id = "b1",
                title = "Memorial do Convento",
                author = "José Saramago",
                pages = 368,
                suggestedBy = "Sofia",
                finished = false
            )
        )
    }
}
