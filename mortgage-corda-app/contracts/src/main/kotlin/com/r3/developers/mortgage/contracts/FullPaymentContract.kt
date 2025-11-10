package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.FullPaymentCommands
import com.r3.developers.mortgage.states.FullPaymentState
import com.r3.developers.mortgage.states.MortgagePromiseState
import com.r3.developers.mortgage.states.PropertySaleIntentState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class FullPaymentContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is FullPaymentCommands.Transfer -> {
                val output = transaction.getOutputStates(FullPaymentState::class.java).first()
                val mortgageRef = transaction.getReferenceStates(MortgagePromiseState::class.java).firstOrNull()
                val intentRef = transaction.getReferenceStates(PropertySaleIntentState::class.java).firstOrNull()

                require(mortgageRef != null) { "MortgagePromiseState must be referenced." }
                require(intentRef != null) { "PropertySaleIntentState must be referenced." }

                val expectedTotal = mortgageRef.amount + intentRef.buyerOwnCapital
                require(output.amount == expectedTotal) {
                    "Transferred amount must equal mortgage + buyer's own capital."
                }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}