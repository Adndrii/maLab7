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

// Task 2 — ViewModel for List screen: no UI framework imports
class ListViewModel(private val repository: AppRepository) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _allItems = MutableStateFlow<List<FinanceItem>>(emptyList())

    private val _filterState = MutableStateFlow("Всі")
    val filterState: StateFlow<String> = _filterState.asStateFlow()

    val filterCategories: List<String> = repository.getFilterCategories()

    // Reactive filtered list derived from items + current filter — no UI code
    val filteredItems: StateFlow<List<FinanceItem>> = combine(_allItems, _filterState) { items, filter ->
        when (filter) {
            "Витрати" -> items.filter { it.isExpense }
            "Доходи"  -> items.filter { !it.isExpense }
            else       -> items
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        loadItems()
    }

    // Simulates async data loading with 0.7 s delay (Task 2 requirement)
    private fun loadItems() {
        viewModelScope.launch {
            _isLoading.value = true
            delay(700L)
            _allItems.value = repository.getAllItems()
            _isLoading.value = false
        }
    }

    fun setFilter(filter: String) {
        _filterState.value = filter
    }

    companion object {
        fun factory(repository: AppRepository = AppRepository.instance): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ListViewModel(repository) as T
            }
    }
}
