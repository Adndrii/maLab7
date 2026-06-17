package com.example.lab7.data

import com.example.lab7.model.FinanceItem

// Task 1 — Repository layer: no androidx.compose.* imports allowed
class AppRepository {

    private val items: List<FinanceItem> = listOf(
        FinanceItem(1,  "Зарплата",            15000.0, false, "Основна зарплата за місяць",          "01.06.2026"),
        FinanceItem(2,  "Фріланс",              3500.0, false, "Оплата за веб-проєкт",                 "03.06.2026"),
        FinanceItem(3,  "Продукти",              850.0, true,  "Щотижневий похід до супермаркету",     "04.06.2026"),
        FinanceItem(4,  "Комунальні послуги",   1200.0, true,  "Оплата електрики, води та газу",       "05.06.2026"),
        FinanceItem(5,  "Кафе та ресторани",     430.0, true,  "Обід з колегами",                      "06.06.2026"),
        FinanceItem(6,  "Транспорт",             320.0, true,  "Місячний проїзний квиток",             "07.06.2026"),
        FinanceItem(7,  "Стипендія",            2800.0, false, "Академічна стипендія",                 "10.06.2026"),
        FinanceItem(8,  "Одяг",                 1600.0, true,  "Літній одяг",                          "11.06.2026"),
        FinanceItem(9,  "Повернення боргу",      500.0, false, "Повернення від друга",                 "12.06.2026"),
        FinanceItem(10, "Розваги",               760.0, true,  "Кіно та концерт",                      "13.06.2026"),
        FinanceItem(11, "Подарунок",            1000.0, false, "Подарунок на день народження",         "14.06.2026"),
        FinanceItem(12, "Аптека",                280.0, true,  "Ліки та вітаміни",                     "14.06.2026")
    )

    fun getAllItems(): List<FinanceItem> = items

    fun getItemById(id: Int): FinanceItem? = items.find { it.id == id }

    fun getFilterCategories(): List<String> = listOf("Всі", "Витрати", "Доходи")

    // Returns up to 3 items of the same type (income/expense) excluding the given item
    fun getRelatedItems(item: FinanceItem): List<FinanceItem> =
        items.filter { it.isExpense == item.isExpense && it.id != item.id }.take(3)

    fun getTotalBalance(): Double =
        items.sumOf { if (it.isExpense) -it.amount else it.amount }

    fun getTotalIncome(): Double = items.filter { !it.isExpense }.sumOf { it.amount }

    fun getTotalExpense(): Double = items.filter { it.isExpense }.sumOf { it.amount }

    companion object {
        val instance: AppRepository by lazy { AppRepository() }
    }
}
