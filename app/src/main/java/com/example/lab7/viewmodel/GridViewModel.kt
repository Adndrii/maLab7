package com.example.lab7.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab7.data.AppRepository
import com.example.lab7.model.FinanceItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Moved from the View layer into ViewModel (no UI imports)
enum class SortOption(val label: String) {
    BY_NAME("За назвою"),
    BY_AMOUNT("За сумою")
}

// Task 4 — additional ViewModel for Grid tab
class GridViewModel(private val repository: AppRepository) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _allItems = MutableStateFlow<List<FinanceItem>>(emptyList())

    private val _sortOption = MutableStateFlow(SortOption.BY_NAME)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    // Reactive sorted list — derived state, no UI code
    val sortedItems: StateFlow<List<FinanceItem>> = combine(_allItems, _sortOption) { items, sort ->
        when (sort) {
            SortOption.BY_NAME   -> items.sortedBy { it.title }
            SortOption.BY_AMOUNT -> items.sortedByDescending { it.amount }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        loadItems()
    }

    private fun loadItems() {
        viewModelScope.launch {
            _isLoading.value = true
            delay(700L)
            _allItems.value = repository.getAllItems()
            _isLoading.value = false
        }
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    companion object {
        fun factory(repository: AppRepository = AppRepository.instance): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    GridViewModel(repository) as T
            }
    }
}
