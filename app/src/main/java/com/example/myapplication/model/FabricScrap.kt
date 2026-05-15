package com.example.myapplication.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class FabricScrap(
    @DocumentId val id: String = "",
    val photoUri: String = "",
    val sizeInMeters: Double = 0.0,
    val materialType: MaterialType = MaterialType.COTTON,
    val color: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val swapStatus: SwapStatus = SwapStatus.PENDING,
    val timestamp: Timestamp = Timestamp.now()
)

enum class MaterialType {
    SILK, COTTON, WOOL
}

enum class SwapStatus {
    PENDING, ACCEPTED, DECLINED
}
