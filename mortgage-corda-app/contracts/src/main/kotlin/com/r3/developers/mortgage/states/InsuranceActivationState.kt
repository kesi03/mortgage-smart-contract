package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.InsuranceActivationContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.time.Instant
import java.util.UUID

@BelongsToContract(InsuranceActivationContract::class)
data class InsuranceActivationState(
    val id: UUID,
    val propertyId: UUID,
    val buyer: PublicKey,
    val insurer: PublicKey,
    val policyId: String,
    val coverageStart: Instant,
    val activated: Boolean,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}
