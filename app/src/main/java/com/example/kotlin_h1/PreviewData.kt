package com.example.kotlin_h1

object PreviewData {
    val sampleImages = listOf(
        GiphyImage(
            id = "1",
            images = GiphyImages(
                fixedHeight = GiphyImageData(url = "https://media.giphy.com/media/1")
            )
        ),
        GiphyImage(
            id = "2",
            images = GiphyImages(
                fixedHeight = GiphyImageData(url = "https://media.giphy.com/media/2")
            )
        ),
        GiphyImage(
            id = "3",
            images = GiphyImages(
                fixedHeight = GiphyImageData(url = "https://media.giphy.com/media/3")
            )
        ),
        GiphyImage(
            id = "4",
            images = GiphyImages(
                fixedHeight = GiphyImageData(url = "https://media.giphy.com/media/4")
            )
        )
    )
}
