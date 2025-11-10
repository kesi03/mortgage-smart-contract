package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.MortgagePromiseContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.time.Instant
import java.util.UUID

@BelongsToContract(MortgagePromiseContract::class)
data class MortgagePromiseState(
    val id: UUID,
    val bank: PublicKey,
    val buyer: PublicKey,
    val amount: Int,
    val issuedOn: Instant,
    val validUntil: Instant,
    private val participants: List<PublicKey>
) : ContractState {
    override fun getParticipants(): List<PublicKey> = participants
}