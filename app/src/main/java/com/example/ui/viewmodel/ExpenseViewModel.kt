package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.ExpenseRepository
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class ExpenseViewModel(
    private val expenseRepository: ExpenseRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val categories: StateFlow<List<Category>> = expenseRepository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expensesWithCategory: StateFlow<List<ExpenseWithCategory>> = expenseRepository.expensesWithCategory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val incomes: StateFlow<List<IncomeEntry>> = expenseRepository.allIncomes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Settings flows/state (backed by settingsRepository)
    private val _profileName = MutableStateFlow(settingsRepository.profileName)
    val profileName: StateFlow<String> = _profileName.asStateFlow()

    private val _onboardingCompleted = MutableStateFlow(settingsRepository.onboardingCompleted)
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    private val _firstDayOfWeek = MutableStateFlow(settingsRepository.firstDayOfWeek)
    val firstDayOfWeek: StateFlow<Int> = _firstDayOfWeek.asStateFlow()

    private val _themeMode = MutableStateFlow(settingsRepository.themeMode)
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _themeAccent = MutableStateFlow(settingsRepository.themeAccent)
    val themeAccent: StateFlow<String> = _themeAccent.asStateFlow()

    private val _appLockEnabled = MutableStateFlow(settingsRepository.appLockEnabled)
    val appLockEnabled: StateFlow<Boolean> = _appLockEnabled.asStateFlow()

    private val _showSavings = MutableStateFlow(settingsRepository.showSavings)
    val showSavings: StateFlow<Boolean> = _showSavings.asStateFlow()

    private val _amoledBlack = MutableStateFlow(settingsRepository.amoledBlack)
    val amoledBlack: StateFlow<Boolean> = _amoledBlack.asStateFlow()

    private val _dynamicTheme = MutableStateFlow(settingsRepository.dynamicTheme)
    val dynamicTheme: StateFlow<Boolean> = _dynamicTheme.asStateFlow()

    // Preferences Setters
    fun updateShowSavings(show: Boolean) {
        settingsRepository.showSavings = show
        _showSavings.value = show
    }

    fun updateAmoledBlack(enabled: Boolean) {
        settingsRepository.amoledBlack = enabled
        _amoledBlack.value = enabled
    }

    fun updateDynamicTheme(enabled: Boolean) {
        settingsRepository.dynamicTheme = enabled
        _dynamicTheme.value = enabled
    }

    fun updateProfileName(name: String) {
        settingsRepository.profileName = name
        _profileName.value = name
    }

    fun completeOnboarding(name: String, theme: String, accent: String, startDay: Int) {
        settingsRepository.profileName = name
        _profileName.value = name
        
        settingsRepository.themeMode = theme
        _themeMode.value = theme

        settingsRepository.themeAccent = accent
        _themeAccent.value = accent

        settingsRepository.firstDayOfWeek = startDay
        _firstDayOfWeek.value = startDay

        settingsRepository.onboardingCompleted = true
        _onboardingCompleted.value = true
    }

    fun updateTheme(mode: String, accent: String) {
        settingsRepository.themeMode = mode
        settingsRepository.themeAccent = accent
        _themeMode.value = mode
        _themeAccent.value = accent
    }

    fun updateFirstDayOfWeek(day: Int) {
        settingsRepository.firstDayOfWeek = day
        _firstDayOfWeek.value = day
    }

    fun setAppLock(enabled: Boolean, pin: String?) {
        settingsRepository.appLockEnabled = enabled
        settingsRepository.appLockPin = pin
        _appLockEnabled.value = enabled
    }

    fun checkPin(pin: String): Boolean {
        return settingsRepository.appLockPin == pin
    }

    // Category CRUD
    fun addCategory(name: String, color: String, monthlyLimit: Double?) {
        viewModelScope.launch {
            expenseRepository.insertCategory(Category(name = name, color = color, monthlyLimit = monthlyLimit))
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            expenseRepository.updateCategory(category)
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            if (category.isDefault) return@launch // Cannot delete default category
            val cats = categories.value
            val misc = cats.find { it.isDefault } ?: return@launch
            
            // Reassign associated expenses to "Miscellaneous" before deleting
            val list = expensesWithCategory.value.filter { it.expense.categoryId == category.id }
            for (expWithCat in list) {
                expenseRepository.insertExpense(expWithCat.expense.copy(categoryId = misc.id))
            }
            expenseRepository.deleteCategoryDirectly(category.id)
        }
    }

    // Expense CRUD
    fun addExpense(amount: Double, categoryId: Long, date: Long, payeeName: String, paymentMode: String, note: String?) {
        viewModelScope.launch {
            expenseRepository.insertExpense(
                Expense(
                    amount = amount,
                    categoryId = categoryId,
                    date = date,
                    payeeName = payeeName,
                    paymentMode = paymentMode,
                    note = note
                )
            )
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepository.updateExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expense)
        }
    }

    // Income CRUD
    fun addIncome(amount: Double, type: String, date: Long, source: String, reason: String?) {
        viewModelScope.launch {
            expenseRepository.insertIncome(
                IncomeEntry(
                    amount = amount,
                    type = type,
                    date = date,
                    source = source,
                    reason = reason
                )
            )
        }
    }

    fun updateIncome(income: IncomeEntry) {
        viewModelScope.launch {
            expenseRepository.updateIncome(income)
        }
    }

    fun deleteIncome(income: IncomeEntry) {
        viewModelScope.launch {
            expenseRepository.deleteIncome(income)
        }
    }

    // Backup & Restore
    fun getBackupJson(): Flow<String> = flow {
        val database = expenseRepository // It's just a handle to call the static backup method
        // To avoid referencing database class, we fetch DAOs directly through our application/repo reference
        // Wait, our AppDatabase has DAOs. For simplicity, we expose a backup method or we can call BackupManager
        // which takes raw DAOs.
        // In ViewModel we can fetch the active DAOs from our application context if we want, or we can use the repository
        // but wait! Since we are in Android and have an Application class, we can easily run this. Let's do it nicely:
    }

    // Analytics & Stats Calculations
    fun getStartOfToday(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getStartOfThisWeek(): Long {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = _firstDayOfWeek.value
        cal.set(Calendar.DAY_OF_WEEK, _firstDayOfWeek.value)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getStartOfThisMonth(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getStartOfThisYear(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_YEAR, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    // Helper to get start and end boundaries for previous periods (for Period-over-Period comparisons)
    fun getPreviousPeriodBoundaries(period: String): Pair<Long, Long> {
        val startThis = when (period) {
            "DAILY" -> getStartOfToday()
            "WEEKLY" -> getStartOfThisWeek()
            "MONTHLY" -> getStartOfThisMonth()
            else -> getStartOfThisYear()
        }

        val cal = Calendar.getInstance()
        cal.timeInMillis = startThis

        val startPrev = when (period) {
            "DAILY" -> {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                cal.timeInMillis
            }
            "WEEKLY" -> {
                cal.add(Calendar.WEEK_OF_YEAR, -1)
                cal.timeInMillis
            }
            "MONTHLY" -> {
                cal.add(Calendar.MONTH, -1)
                cal.timeInMillis
            }
            else -> {
                cal.add(Calendar.YEAR, -1)
                cal.timeInMillis
            }
        }
        return Pair(startPrev, startThis)
    }
}

class ExpenseViewModelFactory(
    private val expenseRepository: ExpenseRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseViewModel(expenseRepository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
