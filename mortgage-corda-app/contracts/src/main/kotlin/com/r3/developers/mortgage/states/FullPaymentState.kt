package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.FullPaymentContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(FullPaymentContract::class)
data class FullPaymentState(
    val id: UUID,
    val propertyId: UUID,
    val buyerBank: PublicKey,
    val sellerBank: PublicKey,
    val amount: Int,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}