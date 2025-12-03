package com.example.kotlin_h1

import com.google.gson.annotations.SerializedName

data class GiphyResponse(
    val data: List<GiphyImage>
)

data class GiphyImage(
    val id: String,
    val images: GiphyImages
)

data class GiphyImages(
    @SerializedName("fixed_height")
    val fixedHeight: GiphyImageData
)

data class GiphyImageData(
    val url: String
)
