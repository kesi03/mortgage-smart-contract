package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.DepositCommands
import com.r3.developers.mortgage.states.DepositState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class DepositContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is DepositCommands.Record -> {
                val output = transaction.getOutputStates(DepositState::class.java).first()
                require(output.amount > 0) { "Deposit amount must be greater than zero." }
                require(output.propertyId != null) { "Deposit must be linked to a property." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}