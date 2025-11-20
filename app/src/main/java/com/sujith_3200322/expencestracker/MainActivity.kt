package com.sujith_3200322.expencestracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sujith_3200322.expencestracker.ui.theme.ExpencesTrackerTheme

// --- Data Classes ---
data class ExpenseSheet(val name: String, val year: Int, var income: Double = 0.0)
data class Expense(val name: String, val amount: Double)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExpencesTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ExpenseTrackerApp()
                }
            }
        }
    }
}

@Composable
fun ExpenseTrackerApp() {
    // --- State Management ---
    val sheets = remember {
        mutableStateListOf(
            ExpenseSheet("January", 2024, 3000.0),
            ExpenseSheet("February", 2024, 3200.0)
        )
    }
    var selectedSheet by remember { mutableStateOf<ExpenseSheet?>(null) }
    // Expenses are now managed in a map, with the sheet object as the key.
    val expensesBySheet = remember {
        mutableStateMapOf(
            sheets[0] to mutableStateListOf(
                Expense("Groceries", 450.0),
                Expense("Gas", 150.0),
                Expense("Rent", 1200.0)
            ),
            sheets[1] to mutableStateListOf(
                Expense("Utilities", 250.0),
                Expense("Internet", 60.0)
            )
        )
    }

    // --- UI Logic ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (selectedSheet == null) {
            // --- Sheet List Screen ---
            Button(onClick = {
                // This is the corrected line. We create a data object directly.
                val newSheet = ExpenseSheet("March", 2024, 3100.0)
                sheets.add(newSheet)
                // Initialize an empty list of expenses for the new sheet
                expensesBySheet[newSheet] = mutableStateListOf()
            }) {
                Text("Create New Sheet")
            }
            Spacer(modifier = Modifier.height(16.dp))
            ExpenseSheetList(sheets = sheets) { sheet ->
                selectedSheet = sheet
            }
        } else {
            // --- Expense Details Screen ---
            val currentExpenses = expensesBySheet.getOrPut(selectedSheet!!) { mutableStateListOf() }

            ExpenseScreen(
                sheet = selectedSheet!!,
                expenses = currentExpenses,
                onAddExpense = { newExpense -> currentExpenses.add(newExpense) },
                onIncomeChanged = { newIncome ->
                    // To ensure UI recomposes, we update the state list with a new object
                    val index = sheets.indexOf(selectedSheet)
                    if (index != -1) {
                        val updatedSheet = sheets[index].copy(income = newIncome)
                        sheets[index] = updatedSheet
                        // Update the map key and transfer expenses
                        expensesBySheet[updatedSheet] = expensesBySheet.remove(selectedSheet) ?: mutableStateListOf()
                        selectedSheet = updatedSheet // Point to the new sheet object
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { selectedSheet = null }) {
                Text("Back to Sheets")
            }
        }
    }
}

@Composable
fun ExpenseSheetList(sheets: List<ExpenseSheet>, onSheetClick: (ExpenseSheet) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(sheets) { sheet ->
            Button(onClick = { onSheetClick(sheet) }, modifier = Modifier.fillMaxWidth()) {
                Text("${sheet.name} ${sheet.year}")
            }
        }
    }
}

@Composable
fun ExpenseScreen(
    sheet: ExpenseSheet,
    expenses: List<Expense>,
    onAddExpense: (Expense) -> Unit,
    onIncomeChanged: (Double) -> Unit
) {
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showEditIncomeDialog by remember { mutableStateOf(false) }

    val totalExpenses = expenses.sumOf { it.amount }
    val surplus = sheet.income - totalExpenses

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "${sheet.name} ${sheet.year}", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        // 5. Display for the income & 7. Edit mechanism
        IncomeDisplay(income = sheet.income) { showEditIncomeDialog = true }
        Spacer(modifier = Modifier.height(16.dp))

        // 8. Display surplus/deficit
        SurplusDisplay(surplus = surplus)
        Spacer(modifier = Modifier.height(24.dp))

        Text("Expenses", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(expenses) { expense ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(expense.name)
                    Text("€${"%.2f".format(expense.amount)}")
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // 6. Mechanism to add a new expense
        Button(onClick = { showAddExpenseDialog = true }) {
            Text("Add New Expense")
        }
    }

    if (showAddExpenseDialog) {
        AddExpenseDialog(
            onDismiss = { showAddExpenseDialog = false },
            onConfirm = { newExpense ->
                onAddExpense(newExpense)
                showAddExpenseDialog = false
            }
        )
    }

    if (showEditIncomeDialog) {
        EditIncomeDialog(
            currentIncome = sheet.income,
            onDismiss = { showEditIncomeDialog = false },
            onConfirm = { newIncome ->
                onIncomeChanged(newIncome)
                showEditIncomeDialog = false
            }
        )
    }
}

@Composable
fun IncomeDisplay(income: Double, onEditClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Text("Monthly Income: €${"%.2f".format(income)}", fontSize = 20.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Button(onClick = onEditClick) {
            Text("Edit")
        }
    }
}

@Composable
fun SurplusDisplay(surplus: Double) {
    val color = if (surplus >= 0) Color(0xFF2E7D32) else Color.Red // Dark Green or Red
    val label = if (surplus >= 0) "Surplus" else "Deficit"
    val amount = if (surplus >= 0) surplus else -surplus

    Text(
        text = "$label: €${"%.2f".format(amount)}",
        color = color,
        fontSize = 20.sp,
        style = MaterialTheme.typography.titleLarge
    )
}

@Composable
fun AddExpenseDialog(onDismiss: () -> Unit, onConfirm: (Expense) -> Unit) {
    var expenseName by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Add New Expense", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = expenseName, onValueChange = { expenseName = it }, label = { Text("Expense Name") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = expenseAmount,
                    onValueChange = { expenseAmount = it },
                    label = { Text("Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    Button(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val amount = expenseAmount.toDoubleOrNull() ?: 0.0
                        if (expenseName.isNotBlank() && amount > 0) {
                            onConfirm(Expense(expenseName, amount))
                        }
                    }) { Text("Add") }
                }
            }
        }
    }
}

@Composable
fun EditIncomeDialog(currentIncome: Double, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var newIncome by remember { mutableStateOf(currentIncome.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Edit Income", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = newIncome,
                    onValueChange = { newIncome = it },
                    label = { Text("New Monthly Income") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    Button(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val incomeValue = newIncome.toDoubleOrNull()
                        if (incomeValue != null) {
                            onConfirm(incomeValue)
                        }
                    }) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

