package com.bookifyapp.data.dto.userbooks

import com.bookifyapp.domain.model.Book
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BookDto(
    @field:Json(name = "author_key")
    val authorKey: List<String>? = null,

    @field:Json(name="author_name")
    val authorName: List<String>? = null,

    @field:Json(name="cover_edition_key")
    val coverEditionKey: String? = null,

    @field:Json(name="cover_i")
    val coverI: Int? = null,

    @field:Json(name = "ebook_access")
    val ebookAccess: String? = null,

    @field:Json(name = "edition_count")
    val editionCount: Int? = null,

    @field:Json(name = "first_publish_year")
    val firstPublishYear: Int? = null,

    @field:Json(name = "has_fulltext")
    val hasFulltext: Boolean? =null,

    val ia: List<String>? = null,

    @field:Json(name = "ia_collection_s")
    val iaCollectionS: String? = null,

    val key: String,
    val language: List<String>? = null,

    //for HarryPotter query this is null
    @field:Json(name = "lending_edition_s")
    val lendingEditionS: String? = null,

    @field:Json(name = "lending_identifier_s")
    val lendingIdentifierS: String? = null,

    @field:Json(name = "public_scan_b")
    val publicScanB: Boolean? = null,

    val title: String
)


fun BookDto.toBook(): Book {
    val coverUrl = coverI?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }

    return Book(
        key = key,
        title = title,
        authorName = if (authorName.isNullOrEmpty()) listOf("Unknown author") else authorName,
        coverUrl = coverUrl
    )
}


