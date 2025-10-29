package com.example.diagboxclone.data.model

data class Vehicle(
    val id: String,
    val make: String,  // Peugeot, Citroen, DS
    val model: String,
    val year: Int,
    val engineType: String? = null,
    val ecuType: String? = null
)