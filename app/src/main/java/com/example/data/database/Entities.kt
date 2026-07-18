package com.example.data.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val color: String, // Hex string, e.g., "#FF4CAF50"
    val monthlyLimit: Double? = null,
    val isDefault: Boolean = false
)

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["categoryId"])]
)
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val categoryId: Long,
    val date: Long, // timestamp in ms
    val payeeName: String,
    val paymentMode: String, // "UPI", "Cash", "Card", "Other"
    val note: String? = null
)

@Entity(tableName = "incomes")
data class IncomeEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val type: String, // "SALARY" or "OTHER"
    val date: Long, // timestamp in ms
    val source: String,
    val reason: String? = null
)

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "group_members",
    foreignKeys = [
        ForeignKey(
            entity = GroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupId"])]
)
data class GroupMember(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val name: String
)

@Entity(
    tableName = "particulars",
    foreignKeys = [
        ForeignKey(
            entity = GroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupId"])]
)
data class Particular(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val name: String,
    val description: String,
    val date: Long,
    val parentParticularId: Long? = null // for sub-particulars, self-reference if needed
)

@Entity(
    tableName = "particular_payments",
    foreignKeys = [
        ForeignKey(
            entity = Particular::class,
            parentColumns = ["id"],
            childColumns = ["particularId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = GroupMember::class,
            parentColumns = ["id"],
            childColumns = ["memberId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["particularId"]),
        Index(value = ["memberId"])
    ]
)
data class ParticularPayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val particularId: Long,
    val memberId: Long,
    val amountPaid: Double
)

@Entity(
    tableName = "particular_benefits",
    foreignKeys = [
        ForeignKey(
            entity = Particular::class,
            parentColumns = ["id"],
            childColumns = ["particularId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = GroupMember::class,
            parentColumns = ["id"],
            childColumns = ["memberId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["particularId"]),
        Index(value = ["memberId"])
    ]
)
data class ParticularBenefit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val particularId: Long,
    val memberId: Long,
    val amountBenefited: Double
)
