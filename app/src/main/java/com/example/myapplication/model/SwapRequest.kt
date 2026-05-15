package com.example.myapplication.model

import com.google.firebase.firestore.DocumentId

data class SwapRequest(
    @DocumentId val id: String = "",
    val scrapId: String = "",
    val requesterId: String = "",
    val status: SwapStatus = SwapStatus.PENDING
)
