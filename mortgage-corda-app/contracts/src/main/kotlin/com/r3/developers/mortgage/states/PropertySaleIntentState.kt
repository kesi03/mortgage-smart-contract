package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.PropertySaleIntentContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(PropertySaleIntentContract::class)
data class PropertySaleIntentState(
    val id: UUID,
    val buyer: PublicKey,
    val seller: PublicKey,
    val propertyPrice: Int,
    val buyerOwnCapital: Int,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}