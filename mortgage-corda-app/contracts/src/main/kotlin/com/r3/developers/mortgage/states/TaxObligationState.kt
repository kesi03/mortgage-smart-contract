package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.TaxObligationContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(TaxObligationContract::class)
data class TaxObligationState(
    val id: UUID,
    val propertyId: UUID,
    val seller: PublicKey,
    val taxAuthority: PublicKey,
    val salePrice: Int,
    val deductibleCosts: Int,
    val taxableProfit: Int,
    val taxRate: Double,
    val taxAmount: Int,
    val finalized: Boolean,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}