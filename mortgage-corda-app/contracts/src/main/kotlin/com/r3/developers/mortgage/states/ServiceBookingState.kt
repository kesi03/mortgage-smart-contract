package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.ServiceBookingContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.time.Instant
import java.util.UUID

@BelongsToContract(ServiceBookingContract::class)
data class ServiceBookingState(
    val id: UUID,
    val propertyId: UUID,
    val serviceType: String,
    val requester: PublicKey,
    val provider: PublicKey,
    val scheduledDate: Instant,
    val completed: Boolean,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}