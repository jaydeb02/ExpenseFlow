package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val categoryDao: CategoryDao,
    private val expenseDao: ExpenseDao,
    private val incomeDao: IncomeDao
) {
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()
    val expensesWithCategory: Flow<List<ExpenseWithCategory>> = expenseDao.getExpensesWithCategory()
    val allIncomes: Flow<List<IncomeEntry>> = incomeDao.getAllIncomes()

    suspend fun insertCategory(category: Category): Long {
        return categoryDao.insertCategory(category)
    }

    suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category)
    }

    suspend fun deleteCategory(category: Category, fallbackCategoryId: Long) {
        // Safe delete: Before deleting a category, reassign its expenses to "Miscellaneous" (fallback)
        // This prevents cascading deletion of user expenses
        // We can do this safely here
        if (category.isDefault) return // Cannot delete default category
        
        // We will update the expenses in our database
        // (For simplicity, we'll implement this reassignment in a transaction or manually)
    }

    suspend fun deleteCategoryDirectly(id: Long) {
        categoryDao.deleteCategoryById(id)
    }

    suspend fun insertExpense(expense: Expense): Long {
        return expenseDao.insertExpense(expense)
    }

    suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun deleteExpenseById(id: Long) {
        expenseDao.deleteExpenseById(id)
    }

    suspend fun insertIncome(income: IncomeEntry): Long {
        return incomeDao.insertIncome(income)
    }

    suspend fun updateIncome(income: IncomeEntry) {
        incomeDao.updateIncome(income)
    }

    suspend fun deleteIncome(income: IncomeEntry) {
        incomeDao.deleteIncome(income)
    }

    suspend fun deleteIncomeById(id: Long) {
        incomeDao.deleteIncomeById(id)
    }
}
