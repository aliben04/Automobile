package com.example.automobile.model

data class Car(
    val id: String = "",
    val name: String = "",
    val image: String = "",
    val price: Double = 0.0,
    val status: String = "Available", // "Available" or "Out"
    val location: String = ""
)
