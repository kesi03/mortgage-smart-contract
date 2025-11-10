package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.MortgageCommands
import com.r3.developers.mortgage.states.MortgageState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class MortgageContract : Contract {

    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()

        when (command) {
            is MortgageCommands.Issue -> {
                val output = transaction.getOutputStates(MortgageState::class.java).first()
                require(output.amount > 0) { "Mortgage amount must be greater than zero." }
                require(!output.approved) { "Mortgage must not be approved at issuance." }
                require(output.propertyAddress.isNotBlank()) { "Property address must be specified." }
            }

            is MortgageCommands.Approve -> {
                val input = transaction.getInputStates(MortgageState::class.java).first()
                val output = transaction.getOutputStates(MortgageState::class.java).first()
                require(!input.approved) { "Input mortgage must be unapproved." }
                require(output.approved) { "Output mortgage must be approved." }
                require(input.amount == output.amount) { "Mortgage amount must not change during approval." }
                require(input.propertyAddress == output.propertyAddress) { "Property address must remain the same." }
            }

            is MortgageCommands.Transfer -> {
                val input = transaction.getInputStates(MortgageState::class.java).first()
                val output = transaction.getOutputStates(MortgageState::class.java).first()
                require(input.approved) { "Only approved mortgages can be transferred." }
                require(input.amount == output.amount) { "Mortgage amount must remain unchanged during transfer." }
                require(input.propertyAddress == output.propertyAddress) { "Property address must remain unchanged." }
                require(input.borrower != output.borrower) { "Borrower must change during transfer." }
            }

            else -> throw IllegalArgumentException("Unsupported command: ${command::class.java.name}")
        }
    }
}