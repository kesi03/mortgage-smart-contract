package com.r3.developers.mortage.states

import net.corda.v5.ledger.utxo.BelongsToContract
import net.corda.v5.ledger.utxo.ContractState
import java.security.PublicKey

@BelongsToContract(MortgageContract::class)
class MortgageState(
    val propertyAddress: String,
    val lender: PublicKey,
    val borrower: PublicKey,
    val amount: Int,
    val approved: Boolean,
    private val participants: List<PublicKey>
) : ContractState {

    override fun getParticipants(): List<PublicKey> = participants

    fun approve(): MortgageState {
        return MortgageState(propertyAddress, lender, borrower, amount, true, participants)
    }

    fun transferTo(newBorrower: PublicKey): MortgageState {
        val newParticipants = listOf(lender, newBorrower)
        return MortgageState(propertyAddress, lender, newBorrower, amount, approved, newParticipants)
    }
}