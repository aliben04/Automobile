package com.example.automobile.model

data class Reservation(
    val id: String = "",
    val userId: String = "",
    val carId: String = "",
    val date: String = "",
    val status: String = "Reserved"
)
