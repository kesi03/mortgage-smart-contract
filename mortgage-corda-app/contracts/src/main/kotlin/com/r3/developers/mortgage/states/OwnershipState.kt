package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.OwnershipContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(OwnershipContract::class)
data class OwnershipState(
    val id: UUID,
    val propertyId: UUID,
    val owner: PublicKey,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}