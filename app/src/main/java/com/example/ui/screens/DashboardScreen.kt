package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.Category
import com.example.data.database.ExpenseWithCategory
import com.example.data.database.IncomeEntry
import com.example.ui.components.DonutChart
import com.example.ui.components.PieChartData
import com.example.ui.components.TrendBarChart
import com.example.ui.theme.responsiveDimens
import com.example.ui.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: ExpenseViewModel,
    modifier: Modifier = Modifier
) {
    val profileName by viewModel.profileName.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val expensesWithCategory by viewModel.expensesWithCategory.collectAsState()
    val incomes by viewModel.incomes.collectAsState()
    val showSavings by viewModel.showSavings.collectAsState()

    var activePeriodTab by remember { mutableStateOf("MONTHLY") } // "DAILY", "WEEKLY", "MONTHLY", "YEARLY"

    val startOfMonth = viewModel.getStartOfThisMonth()
    val startOfToday = viewModel.getStartOfToday()
    val startOfThisWeek = viewModel.getStartOfThisWeek()
    val startOfThisYear = viewModel.getStartOfThisYear()

    // 1. Calculate Summary Stats (Current Month)
    val currentMonthExpenses = remember(expensesWithCategory) {
        expensesWithCategory.filter { it.expense.date >= startOfMonth }
    }
    val totalSpendThisMonth = remember(currentMonthExpenses) {
        currentMonthExpenses.sumOf { it.expense.amount }
    }

    val currentMonthIncomes = remember(incomes) {
        incomes.filter { it.date >= startOfMonth }
    }
    val totalSalaryIncome = remember(currentMonthIncomes) {
        currentMonthIncomes.filter { it.type == "SALARY" }.sumOf { it.amount }
    }
    val totalOtherIncome = remember(currentMonthIncomes) {
        currentMonthIncomes.filter { it.type == "OTHER" }.sumOf { it.amount }
    }
    val netSavings = remember(totalSalaryIncome, totalSpendThisMonth) {
        totalSalaryIncome - totalSpendThisMonth
    }

    // 2. Filter expenses based on the active period tab
    val activePeriodExpenses = remember(expensesWithCategory, activePeriodTab) {
        val startBoundary = when (activePeriodTab) {
            "DAILY" -> startOfToday
            "WEEKLY" -> startOfThisWeek
            "MONTHLY" -> startOfMonth
            else -> startOfThisYear
        }
        expensesWithCategory.filter { it.expense.date >= startBoundary }
    }

    // 3. Prepare Pie Chart Data (Category split in active period)
    val pieChartData = remember(activePeriodExpenses, categories) {
        val group = activePeriodExpenses.groupBy { it.expense.categoryId }
        categories.map { cat ->
            val sum = group[cat.id]?.sumOf { it.expense.amount } ?: 0.0
            PieChartData(
                name = cat.name,
                value = sum,
                color = Color(android.graphics.Color.parseColor(cat.color))
            )
        }.filter { it.value > 0 }
    }

    // 4. Prepare Trend Chart Data
    val trendData = remember(expensesWithCategory, activePeriodTab) {
        val calendar = Calendar.getInstance()
        when (activePeriodTab) {
            "DAILY" -> {
                // Last 7 days
                val values = MutableList(7) { 0.0 }
                val labels = MutableList(7) { "" }
                val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                
                for (i in 6 downTo 0) {
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.DAY_OF_YEAR, -i)
                    labels[6 - i] = dayFormat.format(cal.time)
                    
                    cal.set(Calendar.HOUR_OF_DAY, 0)
                    cal.set(Calendar.MINUTE, 0)
                    cal.set(Calendar.SECOND, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                    val start = cal.timeInMillis
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                    val end = cal.timeInMillis
                    
                    values[6 - i] = expensesWithCategory
                        .filter { it.expense.date in start until end }
                        .sumOf { it.expense.amount }
                }
                Pair(values, labels)
            }
            "WEEKLY" -> {
                // Last 4 weeks
                val values = MutableList(4) { 0.0 }
                val labels = listOf("W1", "W2", "W3", "W4")
                for (i in 3 downTo 0) {
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.WEEK_OF_YEAR, -i)
                    cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                    cal.set(Calendar.HOUR_OF_DAY, 0)
                    cal.set(Calendar.MINUTE, 0)
                    val start = cal.timeInMillis
                    cal.add(Calendar.WEEK_OF_YEAR, 1)
                    val end = cal.timeInMillis
                    
                    values[3 - i] = expensesWithCategory
                        .filter { it.expense.date in start until end }
                        .sumOf { it.expense.amount }
                }
                Pair(values, labels)
            }
            "MONTHLY" -> {
                // Last 6 months
                val values = MutableList(6) { 0.0 }
                val labels = MutableList(6) { "" }
                val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
                for (i in 5 downTo 0) {
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.MONTH, -i)
                    labels[5 - i] = monthFormat.format(cal.time)
                    
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    cal.set(Calendar.HOUR_OF_DAY, 0)
                    val start = cal.timeInMillis
                    cal.add(Calendar.MONTH, 1)
                    val end = cal.timeInMillis
                    
                    values[5 - i] = expensesWithCategory
                        .filter { it.expense.date in start until end }
                        .sumOf { it.expense.amount }
                }
                Pair(values, labels)
            }
            else -> {
                // Last 4 years
                val values = MutableList(4) { 0.0 }
                val labels = MutableList(4) { "" }
                for (i in 3 downTo 0) {
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.YEAR, -i)
                    labels[3 - i] = cal.get(Calendar.YEAR).toString()
                    
                    cal.set(Calendar.DAY_OF_YEAR, 1)
                    cal.set(Calendar.HOUR_OF_DAY, 0)
                    val start = cal.timeInMillis
                    cal.add(Calendar.YEAR, 1)
                    val end = cal.timeInMillis
                    
                    values[3 - i] = expensesWithCategory
                        .filter { it.expense.date in start until end }
                        .sumOf { it.expense.amount }
                }
                Pair(values, labels)
            }
        }
    }

    // 5. SURFACED INSIGHTS (Calculated relative to current Month)
    val insights = remember(expensesWithCategory, categories, totalSpendThisMonth) {
        val group = currentMonthExpenses.groupBy { it.expense.categoryId }
        val topCategory = categories.map { cat ->
            cat to (group[cat.id]?.sumOf { it.expense.amount } ?: 0.0)
        }.filter { it.second > 0 }.maxByOrNull { it.second }

        val biggestExpense = currentMonthExpenses.maxByOrNull { it.expense.amount }

        val categoryNearestLimit = categories.filter { it.monthlyLimit != null && it.monthlyLimit > 0 }.map { cat ->
            val spend = group[cat.id]?.sumOf { it.expense.amount } ?: 0.0
            val pct = (spend / cat.monthlyLimit!!).toFloat()
            Triple(cat, pct, spend)
        }.filter { it.third > 0 }.maxByOrNull { it.second }

        val velocityComparison: String? = run {
            val (prevStart, prevEnd) = viewModel.getPreviousPeriodBoundaries("MONTHLY")
            val prevMonthSpend = expensesWithCategory.filter { it.expense.date in prevStart until prevEnd }.sumOf { it.expense.amount }
            if (prevMonthSpend > 0) {
                val pctDiff = (((totalSpendThisMonth - prevMonthSpend) / prevMonthSpend) * 100).toInt()
                if (pctDiff < 0) {
                    "Spent ${Math.abs(pctDiff)}% less than last month!"
                } else if (pctDiff > 0) {
                    "Spent $pctDiff% more than last month."
                } else {
                    "Spending is on par with last month."
                }
            } else {
                null
            }
        }

        Quadruple(topCategory, biggestExpense, categoryNearestLimit, velocityComparison)
    }

    val dimens = MaterialTheme.responsiveDimens
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(dimens.paddingMedium),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium)
        ) {
        // Welcome and Greeting Heading
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Hello, ${profileName.ifEmpty { "User" }}!",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Your offline expense summary",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ==================== Monthly Net Balance Card ====================
        Card(
            modifier = Modifier.fillMaxWidth().testTag("dashboard_balance_card"),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(dimens.cardCornerRadius)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                            )
                        )
                    )
                    .padding(dimens.paddingLarge)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (showSavings) Icons.Default.Savings else Icons.Default.Payments,
                                contentDescription = "Card Icon",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = if (showSavings) "This Month's Savings" else "This Month's Spent",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // Compact modern quick toggle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.updateShowSavings(!showSavings) }
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.25f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (showSavings) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle savings",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Savings",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Balance Big Display
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (showSavings) {
                                "₹${String.format("%,.2f", netSavings)}"
                            } else {
                                "₹${String.format("%,.2f", totalSpendThisMonth)}"
                            },
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-1).sp
                            ),
                            color = if (showSavings && netSavings < 0) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                        if (showSavings) {
                            Text(
                                text = if (netSavings >= 0) "Great! You are within your budget" else "Alert: You have exceeded your salary!",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (netSavings >= 0) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        } else {
                            Text(
                                text = "Total money spent from expenses",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }

                    if (showSavings) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))

                        // Income / Expenses Row breakdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDownward,
                                        contentDescription = "Income",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "SALARY INCOME",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = dimens.textCaption
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "₹${String.format("%,.0f", totalSalaryIncome)}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = dimens.textTitleMedium
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = "Spent",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "MONTHLY SPENT",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = dimens.textCaption
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "₹${String.format("%,.0f", totalSpendThisMonth)}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = dimens.textTitleMedium
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (totalOtherIncome > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddCard,
                                            contentDescription = "Other income",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "Other Income (Excluded from savings)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                    Text(
                                        text = "+ ₹${String.format("%,.0f", totalOtherIncome)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==================== Period Tabs Selector ====================
        TabRow(
            selectedTabIndex = when (activePeriodTab) {
                "DAILY" -> 0
                "WEEKLY" -> 1
                "MONTHLY" -> 2
                else -> 3
            },
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            val tabs = listOf("DAILY", "WEEKLY", "MONTHLY", "YEARLY")
            val isCompact = dimens.screenWidthDp < 380
            val tabFontSize = if (isCompact) 11.sp else dimens.textBodyMedium
            tabs.forEachIndexed { idx, tab ->
                Tab(
                    selected = activePeriodTab == tab,
                    onClick = { activePeriodTab = tab },
                    text = {
                        Text(
                            text = tab.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = tabFontSize
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    }
                )
            }
        }

        // ==================== Charts Grid Area ====================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium)
            ) {
                Text(
                    text = "Visual spending split",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Render Donut Chart
                DonutChart(
                    data = pieChartData,
                    totalText = "₹${String.format("%.0f", pieChartData.sumOf { it.value })}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                Text(
                    text = "Spending Velocity & Trends",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Render Trend Bar Chart
                TrendBarChart(
                    values = trendData.first,
                    labels = trendData.second,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            }
        }

        // ==================== Budget Category Limits ====================
        val limitCategories = remember(categories) {
            categories.filter { it.monthlyLimit != null && it.monthlyLimit > 0 }
        }

        if (limitCategories.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(dimens.paddingMedium),
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)
                ) {
                    Text(
                        text = "Monthly Budget Limits",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = dimens.textTitleMedium
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    limitCategories.forEach { cat ->
                        val spend = currentMonthExpenses.filter { it.expense.categoryId == cat.id }.sumOf { it.expense.amount }
                        val limit = cat.monthlyLimit ?: 1.0
                        val progress = (spend / limit).toFloat()

                        val progressColor = when {
                            progress >= 1.0f -> MaterialTheme.colorScheme.error
                            progress >= 0.8f -> Color(0xFFFFA726) // Amber
                            else -> MaterialTheme.colorScheme.primary
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(Color(android.graphics.Color.parseColor(cat.color)), CircleShape)
                                    )
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = dimens.textBodyMedium
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "₹${String.format("%.0f", spend)} / ₹${String.format("%.0f", limit)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = dimens.textBodySmall
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }

                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                LinearProgressIndicator(
                                    progress = { Math.min(progress, 1.0f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = progressColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }

                            if (progress >= 1.0f) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Alert",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Budget exceeded by ₹${String.format("%.0f", spend - limit)}!",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = dimens.textCaption
                                        ),
                                        color = MaterialTheme.colorScheme.error,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==================== Surfaced Insights Card ====================
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)
            ) {
                Text(
                    text = "Financial Insights",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Insight 1: Top Category
                insights.first?.let { (cat, amount) ->
                    InsightRow(
                        icon = Icons.Default.TrendingUp,
                        title = "Top Spending Category",
                        description = "You spent ₹${String.format("%.0f", amount)} on ${cat.name} this month."
                    )
                }

                // Insight 2: Biggest Expense
                insights.second?.let { expWithCat ->
                    InsightRow(
                        icon = Icons.Default.Receipt,
                        title = "Largest Single Expense",
                        description = "Logged ₹${String.format("%.0f", expWithCat.expense.amount)} for \"${expWithCat.expense.payeeName}\" on ${SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(expWithCat.expense.date))}."
                    )
                }

                // Insight 3: Closest to Budget Limit
                insights.third?.let { (cat, pct, spend) ->
                    val isExceeded = pct >= 1.0f
                    InsightRow(
                        icon = if (isExceeded) Icons.Default.Dangerous else Icons.Default.Speed,
                        iconTint = if (isExceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        title = if (isExceeded) "Over Limit" else "Budget Warning",
                        description = if (isExceeded) {
                            "You have exceeded your ${cat.name} budget limits."
                        } else {
                            "You have used ${String.format("%.0f", pct * 100)}% of your budget for ${cat.name}."
                        }
                    )
                }

                // Insight 4: Spend velocity comparison
                insights.fourth?.let { velocityMsg ->
                    InsightRow(
                        icon = Icons.Default.CompareArrows,
                        title = "Month-over-Month Velocity",
                        description = velocityMsg
                    )
                }

                if (insights.first == null && insights.second == null) {
                    Text(
                        text = "Start logging personal expenses and income to reveal real-time insights.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimens.paddingMedium)
                    )
                }
            }
            Spacer(modifier = Modifier.height(96.dp * dimens.scaleFactor))
        }
    }
}
}

@Composable
fun InsightRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    iconTint: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconTint.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Simple Quadruple helper class
data class Quadruple<out A, out B, out C, out D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
