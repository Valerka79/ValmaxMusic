package com.metrolist.shared.ui.screens

import com.metrolist.shared.viewmodels.ArtistPhoto

internal fun artistGalleryPhotos(thumbnail: String?): List<ArtistPhoto> =
    listOfNotNull(thumbnail?.takeIf(String::isNotBlank)?.let(::ArtistPhoto))

internal fun artistPhotoIndex(
    photos: List<ArtistPhoto>,
    selectedUrl: String?,
    previousIndex: Int,
): Int? {
    if (photos.isEmpty()) return null
    return photos.indexOfFirst { it.url == selectedUrl }.takeIf { it >= 0 }
        ?: previousIndex.coerceIn(photos.indices)
}
