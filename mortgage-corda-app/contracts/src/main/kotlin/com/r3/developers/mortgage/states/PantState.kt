package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.PantContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(PantContract::class)
data class PantState(
    val id: UUID,
    val propertyId: UUID,
    val lender: PublicKey,
    val landRegistry: PublicKey,
    val amount: Int,
    val registered: Boolean,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}