package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.InsuranceActivationCommands
import com.r3.developers.mortgage.states.InsuranceActivationState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class InsuranceActivationContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is InsuranceActivationCommands.Activate -> {
                val output = transaction.getOutputStates(InsuranceActivationState::class.java).first()
                require(output.policyId.isNotBlank()) { "Policy ID must be provided." }
                require(output.activated) { "Insurance must be marked as activated." }
                require(output.coverageStart != null) { "Coverage start date must be set." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}