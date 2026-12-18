package com.metrolist.shared.viewmodels

import kotlinx.serialization.Serializable

@Serializable
data class ArtistPhoto(
    val url: String,
    val pageUrl: String? = null,
)

data class AboutArtistUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
)
