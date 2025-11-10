package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.MortgageSettlementCommands
import com.r3.developers.mortgage.states.MortgageSettlementState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class MortgageSettlementContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is MortgageSettlementCommands.Settle -> {
                val output = transaction.getOutputStates(MortgageSettlementState::class.java).first()
                require(output.amount > 0) { "Settlement amount must be greater than zero." }
                require(output.settled) { "Settlement must be marked as completed." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}