package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.UtilityTransferCommands
import com.r3.developers.mortgage.states.UtilityTransferState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class UtilityTransferContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is UtilityTransferCommands.Transfer -> {
                val output = transaction.getOutputStates(UtilityTransferState::class.java).first()
                require(output.utilityType.isNotBlank()) { "Utility type must be specified." }
                require(output.transferred) { "Utility must be marked as transferred." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}