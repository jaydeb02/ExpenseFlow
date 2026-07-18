package com.example.data.repository

import android.content.Context
import com.example.data.database.*
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    suspend fun exportBackup(
        categoryDao: CategoryDao,
        expenseDao: ExpenseDao,
        incomeDao: IncomeDao,
        groupDao: GroupDao,
        settings: SettingsRepository
    ): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("timestamp", System.currentTimeMillis())

        // Export settings
        val jsonSettings = JSONObject().apply {
            put("profileName", settings.profileName)
            put("onboardingCompleted", settings.onboardingCompleted)
            put("firstDayOfWeek", settings.firstDayOfWeek)
            put("themeMode", settings.themeMode)
            put("themeAccent", settings.themeAccent)
            put("appLockEnabled", settings.appLockEnabled)
            put("appLockPin", settings.appLockPin ?: "")
        }
        root.put("settings", jsonSettings)

        // Export categories
        val categories = categoryDao.getAllCategories().first()
        val jsonCategories = JSONArray()
        for (cat in categories) {
            jsonCategories.put(JSONObject().apply {
                put("id", cat.id)
                put("name", cat.name)
                put("color", cat.color)
                put("monthlyLimit", cat.monthlyLimit ?: JSONObject.NULL)
                put("isDefault", cat.isDefault)
            })
        }
        root.put("categories", jsonCategories)

        // Export expenses
        val expenses = expenseDao.getAllExpenses().first()
        val jsonExpenses = JSONArray()
        for (exp in expenses) {
            jsonExpenses.put(JSONObject().apply {
                put("id", exp.id)
                put("amount", exp.amount)
                put("categoryId", exp.categoryId)
                put("date", exp.date)
                put("payeeName", exp.payeeName)
                put("paymentMode", exp.paymentMode)
                put("note", exp.note ?: JSONObject.NULL)
            })
        }
        root.put("expenses", jsonExpenses)

        // Export incomes
        val incomes = incomeDao.getAllIncomes().first()
        val jsonIncomes = JSONArray()
        for (inc in incomes) {
            jsonIncomes.put(JSONObject().apply {
                put("id", inc.id)
                put("amount", inc.amount)
                put("type", inc.type)
                put("date", inc.date)
                put("source", inc.source)
                put("reason", inc.reason ?: JSONObject.NULL)
            })
        }
        root.put("incomes", jsonIncomes)

        // Export Groups and related entities
        val groups = groupDao.getAllGroups().first()
        val jsonGroups = JSONArray()
        for (grp in groups) {
            val members = groupDao.getMembersForGroupSync(grp.id)
            val particulars = groupDao.getParticularsForGroup(grp.id).first()

            val jsonGrp = JSONObject().apply {
                put("id", grp.id)
                put("name", grp.name)
                put("createdAt", grp.createdAt)

                // Members
                val jsonMembers = JSONArray()
                for (mem in members) {
                    jsonMembers.put(JSONObject().apply {
                        put("id", mem.id)
                        put("name", mem.name)
                    })
                }
                put("members", jsonMembers)

                // Particulars
                val jsonParticulars = JSONArray()
                for (partWithRel in particulars) {
                    val part = partWithRel.particular
                    jsonParticulars.put(JSONObject().apply {
                        put("id", part.id)
                        put("name", part.name)
                        put("description", part.description)
                        put("date", part.date)
                        put("parentParticularId", part.parentParticularId ?: JSONObject.NULL)

                        // Payments
                        val jsonPayments = JSONArray()
                        for (pay in partWithRel.payments) {
                            jsonPayments.put(JSONObject().apply {
                                put("memberId", pay.memberId)
                                put("amountPaid", pay.amountPaid)
                            })
                        }
                        put("payments", jsonPayments)

                        // Benefits
                        val jsonBenefits = JSONArray()
                        for (ben in partWithRel.benefits) {
                            jsonBenefits.put(JSONObject().apply {
                                put("memberId", ben.memberId)
                                put("amountBenefited", ben.amountBenefited)
                            })
                        }
                        put("benefits", jsonBenefits)
                    })
                }
                put("particulars", jsonParticulars)
            }
            jsonGroups.put(jsonGrp)
        }
        root.put("groups", jsonGroups)

        return root.toString(2)
    }

    suspend fun importBackup(
        jsonString: String,
        categoryDao: CategoryDao,
        expenseDao: ExpenseDao,
        incomeDao: IncomeDao,
        groupDao: GroupDao,
        settings: SettingsRepository
    ): Boolean {
        try {
            val root = JSONObject(jsonString)
            if (!root.has("version")) return false

            // Import settings
            if (root.has("settings")) {
                val jsonSettings = root.getJSONObject("settings")
                settings.profileName = jsonSettings.optString("profileName", "")
                settings.onboardingCompleted = jsonSettings.optBoolean("onboardingCompleted", false)
                settings.firstDayOfWeek = jsonSettings.optInt("firstDayOfWeek", 2) // Monday
                settings.themeMode = jsonSettings.optString("themeMode", "SYSTEM")
                settings.themeAccent = jsonSettings.optString("themeAccent", "EMERALD")
                settings.appLockEnabled = jsonSettings.optBoolean("appLockEnabled", false)
                val pin = jsonSettings.optString("appLockPin", "")
                settings.appLockPin = if (pin.isNotEmpty()) pin else null
            }

            // Clear existing tables to ensure a clean overwrite
            // Note: Since Room uses cascade delete on group members and particulars, deleting top-level groups is enough
            val existingCats = categoryDao.getAllCategories().first()
            val existingExps = expenseDao.getAllExpenses().first()
            val existingIncs = incomeDao.getAllIncomes().first()
            val existingGrps = groupDao.getAllGroups().first()

            for (exp in existingExps) expenseDao.deleteExpense(exp)
            for (cat in existingCats) categoryDao.deleteCategory(cat)
            for (inc in existingIncs) incomeDao.deleteIncome(inc)
            for (grp in existingGrps) groupDao.deleteGroupById(grp.id)

            // Track category ID mappings (old backup IDs to new inserted database IDs)
            val categoryIdMap = mutableMapOf<Long, Long>()

            // Restore categories
            if (root.has("categories")) {
                val jsonCategories = root.getJSONArray("categories")
                for (i in 0 until jsonCategories.length()) {
                    val obj = jsonCategories.getJSONObject(i)
                    val oldId = obj.getLong("id")
                    val newId = categoryDao.insertCategory(
                        Category(
                            name = obj.getString("name"),
                            color = obj.getString("color"),
                            monthlyLimit = if (obj.isNull("monthlyLimit")) null else obj.getDouble("monthlyLimit"),
                            isDefault = obj.optBoolean("isDefault", false)
                        )
                    )
                    categoryIdMap[oldId] = newId
                }
            }

            // Fallback default category if not present or mapped
            val currentCats = categoryDao.getAllCategories().first()
            val defaultCategory = currentCats.find { it.isDefault } ?: currentCats.firstOrNull() ?: Category(name = "Miscellaneous", color = "#FF9E80", isDefault = true).also {
                categoryDao.insertCategory(it)
            }

            // Restore expenses
            if (root.has("expenses")) {
                val jsonExpenses = root.getJSONArray("expenses")
                for (i in 0 until jsonExpenses.length()) {
                    val obj = jsonExpenses.getJSONObject(i)
                    val oldCatId = obj.getLong("categoryId")
                    val newCatId = categoryIdMap[oldCatId] ?: defaultCategory.id
                    expenseDao.insertExpense(
                        Expense(
                            amount = obj.getDouble("amount"),
                            categoryId = newCatId,
                            date = obj.getLong("date"),
                            payeeName = obj.getString("payeeName"),
                            paymentMode = obj.getString("paymentMode"),
                            note = if (obj.isNull("note")) null else obj.getString("note")
                        )
                    )
                }
            }

            // Restore incomes
            if (root.has("incomes")) {
                val jsonIncomes = root.getJSONArray("incomes")
                for (i in 0 until jsonIncomes.length()) {
                    val obj = jsonIncomes.getJSONObject(i)
                    incomeDao.insertIncome(
                        IncomeEntry(
                            amount = obj.getDouble("amount"),
                            type = obj.getString("type"),
                            date = obj.getLong("date"),
                            source = obj.getString("source"),
                            reason = if (obj.isNull("reason")) null else obj.getString("reason")
                        )
                    )
                }
            }

            // Restore groups
            if (root.has("groups")) {
                val jsonGroups = root.getJSONArray("groups")
                for (i in 0 until jsonGroups.length()) {
                    val grpObj = jsonGroups.getJSONObject(i)
                    val newGroupId = groupDao.insertGroup(
                        GroupEntity(
                            name = grpObj.getString("name"),
                            createdAt = grpObj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )

                    // Restore members of this group
                    val memberIdMap = mutableMapOf<Long, Long>()
                    val jsonMembers = grpObj.getJSONArray("members")
                    for (j in 0 until jsonMembers.length()) {
                        val memObj = jsonMembers.getJSONObject(j)
                        val oldMemId = memObj.getLong("id")
                        val newMemId = groupDao.insertMember(
                            GroupMember(
                                groupId = newGroupId,
                                name = memObj.getString("name")
                            )
                        )
                        memberIdMap[oldMemId] = newMemId
                    }

                    // Restore particulars and splits
                    val jsonParticulars = grpObj.getJSONArray("particulars")
                    // Track particular mappings for sub-particular relations
                    val particularIdMap = mutableMapOf<Long, Long>()

                    for (j in 0 until jsonParticulars.length()) {
                        val partObj = jsonParticulars.getJSONObject(j)
                        val oldPartId = partObj.getLong("id")
                        
                        val oldParentId = if (partObj.isNull("parentParticularId")) null else partObj.getLong("parentParticularId")
                        val newParentId = if (oldParentId != null) particularIdMap[oldParentId] else null

                        val newPartId = groupDao.insertParticular(
                            Particular(
                                groupId = newGroupId,
                                name = partObj.getString("name"),
                                description = partObj.getString("description"),
                                date = partObj.getLong("date"),
                                parentParticularId = newParentId
                            )
                        )
                        particularIdMap[oldPartId] = newPartId

                        // Restore payments
                        val jsonPayments = partObj.getJSONArray("payments")
                        for (k in 0 until jsonPayments.length()) {
                            val payObj = jsonPayments.getJSONObject(k)
                            val oldMemId = payObj.getLong("memberId")
                            val newMemId = memberIdMap[oldMemId] ?: continue
                            groupDao.insertParticularPayment(
                                ParticularPayment(
                                    particularId = newPartId,
                                    memberId = newMemId,
                                    amountPaid = payObj.getDouble("amountPaid")
                                )
                            )
                        }

                        // Restore benefits
                        val jsonBenefits = partObj.getJSONArray("benefits")
                        for (k in 0 until jsonBenefits.length()) {
                            val benObj = jsonBenefits.getJSONObject(k)
                            val oldMemId = benObj.getLong("memberId")
                            val newMemId = memberIdMap[oldMemId] ?: continue
                            groupDao.insertParticularBenefit(
                                ParticularBenefit(
                                    particularId = newPartId,
                                    memberId = newMemId,
                                    amountBenefited = benObj.getDouble("amountBenefited")
                                )
                            )
                        }
                    }
                }
            }

            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }
}
