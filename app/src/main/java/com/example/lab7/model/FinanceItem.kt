package com.example.lab7.model

data class FinanceItem(
    val id: Int,
    val title: String,
    val amount: Double,
    val isExpense: Boolean,
    val description: String,
    val date: String
)
