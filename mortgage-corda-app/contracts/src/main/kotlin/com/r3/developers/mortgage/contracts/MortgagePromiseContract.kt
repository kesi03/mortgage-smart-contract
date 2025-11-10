package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.MortgagePromiseCommands
import com.r3.developers.mortgage.states.MortgagePromiseState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class MortgagePromiseContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is MortgagePromiseCommands.Issue -> {
                val output = transaction.getOutputStates(MortgagePromiseState::class.java).first()
                require(output.amount > 0) { "Mortgage promise amount must be greater than zero." }
                require(output.validUntil > output.issuedOn) { "Mortgage promise must have a valid future expiration date." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}