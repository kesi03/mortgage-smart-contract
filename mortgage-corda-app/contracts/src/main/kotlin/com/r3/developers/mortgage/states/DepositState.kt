package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.DepositContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(DepositContract::class)
data class DepositState(
    val id: UUID,
    val propertyId: UUID,
    val buyer: PublicKey,
    val recipient: PublicKey,
    val amount: Int,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}