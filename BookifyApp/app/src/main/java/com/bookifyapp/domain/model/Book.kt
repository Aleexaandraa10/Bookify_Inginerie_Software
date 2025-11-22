package com.bookifyapp.domain.model

data class Book(
//    val author_key: List<String>,

    val authorName: List<String>,

//    val cover_edition_key: String,

//Folosit pentru a obtine coperta cartii: https://covers.openlibrary.org/b/id/10521270-L.jpg
    //val coverI: Int,

//    val ebook_access: String,
//    val edition_count: Int,
//    val first_publish_year: Int,
//    val has_fulltext: Boolean,
//    val ia: List<String>,
//    val ia_collection_s: String,

//Pentru a afisa detalii despre carte: https://openlibrary.org/works/OL82563W.json
    val key: String,

//    val language: List<String>,
//    val lending_edition_s: String,
//    val lending_identifier_s: String,
//    val public_scan_b: Boolean,

    val title: String
)