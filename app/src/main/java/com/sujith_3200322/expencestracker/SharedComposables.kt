package com.sujith_3200322.expencestracker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Expense(val description: String, val amount: Double)

@Composable
fun CreateNewSheet(month: String, year: Int): ExpenseSheet {
    return ExpenseSheet(month, year)
}

@Composable
fun ExpenseSheetList(sheets: List<ExpenseSheet>, onSheetClick: (ExpenseSheet) -> Unit) {
    LazyColumn {
        items(sheets) { sheet ->
            Text(
                text = "${sheet.month} ${sheet.year}",
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSheetClick(sheet) }
                    .padding(16.dp)
            )
        }
    }
}

@Composable
fun ExpenseScreen(expenses: List<Expense>) {
    LazyColumn {
        items(expenses) { expense ->
            Text(text = "${expense.description}: €${expense.amount}")
        }
    }
}
