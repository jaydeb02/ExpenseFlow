package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow

class GroupRepository(private val groupDao: GroupDao) {
    val allGroups: Flow<List<GroupEntity>> = groupDao.getAllGroups()

    fun getGroupById(id: Long): Flow<GroupEntity?> {
        return groupDao.getGroupById(id)
    }

    fun getMembersForGroup(groupId: Long): Flow<List<GroupMember>> {
        return groupDao.getMembersForGroup(groupId)
    }

    suspend fun getMembersForGroupSync(groupId: Long): List<GroupMember> {
        return groupDao.getMembersForGroupSync(groupId)
    }

    fun getParticularsForGroup(groupId: Long): Flow<List<ParticularWithRelations>> {
        return groupDao.getParticularsForGroup(groupId)
    }

    suspend fun insertGroupWithMembers(name: String, memberNames: List<String>, createdAt: Long = System.currentTimeMillis()): Long {
        val groupId = groupDao.insertGroup(GroupEntity(name = name, createdAt = createdAt))
        val members = memberNames.map { GroupMember(groupId = groupId, name = it) }
        groupDao.insertMembers(members)
        return groupId
    }

    suspend fun deleteGroup(groupId: Long) {
        groupDao.deleteGroupById(groupId)
    }

    suspend fun insertParticularWithSplits(
        particular: Particular,
        payments: List<ParticularPayment>,
        benefits: List<ParticularBenefit>
    ): Long {
        val particularId = groupDao.insertParticular(particular)
        val mappedPayments = payments.map { it.copy(particularId = particularId) }
        val mappedBenefits = benefits.map { it.copy(particularId = particularId) }
        groupDao.insertParticularPayments(mappedPayments)
        groupDao.insertParticularBenefits(mappedBenefits)
        return particularId
    }

    suspend fun updateParticularWithSplits(
        particular: Particular,
        payments: List<ParticularPayment>,
        benefits: List<ParticularBenefit>
    ) {
        groupDao.insertParticular(particular) // Updates the particular metadata (id remains same)
        groupDao.deleteParticularPayments(particular.id)
        groupDao.deleteParticularBenefits(particular.id)
        
        val mappedPayments = payments.map { it.copy(particularId = particular.id) }
        val mappedBenefits = benefits.map { it.copy(particularId = particular.id) }
        groupDao.insertParticularPayments(mappedPayments)
        groupDao.insertParticularBenefits(mappedBenefits)
    }

    suspend fun deleteParticular(particularId: Long) {
        groupDao.deleteParticularById(particularId)
    }
}
