package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.AgentFeeCommands
import com.r3.developers.mortgage.states.AgentFeeState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class AgentFeeContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is AgentFeeCommands.Record -> {
                val output = transaction.getOutputStates(AgentFeeState::class.java).first()
                require(output.amount > 0) { "Agent fee must be greater than zero." }
                require(output.propertyId != null) { "Agent fee must be linked to a property." }
                require(output.amount == (output.propertyPrice * 0.015).toInt()) {
                    "Estate agent fee must be exactly 1.5% of the property price."
                }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}