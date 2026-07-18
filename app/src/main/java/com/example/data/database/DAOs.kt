package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class ExpenseWithCategory(
    @Embedded val expense: Expense,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: Category?
)

data class ParticularWithRelations(
    @Embedded val particular: Particular,
    @Relation(
        parentColumn = "id",
        entityColumn = "particularId"
    )
    val payments: List<ParticularPayment>,
    @Relation(
        parentColumn = "id",
        entityColumn = "particularId"
    )
    val benefits: List<ParticularBenefit>
)

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryById(id: Long): Category?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Update
    suspend fun updateCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteCategoryById(id: Long)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Transaction
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getExpensesWithCategory(): Flow<List<ExpenseWithCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Update
    suspend fun updateExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)
}

@Dao
interface IncomeDao {
    @Query("SELECT * FROM incomes ORDER BY date DESC")
    fun getAllIncomes(): Flow<List<IncomeEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: IncomeEntry): Long

    @Update
    suspend fun updateIncome(income: IncomeEntry)

    @Delete
    suspend fun deleteIncome(income: IncomeEntry)

    @Query("DELETE FROM incomes WHERE id = :id")
    suspend fun deleteIncomeById(id: Long)
}

@Dao
interface GroupDao {
    @Query("SELECT * FROM groups ORDER BY createdAt DESC")
    fun getAllGroups(): Flow<List<GroupEntity>>

    @Query("SELECT * FROM groups WHERE id = :id")
    fun getGroupById(id: Long): Flow<GroupEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: GroupEntity): Long

    @Query("DELETE FROM groups WHERE id = :id")
    suspend fun deleteGroupById(id: Long)

    @Query("SELECT * FROM group_members WHERE groupId = :groupId ORDER BY name ASC")
    fun getMembersForGroup(groupId: Long): Flow<List<GroupMember>>

    @Query("SELECT * FROM group_members WHERE groupId = :groupId ORDER BY name ASC")
    suspend fun getMembersForGroupSync(groupId: Long): List<GroupMember>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: GroupMember): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<GroupMember>)

    @Query("DELETE FROM group_members WHERE id = :id")
    suspend fun deleteMemberById(id: Long)

    @Transaction
    @Query("SELECT * FROM particulars WHERE groupId = :groupId ORDER BY date DESC")
    fun getParticularsForGroup(groupId: Long): Flow<List<ParticularWithRelations>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticular(particular: Particular): Long

    @Query("DELETE FROM particulars WHERE id = :id")
    suspend fun deleteParticularById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticularPayment(payment: ParticularPayment): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticularPayments(payments: List<ParticularPayment>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticularBenefit(benefit: ParticularBenefit): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticularBenefits(benefits: List<ParticularBenefit>)

    @Query("DELETE FROM particular_payments WHERE particularId = :particularId")
    suspend fun deleteParticularPayments(particularId: Long)

    @Query("DELETE FROM particular_benefits WHERE particularId = :particularId")
    suspend fun deleteParticularBenefits(particularId: Long)
}
