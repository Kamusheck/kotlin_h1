package com.example.kotlin_h1

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kotlin_h1.ui.theme.Kotlin_h1Theme

@Composable
fun ImageScreen(
    viewModel: ImageViewModel = viewModel(),
    context: Context = LocalContext.current
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ImageScreenContent(
        uiState = uiState,
        onRetry = { viewModel.loadImages() },
        onLoadMore = { viewModel.loadMoreImages() },
        onImageClick = { position ->
            Toast.makeText(
                context,
                context.getString(R.string.image_notification, position),
                Toast.LENGTH_SHORT
            ).show()
        }
    )
}

@Composable
fun ImageScreenContent(
    uiState: ImageUiState,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onImageClick: (Int) -> Unit
) {
    val listState = rememberLazyGridState()

    LaunchedEffect(listState, uiState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            val lastVisibleItem = visibleItems.lastOrNull()
            val totalItems = layoutInfo.totalItemsCount

            Pair(lastVisibleItem?.index ?: 0, totalItems)
        }.collect { (lastVisible, total) ->
            if (uiState is ImageUiState.Success &&
                total > 0 &&
                lastVisible >= total - 6 &&
                !uiState.isLoadingMore) {
                onLoadMore()
            }
        }
    }



    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState) {
            is ImageUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is ImageUiState.Success -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    state = listState,
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(uiState.images) { index, image ->
                        ImageCard(
                            image = image,
                            position = index + 1,
                            onClick = { onImageClick(index + 1) }
                        )
                    }

                    if (uiState.isLoadingMore) {
                        item(span = { GridItemSpan(2) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }

            is ImageUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.error_message),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry) {
                        Text(stringResource(R.string.retry_button))
                    }
                }
            }
        }
    }
}

@Preview(name = "Loading State", showBackground = true)
@Composable
private fun PreviewLoadingState() {
    Kotlin_h1Theme {
        ImageScreenContent(
            uiState = ImageUiState.Loading,
            onRetry = {},
            onLoadMore = {},
            onImageClick = {}
        )
    }
}

@Preview(name = "Success State", showBackground = true)
@Composable
private fun PreviewSuccessState() {
    Kotlin_h1Theme {
        ImageScreenContent(
            uiState = ImageUiState.Success(PreviewData.sampleImages),
            onRetry = {},
            onLoadMore = {},
            onImageClick = {}
        )
    }
}

@Preview(name = "Error State", showBackground = true)
@Composable
private fun PreviewErrorState() {
    Kotlin_h1Theme {
        ImageScreenContent(
            uiState = ImageUiState.Error("Network error"),
            onRetry = {},
            onLoadMore = {},
            onImageClick = {}
        )
    }
}

@Preview(name = "Success with Loading More", showBackground = true)
@Composable
private fun PreviewSuccessLoadingMore() {
    Kotlin_h1Theme {
        ImageScreenContent(
            uiState = ImageUiState.Success(
                images = PreviewData.sampleImages,
                isLoadingMore = true
            ),
            onRetry = {},
            onLoadMore = {},
            onImageClick = {}
        )
    }
}

@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewDarkMode() {
    Kotlin_h1Theme {
        ImageScreenContent(
            uiState = ImageUiState.Success(PreviewData.sampleImages),
            onRetry = {},
            onLoadMore = {},
            onImageClick = {}
        )
    }
}
