package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.PropertySaleIntentCommands
import com.r3.developers.mortgage.states.PropertySaleIntentState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class PropertySaleIntentContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is PropertySaleIntentCommands.ValidateCapital -> {
                val output = transaction.getOutputStates(PropertySaleIntentState::class.java).first()
                require(output.buyerOwnCapital >= output.propertyPrice * 0.15) {
                    "Buyer must have at least 15% own capital"
                }
            }
            is PropertySaleIntentCommands.SignIntent -> {
                require(transaction.outputContractStates.size == 1) {
                    "Must output one PropertySaleIntentState"
                }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}