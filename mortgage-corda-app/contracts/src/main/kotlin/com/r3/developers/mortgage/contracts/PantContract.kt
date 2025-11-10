package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.PantCommands
import com.r3.developers.mortgage.states.PantState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class PantContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is PantCommands.Register -> {
                val output = transaction.getOutputStates(PantState::class.java).first()
                require(output.amount > 0) { "Pant amount must be greater than zero." }
                require(output.propertyId != null) { "Pant must be linked to a property." }
                require(output.registered) { "Pant must be marked as registered." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}