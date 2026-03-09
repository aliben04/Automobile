package com.example.automobile.model

data class User(
    val id: String = "",
    val email: String = "",
    val role: String = "user" // "user" or "admin"
)
