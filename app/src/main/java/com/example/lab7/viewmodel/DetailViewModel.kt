package com.example.lab7.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab7.data.AppRepository
import com.example.lab7.model.FinanceItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Task 3 — sealed interface models all possible UI states (no UI imports)
sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(
        val item: FinanceItem,
        val relatedItems: List<FinanceItem>,
        val categoryTotal: Double
    ) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(
    private val itemId: Int,
    private val repository: AppRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadItem()
    }

    private fun loadItem() {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            delay(300L)
            val item = repository.getItemById(itemId)
            _uiState.value = if (item != null) {
                // Additional computed data: related items + total for same category
                val related = repository.getRelatedItems(item)
                val categoryTotal = repository.getAllItems()
                    .filter { it.isExpense == item.isExpense }
                    .sumOf { it.amount }
                DetailUiState.Success(item, related, categoryTotal)
            } else {
                DetailUiState.Error("Операцію з id=$itemId не знайдено")
            }
        }
    }

    // Factory required to pass itemId via constructor (Task 3)
    companion object {
        fun factory(
            itemId: Int,
            repository: AppRepository = AppRepository.instance
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    DetailViewModel(itemId, repository) as T
            }
    }
}
