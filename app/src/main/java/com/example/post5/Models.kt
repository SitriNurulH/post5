package com.example.post5

// Story data class
data class Story(
    val username: String,
    val profileImage: Int
)

// Post data class
data class Post(
    val id: Int,
    var username: String,
    val profileImage: Int,
    val imageRes: Int,
    var caption: String
)