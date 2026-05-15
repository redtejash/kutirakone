package com.example.myapplication.repository

import com.example.myapplication.model.FabricScrap
import com.example.myapplication.model.SwapRequest
import com.example.myapplication.model.SwapStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance().apply {
        firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
    }
    private val scrapsCollection = db.collection("scraps")
    private val requestsCollection = db.collection("swapRequests")

    suspend fun uploadScrap(scrap: FabricScrap) {
        scrapsCollection.add(scrap).await()
    }

    fun getScrapsRealtime(materialFilter: String? = null): Flow<List<FabricScrap>> = callbackFlow {
        val query = if (materialFilter == null || materialFilter == "All") {
            scrapsCollection.orderBy("timestamp", Query.Direction.DESCENDING)
        } else {
            scrapsCollection.whereEqualTo("materialType", materialFilter)
                .orderBy("timestamp", Query.Direction.DESCENDING)
        }

        val subscription = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val items = snapshot.toObjects(FabricScrap::class.java)
                trySend(items)
            }
        }

        awaitClose { subscription.remove() }
    }

    fun getScrapByIdRealtime(id: String): Flow<FabricScrap?> = callbackFlow {
        val subscription = scrapsCollection.document(id).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObject(FabricScrap::class.java))
        }
        awaitClose { subscription.remove() }
    }

    suspend fun getAllScraps(materialFilter: String? = null): List<FabricScrap> {
        val query = if (materialFilter == null || materialFilter == "All") {
            scrapsCollection.orderBy("timestamp", Query.Direction.DESCENDING)
        } else {
            scrapsCollection.whereEqualTo("materialType", materialFilter)
                .orderBy("timestamp", Query.Direction.DESCENDING)
        }
        return query.get().await().toObjects(FabricScrap::class.java)
    }

    suspend fun getScrapById(id: String): FabricScrap? {
        return scrapsCollection.document(id).get().await().toObject(FabricScrap::class.java)
    }

    suspend fun updateSwapStatus(scrapId: String, status: SwapStatus) {
        scrapsCollection.document(scrapId).update("swapStatus", status).await()
    }

    suspend fun createSwapRequest(request: SwapRequest) {
        requestsCollection.add(request).await()
    }
}
