package com.r3.developers.mortgage.states

import com.r3.developers.mortgage.contracts.MortgageContract
import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey
import java.util.UUID

@BelongsToContract(MortgageContract::class)
data class MortgageState(
    val id: UUID,
    val propertyAddress: String,
    val lender: PublicKey,
    val borrower: PublicKey,
    val amount: Int,
    val approved: Boolean,
    private val participants: List<PublicKey>
) : ContractState {

    override fun getParticipants(): List<PublicKey> = participants

    fun approve(): MortgageState {
        return this.copy(approved = true)
    }

    fun transferTo(newBorrower: PublicKey): MortgageState {
        return this.copy(borrower = newBorrower, participants = listOf(lender, newBorrower))
    }
}