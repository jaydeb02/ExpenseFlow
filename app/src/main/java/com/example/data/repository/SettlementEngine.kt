package com.example.data.repository

import com.example.data.database.GroupMember
import com.example.data.database.ParticularWithRelations
import kotlin.math.abs
import kotlin.math.min

data class MemberBalance(
    val member: GroupMember,
    val totalPaid: Double,
    val totalBenefit: Double,
    val netBalance: Double // Paid - Benefit (positive means they get money, negative means they owe)
)

data class DetailedLedgerEntry(
    val debtor: GroupMember,
    val creditor: GroupMember,
    val amount: Double,
    val particularName: String,
    val particularId: Long
)

data class SimplifiedSettlement(
    val debtor: GroupMember,
    val creditor: GroupMember,
    val amount: Double
)

data class GroupSettlementResult(
    val totalSpend: Double,
    val memberBalances: List<MemberBalance>,
    val detailedLedger: List<DetailedLedgerEntry>,
    val simplifiedSettlement: List<SimplifiedSettlement>
)

object SettlementEngine {

    fun calculateSettlement(
        members: List<GroupMember>,
        particulars: List<ParticularWithRelations>
    ): GroupSettlementResult {
        val memberMap = members.associateBy { it.id }
        
        // 1. Calculate paid and benefit totals per member
        val totalPaidMap = members.associate { it.id to 0.0 }.toMutableMap()
        val totalBenefitMap = members.associate { it.id to 0.0 }.toMutableMap()
        
        var totalSpend = 0.0
        val detailedLedger = mutableListOf<DetailedLedgerEntry>()

        for (partWithRel in particulars) {
            val part = partWithRel.particular
            val payments = partWithRel.payments
            val benefits = partWithRel.benefits
            
            val partTotalPaid = payments.sumOf { it.amountPaid }
            totalSpend += partTotalPaid

            // Add to total maps
            payments.forEach { pay ->
                totalPaidMap[pay.memberId] = (totalPaidMap[pay.memberId] ?: 0.0) + pay.amountPaid
            }
            benefits.forEach { ben ->
                totalBenefitMap[ben.memberId] = (totalBenefitMap[ben.memberId] ?: 0.0) + ben.amountBenefited
            }

            // Calculate itemized ledger for this single particular
            // We calculate each member's net position inside this particular: Net = Paid - Benefit
            val partNetPositions = members.map { member ->
                val paid = payments.find { it.memberId == member.id }?.amountPaid ?: 0.0
                val benefit = benefits.find { it.memberId == member.id }?.amountBenefited ?: 0.0
                member to (paid - benefit)
            }

            val creditors = partNetPositions.filter { it.second > 0.01 }.map { it.first to it.second }.toMutableList()
            val debtors = partNetPositions.filter { it.second < -0.01 }.map { it.first to abs(it.second) }.toMutableList()

            // Match debtors and creditors for this particular
            var cIdx = 0
            var dIdx = 0
            while (cIdx < creditors.size && dIdx < debtors.size) {
                val (creditor, creditAmt) = creditors[cIdx]
                val (debtor, debtAmt) = debtors[dIdx]

                val settleAmt = min(creditAmt, debtAmt)
                if (settleAmt > 0.01) {
                    detailedLedger.add(
                        DetailedLedgerEntry(
                            debtor = debtor,
                            creditor = creditor,
                            amount = settleAmt,
                            particularName = part.name,
                            particularId = part.id
                        )
                    )
                }

                creditors[cIdx] = creditor to (creditAmt - settleAmt)
                debtors[dIdx] = debtor to (debtAmt - settleAmt)

                if (creditors[cIdx].second <= 0.01) cIdx++
                if (debtors[dIdx].second <= 0.01) dIdx++
            }
        }

        // 2. Build overall member balances
        val memberBalances = members.map { member ->
            val paid = totalPaidMap[member.id] ?: 0.0
            val benefit = totalBenefitMap[member.id] ?: 0.0
            MemberBalance(
                member = member,
                totalPaid = paid,
                totalBenefit = benefit,
                netBalance = paid - benefit
            )
        }

        // 3. Greedy Min-Cash-Flow Debt Simplification
        val simplifiedSettlement = mutableListOf<SimplifiedSettlement>()
        
        // Setup net balances for min-cash-flow
        val netPositions = memberBalances.map { it.member to it.netBalance }.toMutableList()
        
        while (true) {
            // Find max debtor and max creditor
            var maxDebtorIdx = -1
            var maxCreditorIdx = -1
            var minVal = 0.0
            var maxVal = 0.0

            for (i in netPositions.indices) {
                val pos = netPositions[i].second
                if (pos < minVal) {
                    minVal = pos
                    maxDebtorIdx = i
                }
                if (pos > maxVal) {
                    maxVal = pos
                    maxCreditorIdx = i
                }
            }

            // If max debtor or creditor is close to 0, we are done
            if (maxDebtorIdx == -1 || maxCreditorIdx == -1 || abs(minVal) <= 0.01 || abs(maxVal) <= 0.01) {
                break
            }

            val debtor = netPositions[maxDebtorIdx].first
            val creditor = netPositions[maxCreditorIdx].first
            val settleAmt = min(abs(minVal), maxVal)

            if (settleAmt > 0.01) {
                simplifiedSettlement.add(
                    SimplifiedSettlement(
                        debtor = debtor,
                        creditor = creditor,
                        amount = settleAmt
                    )
                )
            }

            // Update net positions
            netPositions[maxDebtorIdx] = debtor to (netPositions[maxDebtorIdx].second + settleAmt)
            netPositions[maxCreditorIdx] = creditor to (netPositions[maxCreditorIdx].second - settleAmt)
        }

        return GroupSettlementResult(
            totalSpend = totalSpend,
            memberBalances = memberBalances,
            detailedLedger = detailedLedger,
            simplifiedSettlement = simplifiedSettlement
        )
    }
}
