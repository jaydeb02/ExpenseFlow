package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.GroupRepository
import com.example.data.repository.GroupSettlementResult
import com.example.data.repository.SettlementEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class GroupViewModel(private val groupRepository: GroupRepository) : ViewModel() {

    val allGroups: StateFlow<List<GroupEntity>> = groupRepository.allGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeGroupId = MutableStateFlow<Long?>(null)

    val activeGroup: StateFlow<GroupEntity?> = activeGroupId
        .flatMapLatest { id ->
            if (id != null) groupRepository.getGroupById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeMembers: StateFlow<List<GroupMember>> = activeGroupId
        .flatMapLatest { id ->
            if (id != null) groupRepository.getMembersForGroup(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeParticulars: StateFlow<List<ParticularWithRelations>> = activeGroupId
        .flatMapLatest { id ->
            if (id != null) groupRepository.getParticularsForGroup(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reactively compute settlements on-the-fly whenever members or particulars change!
    val activeSettlement: StateFlow<GroupSettlementResult?> = combine(activeMembers, activeParticulars) { members, particulars ->
        if (members.isNotEmpty()) {
            SettlementEngine.calculateSettlement(members, particulars)
        } else {
            null
        }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectGroup(groupId: Long?) {
        activeGroupId.value = groupId
    }

    // Group Actions
    fun createGroup(name: String, memberNames: List<String>, createdAt: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            val id = groupRepository.insertGroupWithMembers(name, memberNames, createdAt)
            selectGroup(id)
        }
    }

    fun deleteGroup(groupId: Long) {
        viewModelScope.launch {
            if (activeGroupId.value == groupId) {
                selectGroup(null)
            }
            groupRepository.deleteGroup(groupId)
        }
    }

    // Particulars / Splits CRUD
    fun addParticular(
        name: String,
        description: String,
        date: Long,
        payments: List<ParticularPayment>,
        benefits: List<ParticularBenefit>,
        parentParticularId: Long? = null
    ) {
        val groupId = activeGroupId.value ?: return
        viewModelScope.launch {
            groupRepository.insertParticularWithSplits(
                Particular(
                    groupId = groupId,
                    name = name,
                    description = description,
                    date = date,
                    parentParticularId = parentParticularId
                ),
                payments,
                benefits
            )
        }
    }

    fun updateParticular(
        particular: Particular,
        payments: List<ParticularPayment>,
        benefits: List<ParticularBenefit>
    ) {
        viewModelScope.launch {
            groupRepository.updateParticularWithSplits(particular, payments, benefits)
        }
    }

    fun deleteParticular(particularId: Long) {
        viewModelScope.launch {
            groupRepository.deleteParticular(particularId)
        }
    }
}

class GroupViewModelFactory(
    private val groupRepository: GroupRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GroupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GroupViewModel(groupRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
