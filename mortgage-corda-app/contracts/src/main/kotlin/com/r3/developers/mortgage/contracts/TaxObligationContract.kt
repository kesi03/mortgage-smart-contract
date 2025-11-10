package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.TaxObligationCommands
import com.r3.developers.mortgage.states.TaxObligationState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class TaxObligationContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is TaxObligationCommands.Record -> {
                val output = transaction.getOutputStates(TaxObligationState::class.java).first()
                require(output.taxableProfit >= 0) { "Taxable profit must be non-negative." }
                require(output.taxRate in 0.0..1.0) { "Tax rate must be between 0 and 1." }
                require(!output.finalized) { "Tax obligation must not be finalized at creation." }
            }
            is TaxObligationCommands.Finalize -> {
                val output = transaction.getOutputStates(TaxObligationState::class.java).first()
                require(output.finalized) { "Tax obligation must be finalized." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}