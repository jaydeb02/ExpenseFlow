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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.BorderStroke
import com.example.data.database.Category
import com.example.data.database.Expense
import com.example.data.database.IncomeEntry
import com.example.ui.viewmodel.ExpenseViewModel
import com.example.ui.theme.responsiveDimens
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransactionsScreen(
    viewModel: ExpenseViewModel,
    modifier: Modifier = Modifier
) {
    val dimens = MaterialTheme.responsiveDimens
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
        // Row 1
        "#006C4C", "#3B5BA9", "#7545A9", "#A53C1B", "#E91E63", "#00BCD4",
        // Row 2
        "#FFC107", "#9C27B0", "#4CAF50", "#FF5722", "#607D8B", "#795548",
        // Row 3
        "#3F51B5", "#8BC34A", "#CDDC39", "#673AB7", "#03A9F4", "#009688",
        // Row 4
        "#E53935", "#FF7043", "#FDD835", "#D81B60", "#26A69A", "#1A237E"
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
                    modifier = Modifier.padding(bottom = 92.dp).testTag("add_category_fab"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Category")
                }
            } else {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.padding(bottom = 92.dp).testTag("add_transaction_fab"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Transaction")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)
            ) {
                Spacer(modifier = Modifier.height(dimens.paddingSmall))

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ledger",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Track and manage your incomes, expenses, and categories.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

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
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 110.dp)
                ) {
                    items(
                        items = categories,
                        key = { cat -> cat.id }
                    ) { cat ->
                        CategoryListItem(
                            category = cat,
                            onEdit = {
                                editingCategory = cat
                                showCategoryDialog = true
                            },
                            onDelete = { viewModel.deleteCategory(cat) },
                            modifier = Modifier.animateItem()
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
                        contentPadding = PaddingValues(bottom = 110.dp)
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

        Dialog(
            onDismissRequest = { showAddDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 480.dp)
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    // Type Toggle Buttons with dynamic backgrounds and vibrant states
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(4.dp)
                    ) {
                        val isExpenseOptions = listOf(true to "Expense", false to "Income")
                        isExpenseOptions.forEach { (option, label) ->
                            val isSel = isExpense == option
                            val bgSelectedColor = if (option) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            val bgUnselectedColor = Color.Transparent
                            val contentSelectedColor = if (option) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                            val contentUnselectedColor = MaterialTheme.colorScheme.onSurfaceVariant

                            val bgColor by animateColorAsState(if (isSel) bgSelectedColor else bgUnselectedColor, label = "bg")
                            val textColor by animateColorAsState(if (isSel) contentSelectedColor else contentUnselectedColor, label = "text")

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bgColor)
                                    .clickable { isExpense = option },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = textColor,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Section 1: Basic Information Card (Primary colors)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Basic Details",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Shared: Amount field with Rupee leading prefix
                            OutlinedTextField(
                                value = amount,
                                onValueChange = { amount = it },
                                label = { Text("Amount") },
                                leadingIcon = { 
                                    Text(
                                        text = "₹", 
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.primary
                                    ) 
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("transaction_amount_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // Shared: Date Picker row with Calendar icon
                            OutlinedTextField(
                                value = sdf.format(Date(date)),
                                onValueChange = {},
                                label = { Text("Date") },
                                readOnly = true,
                                leadingIcon = { 
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday, 
                                        contentDescription = null, 
                                        tint = MaterialTheme.colorScheme.primary
                                    ) 
                                },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        val cal = Calendar.getInstance()
                                        val picker = DatePickerDialog(
                                            context,
                                            { _, year, month, dayOfMonth ->
                                                val selectedCal = Calendar.getInstance()
                                                selectedCal.set(year, month, dayOfMonth)
                                                date = selectedCal.timeInMillis
                                            },
                                            cal.get(Calendar.YEAR),
                                            cal.get(Calendar.MONTH),
                                            cal.get(Calendar.DAY_OF_MONTH)
                                        )
                                        picker.datePicker.maxDate = System.currentTimeMillis()
                                        picker.show()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.Edit, 
                                            contentDescription = "Pick Date",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // Section 2: Categorization & Source Card (Secondary colors)
                    val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.12f)
                    val secondaryBorderColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                    val secondaryColor = MaterialTheme.colorScheme.secondary

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, secondaryBorderColor, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = secondaryContainerColor),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = null,
                                    tint = secondaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isExpense) "Category & Merchant" else "Income Classification",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = secondaryColor
                                )
                            }

                            if (isExpense) {
                                // Expense category Dropdown select with visual color indicator
                                var expandedCat by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = selectedCategory?.name ?: "Miscellaneous",
                                        onValueChange = {},
                                        label = { Text("Category") },
                                        readOnly = true,
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(android.graphics.Color.parseColor(selectedCategory?.color ?: "#FF9E80")))
                                            )
                                        },
                                        trailingIcon = {
                                            IconButton(onClick = { expandedCat = true }) {
                                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = secondaryColor)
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
                                                leadingIcon = {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(12.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(android.graphics.Color.parseColor(cat.color)))
                                                    )
                                                },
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
                                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = secondaryColor) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("transaction_payee_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            } else {
                                // Income fields: Type Selector
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Income Type",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val types = listOf("SALARY" to "Salary", "OTHER" to "Other Income")
                                        types.forEach { (type, label) ->
                                            val isSel = incomeType == type
                                            val bgSelectedColor = MaterialTheme.colorScheme.secondaryContainer
                                            val bgUnselectedColor = Color.Transparent
                                            val contentSelectedColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            val contentUnselectedColor = MaterialTheme.colorScheme.onSurfaceVariant

                                            val bgColor by animateColorAsState(if (isSel) bgSelectedColor else bgUnselectedColor, label = "bg_type")
                                            val textColor by animateColorAsState(if (isSel) contentSelectedColor else contentUnselectedColor, label = "text_type")

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(bgColor)
                                                    .clickable { incomeType = type },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = textColor,
                                                    textAlign = TextAlign.Center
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
                                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = secondaryColor) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }

                    // Section 3: Extra Info / Mode Card (Tertiary colors)
                    val tertiaryContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.12f)
                    val tertiaryBorderColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                    val tertiaryColor = MaterialTheme.colorScheme.tertiary

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, tertiaryBorderColor, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = tertiaryContainerColor),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = tertiaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Payment Method & Notes",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = tertiaryColor
                                )
                            }

                            if (isExpense) {
                                // Payment mode Selector Buttons with dynamic animated indicator
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Payment Mode",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val modes = listOf("UPI", "Cash", "Card", "Other")
                                        modes.forEach { mode ->
                                            val isSel = paymentMode == mode
                                            val bgSelectedColor = MaterialTheme.colorScheme.tertiaryContainer
                                            val bgUnselectedColor = Color.Transparent
                                            val contentSelectedColor = MaterialTheme.colorScheme.onTertiaryContainer
                                            val contentUnselectedColor = MaterialTheme.colorScheme.onSurfaceVariant

                                            val bgColor by animateColorAsState(if (isSel) bgSelectedColor else bgUnselectedColor, label = "bg_mode")
                                            val textColor by animateColorAsState(if (isSel) contentSelectedColor else contentUnselectedColor, label = "text_mode")

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(36.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(bgColor)
                                                    .clickable { paymentMode = mode },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = mode,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = textColor,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }

                                // Expense note
                                OutlinedTextField(
                                    value = expenseNote,
                                    onValueChange = { expenseNote = it },
                                    label = { Text("Note (Optional)") },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = tertiaryColor) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            } else {
                                // Income notes/reason
                                OutlinedTextField(
                                    value = incomeReason,
                                    onValueChange = { incomeReason = it },
                                    label = { Text("Reason / Note (Optional)") },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = tertiaryColor) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Buttons Layout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Cancel", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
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
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isExpense) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                contentColor = if (isExpense) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text("Save", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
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

        Dialog(
            onDismissRequest = { showCategoryDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 480.dp)
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    // Section 1: Category Settings Card (Primary themed)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Category Details",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Category Name field with label icon
                            OutlinedTextField(
                                value = catName,
                                onValueChange = { catName = it },
                                label = { Text("Category Name") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("category_name_input"),
                                shape = RoundedCornerShape(12.dp),
                                readOnly = editingCategory?.isDefault == true
                            )

                            // Spending limit field with Rupee icon
                            OutlinedTextField(
                                value = catLimit,
                                onValueChange = { catLimit = it },
                                label = { Text("Monthly Spending Limit (Optional)") },
                                leadingIcon = { 
                                    Text(
                                        text = "₹", 
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    ) 
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                placeholder = { Text("e.g., 5000 (No cap if empty)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // Section 2: Accent Color Picker Card (Secondary themed)
                    val secondaryColor = MaterialTheme.colorScheme.secondary
                    val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.12f)
                    val secondaryBorderColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, secondaryBorderColor, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = secondaryContainerColor),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(selectedColor)))
                                )
                                Text(
                                    text = "Visual Accent & Colors",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = secondaryColor
                                )
                            }

                            Text(
                                text = "Select a custom card & tag swatch:",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                             // Color swatches selector (Grid layout: 6 columns per row)
                             val chunks = remember(colorSwatches) { colorSwatches.chunked(6) }
                             Column(
                                 verticalArrangement = Arrangement.spacedBy(6.dp),
                                 modifier = Modifier.fillMaxWidth()
                             ) {
                                 chunks.forEach { rowSwatches ->
                                     Row(
                                         modifier = Modifier.fillMaxWidth(),
                                         horizontalArrangement = Arrangement.SpaceBetween
                                     ) {
                                         rowSwatches.forEach { swatch ->
                                             val isSel = selectedColor == swatch
                                             Box(
                                                 modifier = Modifier
                                                     .size(36.dp)
                                                     .clip(CircleShape)
                                                     .background(Color(android.graphics.Color.parseColor(swatch)))
                                                     .border(
                                                         width = if (isSel) 3.dp else 0.dp,
                                                         color = if (isSel) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                                         shape = CircleShape
                                                     )
                                                     .clickable { selectedColor = swatch }
                                             )
                                         }
                                         if (rowSwatches.size < 6) {
                                             repeat(6 - rowSwatches.size) {
                                                 Spacer(modifier = Modifier.size(36.dp))
                                             }
                                         }
                                     }
                                 }
                             }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Buttons Layout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCategoryDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Cancel", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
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
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(android.graphics.Color.parseColor(selectedColor)),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Save", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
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
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = MaterialTheme.responsiveDimens
    val parsedColor = remember(category.color) {
        try {
            Color(android.graphics.Color.parseColor(category.color))
        } catch (e: Exception) {
            Color.Gray
        }
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                border = BorderStroke(1.2.dp, parsedColor.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(24.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            parsedColor.copy(alpha = 0.15f),
                            parsedColor.copy(alpha = 0.02f)
                        )
                    )
                )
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
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = dimens.textBodyMedium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (category.monthlyLimit != null && category.monthlyLimit > 0) {
                        "Monthly Cap: ₹${String.format("%,.0f", category.monthlyLimit)}"
                    } else {
                        "No spending limit"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = dimens.textCaption
                    ),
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
