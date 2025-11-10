package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.OwnershipCommands
import com.r3.developers.mortgage.states.OwnershipState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class OwnershipContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is OwnershipCommands.Transfer -> {
                val input = transaction.getInputStates(OwnershipState::class.java).first()
                val output = transaction.getOutputStates(OwnershipState::class.java).first()
                require(input.owner != output.owner) { "New owner must be different from current owner." }
                require(output.propertyId == input.propertyId) { "Property ID must remain unchanged." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}