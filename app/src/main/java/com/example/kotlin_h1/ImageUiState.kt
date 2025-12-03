package com.example.kotlin_h1

sealed class ImageUiState {
    object Loading : ImageUiState()
    data class Success(
        val images: List<GiphyImage>,
        val isLoadingMore: Boolean = false
    ) : ImageUiState()
    data class Error(val message: String) : ImageUiState()
}
