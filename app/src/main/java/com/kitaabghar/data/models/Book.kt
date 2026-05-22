package com.kitaabghar.data.models

data class Book(
    val id: Int = 0,
    val title: String,
    val author: String,
    val description: String = "",
    val genre: String = "",
    val userId: Int = 0,
    val isPredefined: Boolean = false,
    val coverUrl: String = ""
)
