package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.AddressChangeCommands
import com.r3.developers.mortgage.states.AddressChangeState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class AddressChangeContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is AddressChangeCommands.Submit -> {
                val output = transaction.getOutputStates(AddressChangeState::class.java).first()
                require(output.newAddress.isNotBlank()) { "New address must be provided." }
                require(output.submitted) { "Address change must be marked as submitted." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}