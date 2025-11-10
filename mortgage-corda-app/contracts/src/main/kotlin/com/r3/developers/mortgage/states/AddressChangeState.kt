package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.AddressChangeContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(AddressChangeContract::class)
data class AddressChangeState(
    val id: UUID,
    val propertyId: UUID,
    val buyer: PublicKey,
    val seller: PublicKey,
    val taxAuthority: PublicKey,
    val newAddress: String,
    val submitted: Boolean,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}