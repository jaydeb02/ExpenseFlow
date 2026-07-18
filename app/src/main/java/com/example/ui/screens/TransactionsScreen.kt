package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.database.Category
import com.example.data.database.Expense
import com.example.data.database.IncomeEntry
import com.example.ui.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransactionsScreen(
    viewModel: ExpenseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val categories by viewModel.categories.collectAsState()
    val expensesWithCategory by viewModel.expensesWithCategory.collectAsState()
    val incomes by viewModel.incomes.collectAsState()

    var activeTab by remember { mutableStateOf("ALL") } // "ALL", "EXPENSES", "INCOMES", "CATEGORIES"
    var searchQuery by remember { mutableStateOf("") }

    var showAddDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    // Preset color swatches for category creation
    val colorSwatches = listOf(
        "#006C4C", "#3B5BA9", "#7545A9", "#A53C1B",
        "#E91E63", "#00BCD4", "#FFC107", "#9C27B0",
        "#4CAF50", "#FF5722", "#607D8B", "#795548"
    )

    // Filter lists
    val filteredTransactions = remember(activeTab, expensesWithCategory, incomes, searchQuery) {
        val query = searchQuery.lowercase().trim()
        when (activeTab) {
            "EXPENSES" -> {
                expensesWithCategory.filter {
                    val matchesQuery = query.isEmpty() ||
                            it.expense.payeeName.lowercase().contains(query) ||
                            (it.expense.note?.lowercase()?.contains(query) ?: false)
                    matchesQuery
                }.map { TransactionItem.ExpenseType(it.expense, it.category) }
            }
            "INCOMES" -> {
                incomes.filter {
                    val matchesQuery = query.isEmpty() ||
                            it.source.lowercase().contains(query) ||
                            (it.reason?.lowercase()?.contains(query) ?: false)
                    matchesQuery
                }.map { TransactionItem.IncomeType(it) }
            }
            "ALL" -> {
                val exps = expensesWithCategory.filter {
                    query.isEmpty() ||
                            it.expense.payeeName.lowercase().contains(query) ||
                            (it.expense.note?.lowercase()?.contains(query) ?: false)
                }.map { TransactionItem.ExpenseType(it.expense, it.category) }

                val incs = incomes.filter {
                    query.isEmpty() ||
                            it.source.lowercase().contains(query) ||
                            (it.reason?.lowercase()?.contains(query) ?: false)
                }.map { TransactionItem.IncomeType(it) }

                (exps + incs).sortedByDescending { it.date }
            }
            else -> emptyList()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (activeTab == "CATEGORIES") {
                FloatingActionButton(
                    onClick = {
                        editingCategory = null
                        showCategoryDialog = true
                    },
                    modifier = Modifier.testTag("add_category_fab"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Category")
                }
            } else {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("add_transaction_fab"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Transaction")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Tab selectors
            ScrollableTabRow(
                selectedTabIndex = when (activeTab) {
                    "ALL" -> 0
                    "EXPENSES" -> 1
                    "INCOMES" -> 2
                    else -> 3
                },
                containerColor = Color.Transparent,
                edgePadding = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                val tabs = listOf("ALL", "EXPENSES", "INCOMES", "CATEGORIES")
                tabs.forEachIndexed { index, tab ->
                    Tab(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        text = { Text(text = tab.lowercase().capitalize()) }
                    )
                }
            }

            // Search Bar (Only shown for transaction lists)
            if (activeTab != "CATEGORIES") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search transactions...") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                )
            }

            // main List content
            if (activeTab == "CATEGORIES") {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(categories) { cat ->
                        CategoryListItem(
                            category = cat,
                            onEdit = {
                                editingCategory = cat
                                showCategoryDialog = true
                            },
                            onDelete = { viewModel.deleteCategory(cat) }
                        )
                    }
                }
            } else {
                if (filteredTransactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                            Text(
                                text = "No transactions found",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(
                            items = filteredTransactions,
                            key = { item ->
                                when (item) {
                                    is TransactionItem.ExpenseType -> "expense_${item.expense.id}"
                                    is TransactionItem.IncomeType -> "income_${item.income.id}"
                                }
                            }
                        ) { item ->
                            TransactionListItem(
                                item = item,
                                onDelete = {
                                    when (item) {
                                        is TransactionItem.ExpenseType -> viewModel.deleteExpense(item.expense)
                                        is TransactionItem.IncomeType -> viewModel.deleteIncome(item.income)
                                    }
                                },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
    }

    // ==================== DIALOG 1: Add Transaction Dialog ====================
    if (showAddDialog) {
        var isExpense by remember { mutableStateOf(true) }
        var amount by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(System.currentTimeMillis()) }
        
        // Expense Fields
        var selectedCategory by remember { mutableStateOf(categories.find { it.isDefault } ?: categories.firstOrNull()) }
        var payeeName by remember { mutableStateOf("") }
        var paymentMode by remember { mutableStateOf("UPI") }
        var expenseNote by remember { mutableStateOf("") }

        // Income Fields
        var incomeType by remember { mutableStateOf("SALARY") }
        var incomeSource by remember { mutableStateOf("") }
        var incomeReason by remember { mutableStateOf("") }

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Add Transaction",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    // Type Toggle Buttons
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { isExpense = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isExpense) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isExpense) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp, topEnd = 0.dp, bottomEnd = 0.dp)
                        ) {
                            Text("Expense")
                        }
                        Button(
                            onClick = { isExpense = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isExpense) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (!isExpense) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp, topStart = 0.dp, bottomStart = 0.dp)
                        ) {
                            Text("Income")
                        }
                    }

                    // Shared: Amount
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("transaction_amount_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Shared: Date Picker row
                    OutlinedTextField(
                        value = sdf.format(Date(date)),
                        onValueChange = {},
                        label = { Text("Date") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = {
                                val cal = Calendar.getInstance()
                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        val selectedCal = Calendar.getInstance()
                                        selectedCal.set(year, month, dayOfMonth)
                                        date = selectedCal.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }) {
                                Icon(imageVector = Icons.Default.CalendarToday, contentDescription = "Pick Date")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (isExpense) {
                        // Expense category Dropdown select
                        var expandedCat by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedCategory?.name ?: "Miscellaneous",
                                onValueChange = {},
                                label = { Text("Category") },
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { expandedCat = true }) {
                                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            DropdownMenu(
                                expanded = expandedCat,
                                onDismissRequest = { expandedCat = false },
                                modifier = Modifier.fillMaxWidth(0.8f)
                            ) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat.name) },
                                        onClick = {
                                            selectedCategory = cat
                                            expandedCat = false
                                        }
                                    )
                                }
                            }
                        }

                        // Payee name
                        OutlinedTextField(
                            value = payeeName,
                            onValueChange = { payeeName = it },
                            label = { Text("Payee / Store name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("transaction_payee_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Payment mode Selector Buttons
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Payment Mode",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val modes = listOf("UPI", "Cash", "Card", "Other")
                                modes.forEach { mode ->
                                    val isSel = paymentMode == mode
                                    Button(
                                        onClick = { paymentMode = mode },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = mode, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }

                        // Expense note
                        OutlinedTextField(
                            value = expenseNote,
                            onValueChange = { expenseNote = it },
                            label = { Text("Note (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        // Income fields: Type
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Income Type",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val types = listOf("SALARY", "OTHER")
                                types.forEach { type ->
                                    val isSel = incomeType == type
                                    Button(
                                        onClick = { incomeType = type },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (type == "SALARY") "Salary" else "Other Income",
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Income source
                        OutlinedTextField(
                            value = incomeSource,
                            onValueChange = { incomeSource = it },
                            label = { Text("Source (From whom/where)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Income notes/reason
                        OutlinedTextField(
                            value = incomeReason,
                            onValueChange = { incomeReason = it },
                            label = { Text("Reason / Note (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val parsedAmt = amount.toDoubleOrNull() ?: 0.0
                                if (parsedAmt > 0) {
                                    if (isExpense) {
                                        viewModel.addExpense(
                                            amount = parsedAmt,
                                            categoryId = selectedCategory?.id ?: categories.find { it.isDefault }?.id ?: 1L,
                                            date = date,
                                            payeeName = payeeName.ifBlank { "Unspecified Store" },
                                            paymentMode = paymentMode,
                                            note = expenseNote.ifBlank { null }
                                        )
                                    } else {
                                        viewModel.addIncome(
                                            amount = parsedAmt,
                                            type = incomeType,
                                            date = date,
                                            source = incomeSource.ifBlank { "Unspecified Source" },
                                            reason = incomeReason.ifBlank { null }
                                        )
                                    }
                                    showAddDialog = false
                                }
                            },
                            enabled = amount.toDoubleOrNull() != null && amount.toDouble() > 0 && if (isExpense) payeeName.isNotBlank() else incomeSource.isNotBlank(),
                            modifier = Modifier.weight(1f).testTag("save_transaction_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }

    // ==================== DIALOG 2: Create/Edit Category Dialog ====================
    if (showCategoryDialog) {
        val isEdit = editingCategory != null
        var catName by remember { mutableStateOf(editingCategory?.name ?: "") }
        var selectedColor by remember { mutableStateOf(editingCategory?.color ?: colorSwatches.first()) }
        var catLimit by remember { mutableStateOf(editingCategory?.monthlyLimit?.toString() ?: "") }

        Dialog(onDismissRequest = { showCategoryDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isEdit) "Edit Category" else "Add Category",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = catName,
                        onValueChange = { catName = it },
                        label = { Text("Category Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("category_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        readOnly = editingCategory?.isDefault == true // Default "Miscellaneous" name cannot be changed
                    )

                    OutlinedTextField(
                        value = catLimit,
                        onValueChange = { catLimit = it },
                        label = { Text("Monthly Spending Limit (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        placeholder = { Text("e.g., 5000 (No cap if empty)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Color swatches selector
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Accent Color",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Grid layout (4 columns x 3 rows)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (i in 0 until 6) {
                                val swatch = colorSwatches[i]
                                val isSel = selectedColor == swatch
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(swatch)))
                                        .border(
                                            width = if (isSel) 2.dp else 0.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedColor = swatch }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (i in 6 until 12) {
                                val swatch = colorSwatches[i]
                                val isSel = selectedColor == swatch
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(swatch)))
                                        .border(
                                            width = if (isSel) 2.dp else 0.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedColor = swatch }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCategoryDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (catName.isNotBlank()) {
                                    val limitVal = catLimit.toDoubleOrNull()
                                    if (isEdit && editingCategory != null) {
                                        viewModel.updateCategory(
                                            editingCategory!!.copy(
                                                name = catName.trim(),
                                                color = selectedColor,
                                                monthlyLimit = limitVal
                                            )
                                        )
                                    } else {
                                        viewModel.addCategory(
                                            name = catName.trim(),
                                            color = selectedColor,
                                            monthlyLimit = limitVal
                                        )
                                    }
                                    showCategoryDialog = false
                                }
                            },
                            enabled = catName.isNotBlank(),
                            modifier = Modifier.weight(1f).testTag("save_category_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionListItem(
    item: TransactionItem,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon swash based on type
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = when (item) {
                            is TransactionItem.ExpenseType -> Color(android.graphics.Color.parseColor(item.category?.color ?: "#FF9E80")).copy(alpha = 0.2f)
                            is TransactionItem.IncomeType -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (item) {
                        is TransactionItem.ExpenseType -> Icons.Default.ArrowUpward
                        is TransactionItem.IncomeType -> Icons.Default.ArrowDownward
                    },
                    contentDescription = null,
                    tint = when (item) {
                        is TransactionItem.ExpenseType -> Color(android.graphics.Color.parseColor(item.category?.color ?: "#FF9E80"))
                        is TransactionItem.IncomeType -> MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(20.dp)
                )
            }

            // Name and Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (item) {
                        is TransactionItem.ExpenseType -> item.expense.payeeName
                        is TransactionItem.IncomeType -> item.income.source
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (item) {
                            is TransactionItem.ExpenseType -> item.category?.name ?: "Miscellaneous"
                            is TransactionItem.IncomeType -> if (item.income.type == "SALARY") "Salary" else "Other Income"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(text = "•", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = sdf.format(Date(item.date)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val note = when (item) {
                    is TransactionItem.ExpenseType -> item.expense.note
                    is TransactionItem.IncomeType -> item.income.reason
                }
                if (!note.isNullOrBlank()) {
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Price and Delete Button Column
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = when (item) {
                        is TransactionItem.ExpenseType -> "- ₹${String.format("%,.1f", item.expense.amount)}"
                        is TransactionItem.IncomeType -> "+ ₹${String.format("%,.1f", item.income.amount)}"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = when (item) {
                        is TransactionItem.ExpenseType -> MaterialTheme.colorScheme.onSurface
                        is TransactionItem.IncomeType -> MaterialTheme.colorScheme.primary
                    }
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryListItem(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Color Swatch
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(android.graphics.Color.parseColor(category.color)))
            )

            // Name & limits
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (category.monthlyLimit != null && category.monthlyLimit > 0) {
                        "Monthly Cap: ₹${String.format("%,.0f", category.monthlyLimit)}"
                    } else {
                        "No spending limit"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Edit & Delete row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (!category.isDefault) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

sealed class TransactionItem(val date: Long) {
    data class ExpenseType(val expense: Expense, val category: Category?) : TransactionItem(expense.date)
    data class IncomeType(val income: IncomeEntry) : TransactionItem(income.date)
}
