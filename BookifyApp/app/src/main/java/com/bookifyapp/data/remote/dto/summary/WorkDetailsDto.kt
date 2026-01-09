package com.bookifyapp.data.remote.dto.summary

import com.squareup.moshi.JsonClass
import kotlin.collections.get

@JsonClass(generateAdapter = true)
data class WorkDetailsDto(
    val description: Any? = null
)

// acest description poate veni ca obiect sau ca string
// deci oricum vine noi il vom parsa intr-un string
fun WorkDetailsDto.getDescriptionText(): String? {
    return when (val d = description) {
        is String -> d
        is Map<*, *> -> d["value"] as? String
        else -> null
    }
}

