package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.AgentFeeContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(AgentFeeContract::class)
data class AgentFeeState(
    val id: UUID,
    val propertyId: UUID,
    val propertyPrice: Int,
    val seller: PublicKey,
    val agent: PublicKey,
    val amount: Int,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}