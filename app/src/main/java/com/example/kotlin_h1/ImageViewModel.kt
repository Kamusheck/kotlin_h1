package com.example.kotlin_h1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ImageViewModel(application: Application) : AndroidViewModel(application) {

    private val api = GiphyApi.create()
    private val repository = GiphyRepository(application, api)

    private val _uiState = MutableStateFlow<ImageUiState>(ImageUiState.Loading)
    val uiState: StateFlow<ImageUiState> = _uiState.asStateFlow()

    private var currentOffset = 0
    private val cachedImages = mutableListOf<GiphyImage>()

    init {
        loadImages()
    }

    fun loadImages() {
        viewModelScope.launch {
            repository.getCachedImages().collect { cached ->
                if (!cached.isNullOrEmpty()) {
                    cachedImages.clear()
                    cachedImages.addAll(cached)
                    _uiState.value = ImageUiState.Success(cachedImages.toList())
                } else {
                    _uiState.value = ImageUiState.Loading
                }
            }

            try {
                val response = api.getTrendingGifs(offset = 0)
                cachedImages.clear()
                cachedImages.addAll(response.data)
                currentOffset = 0

                repository.saveImages(response.data)

                _uiState.value = ImageUiState.Success(cachedImages.toList())
            } catch (e: Exception) {
                if (cachedImages.isEmpty()) {
                    _uiState.value = ImageUiState.Error(e.message ?: "Unknown error")
                }
            }
        }
    }

    fun loadMoreImages() {
        val currentState = _uiState.value
        if (currentState is ImageUiState.Success && !currentState.isLoadingMore) {
            viewModelScope.launch {
                _uiState.value = currentState.copy(isLoadingMore = true)
                try {
                    val newOffset = currentOffset + 20
                    val response = api.getTrendingGifs(offset = newOffset)
                    cachedImages.addAll(response.data)
                    currentOffset = newOffset

                    repository.saveImages(cachedImages)

                    _uiState.value = ImageUiState.Success(
                        images = cachedImages.toList(),
                        isLoadingMore = false
                    )
                } catch (e: Exception) {
                    _uiState.value = currentState.copy(isLoadingMore = false)
                }
            }
        }
    }
}
