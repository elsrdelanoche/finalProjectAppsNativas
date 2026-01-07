package com.example.finalprojectappsnativas.data.model

data class Institution(
    val id: String = "",
    val name: String = "",
    val address: String = "",
    val phone: String = "",
    val website: String = "",
    val category: String = "", // Seguridad, Agua, Género, etc.
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val schedule: String = ""
)
