package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.MortgageSettlementContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(MortgageSettlementContract::class)
data class MortgageSettlementState(
    val id: UUID,
    val sellerBank: PublicKey,
    val lender: PublicKey,
    val amount: Int,
    val settled: Boolean,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}