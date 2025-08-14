package com.example.lmtask.coinapp.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.*
import com.example.lmtask.coinapp.model.Coin
import com.example.lmtask.coinapp.repo.CoinRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed class UiState {
    data object Idle : UiState()
    data object Loading : UiState()
    data class Success(val coins: List<Coin>, val hasMore: Boolean) : UiState()
    data class Error(val message: String) : UiState()
}

class MainViewModel(
    private val repo: CoinRepository = CoinRepository()
) : ViewModel() {

    private val pageSize = 20
    private var offset = 0
    var loadingMore = mutableStateOf(false)

    val coins = mutableStateListOf<Coin>()
    val top3 = mutableStateListOf<Coin>()
    var uiState = mutableStateOf<UiState>(UiState.Idle)
    var searchQuery = ""
    var showTop3 = true

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _selectedCoin = MutableLiveData<Coin?>()
    val selectedCoin: LiveData<Coin?> get() = _selectedCoin

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    var autoRefreshError = mutableStateOf<String?>(null)
    var isAutoRefreshing = mutableStateOf(false)

    private var autoRefreshJob: Job? = null

    init {
        loadInitial()
        startAutoRefresh()
    }

    private fun isInvitePosition(index: Int): Boolean {
        return index != 0 && (index == 5 || index == 10 || index == 20 || index % 40 == 0)
    }

    private fun loadInitial() {
        viewModelScope.launch {
            uiState.value = UiState.Loading
            offset = 0
            coins.clear()
            val res = repo.fetchCoins(limit = pageSize, offset = offset)
            res.fold(onSuccess = { list ->
                coins.addAll(list.flatMapIndexed { index, coin ->
                    val items = mutableListOf<Coin>(coin)
                    if (isInvitePosition(offset + index + 1)) {
                        items.add(Coin.invitePlaceholder()) // สร้าง object placeholder สำหรับ Invite
                    }
                    items
                })
                computeTop3()
                uiState.value = UiState.Success(coins.toList(), list.size == pageSize)
            }, onFailure = { e ->
                uiState.value = UiState.Error(e.message ?: "Unknown error")
            })
        }
    }

    fun loadMore() {
        if (loadingMore.value) return
        loadingMore.value = true
        viewModelScope.launch {
            offset += pageSize
            val res = repo.fetchCoins(limit = pageSize, offset = offset)
            res.fold(onSuccess = { list ->
                coins.addAll(list)
                uiState.value = UiState.Success(coins.toList(), list.size == pageSize)
            }, onFailure = { e ->
                uiState.value = UiState.Error(e.message ?: "Unknown error")
            })
            loadingMore.value = false
        }
    }

    fun refresh() {
        loadInitial()
    }

    fun search(query: String) {
        searchQuery = query.trim()
        if (searchQuery.isEmpty()) {
            showTop3 = true
            loadInitial()
            return
        }
        showTop3 = false
        viewModelScope.launch {
            uiState.value = UiState.Loading
            val result = repo.searchCoins(searchQuery)
            result.fold(onSuccess = { list ->
                coins.clear()
                coins.addAll(list)
                uiState.value = UiState.Success(coins.toList(), false)
            }, onFailure = { e ->
                uiState.value = UiState.Error(e.message ?: "Unknown error")
            })
        }
    }

    private fun computeTop3() {
        val top = coins.sortedBy { it.rank ?: Int.MAX_VALUE }.take(3)
        top3.clear()
        top3.addAll(top)
    }

    fun selectCoin(uuid: String) {
        viewModelScope.launch {
            _loading.postValue(true)
            try {
                val result = repo.getCoinDetail(uuid)
                result.onSuccess { coin ->
                    _selectedCoin.postValue(coin)
                }.onFailure { e ->
                    _error.postValue(e.message)
                }
            } finally {
                _loading.postValue(false)
            }
        }
    }

    fun clearSelectedCoin() {
        _selectedCoin.value = null
    }

    fun startAutoRefresh() {
        autoRefreshJob?.cancel()
        autoRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(10_000)
                try {
                    isAutoRefreshing.value = true
                    val totalLoaded = coins.size
                    if (totalLoaded == 0) continue
                    val pages = (totalLoaded + pageSize - 1) / pageSize
                    val updated = mutableListOf<Coin>()
                    for (p in 0 until pages) {
                        val res = repo.fetchCoins(limit = pageSize, offset = p * pageSize)
                        res.fold(onSuccess = { updated.addAll(it) }, onFailure = { throw it })
                    }
                    coins.clear()
                    coins.addAll(updated)
                    computeTop3()
                    autoRefreshError.value = null
                } catch (e: Exception) {
                    autoRefreshError.value = e.message ?: "Auto refresh failed"
                } finally {
                    isAutoRefreshing.value = false
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoRefreshJob?.cancel()
    }
}
