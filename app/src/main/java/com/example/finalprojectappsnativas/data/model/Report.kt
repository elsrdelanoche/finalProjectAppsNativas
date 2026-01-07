package com.example.finalprojectappsnativas.data.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

@IgnoreExtraProperties
data class Report(
    @get:Exclude var id: String = "",
    val type: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageUrl: String = "",
    val alias: String = "Anónimo",
    @ServerTimestamp val timestamp: Date? = null,
    val extraData: Map<String, String> = emptyMap()
)
