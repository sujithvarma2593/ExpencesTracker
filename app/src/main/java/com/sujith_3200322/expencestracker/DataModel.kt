package com.sujith_3200322.expencestracker

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf

object DataModel {
    val sheets = mutableStateListOf(
        ExpenseSheet("January", 2024, 3000.0),
        ExpenseSheet("February", 2024, 3200.0),
        ExpenseSheet("March", 2024, 3100.0),
        ExpenseSheet("April", 2024, 3300.0)
    )

    val expensesBySheet = mutableStateMapOf(
        sheets[0] to mutableStateListOf(
            Expense("Groceries", 450.0),
            Expense("Gas", 150.0),
            Expense("Rent", 1200.0)
        ),
        sheets[1] to mutableStateListOf(
            Expense("Utilities", 250.0),
            Expense("Internet", 60.0)
        ),
        sheets[2] to mutableStateListOf(
            Expense("Groceries", 400.0),
            Expense("Car Insurance", 150.0)
        ),
        sheets[3] to mutableStateListOf(
            Expense("Rent", 1250.0),
            Expense("Phone Bill", 80.0)
        )
    )
}
