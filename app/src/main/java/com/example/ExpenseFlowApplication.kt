package com.example

import android.app.Application
import com.example.data.database.AppDatabase
import com.example.data.repository.ExpenseRepository
import com.example.data.repository.GroupRepository
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class ExpenseFlowApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    
    val expenseRepository by lazy {
        ExpenseRepository(
            categoryDao = database.categoryDao(),
            expenseDao = database.expenseDao(),
            incomeDao = database.incomeDao()
        )
    }

    val groupRepository by lazy {
        GroupRepository(
            groupDao = database.groupDao()
        )
    }

    val settingsRepository by lazy {
        SettingsRepository(this)
    }
}
