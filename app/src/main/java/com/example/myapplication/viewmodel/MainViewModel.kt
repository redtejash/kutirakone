package com.example.myapplication.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.FabricScrap
import com.example.myapplication.model.SwapRequest
import com.example.myapplication.model.SwapStatus
import com.example.myapplication.repository.FirestoreRepository
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val repository = FirestoreRepository()
    
    private val filterFlow = MutableStateFlow<String?>(null)
    private val scrapIdFlow = MutableStateFlow<String?>(null)

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    @OptIn(ExperimentalCoroutinesApi::class)
    val scraps: LiveData<List<FabricScrap>> = filterFlow.flatMapLatest { filter ->
        repository.getScrapsRealtime(filter)
            .catch { e -> _error.postValue(e.message) }
    }.asLiveData()

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedScrap: LiveData<FabricScrap?> = scrapIdFlow.flatMapLatest { id ->
        if (id == null) kotlinx.coroutines.flow.flowOf(null)
        else repository.getScrapByIdRealtime(id)
            .catch { e -> _error.postValue(e.message) }
    }.asLiveData()

    private val _designIdeas = MutableLiveData<String>()
    val designIdeas: LiveData<String> = _designIdeas

    fun loadScraps(filter: String? = null) {
        _error.value = null
        filterFlow.value = filter
    }

    fun setSelectedScrap(id: String) {
        scrapIdFlow.value = id
    }

    fun uploadScrap(scrap: FabricScrap) {
        viewModelScope.launch {
            try {
                repository.uploadScrap(scrap)
            } catch (e: Exception) {
                _error.value = "Upload failed: ${e.message}"
            }
        }
    }

    fun requestTrade(scrapId: String, requesterId: String) {
        viewModelScope.launch {
            try {
                val request = SwapRequest(scrapId = scrapId, requesterId = requesterId, status = SwapStatus.PENDING)
                repository.createSwapRequest(request)
                repository.updateSwapStatus(scrapId, SwapStatus.PENDING)
            } catch (e: Exception) {
                _error.value = "Trade request failed: ${e.message}"
            }
        }
    }

    fun getDesignIdeas(size: Double, material: String) {
        viewModelScope.launch {
            val generativeModel = GenerativeModel(
                modelName = "gemini-pro",
                apiKey = "YOUR_API_KEY" // Placeholder
            )
            val prompt = "Suggest 3 DIY projects using $size meters of $material. Show 3 results with icons"
            try {
                val response = generativeModel.generateContent(prompt)
                _designIdeas.value = response.text ?: "No ideas found."
            } catch (e: Exception) {
                _designIdeas.value = "Error fetching ideas: ${e.message}"
            }
        }
    }
}
