package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.UtilityTransferContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(UtilityTransferContract::class)
data class UtilityTransferState(
    val id: UUID,
    val propertyId: UUID,
    val utilityType: String,
    val seller: PublicKey,
    val buyer: PublicKey,
    val provider: PublicKey,
    val transferred: Boolean,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}