package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.states.MortgageState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class MortgageContract : Contract {

    override fun verify(transaction: UtxoLedgerTransaction) {
        when (val command = transaction.commands.first()) {
            is MortgageCommands.Issue -> {
                val output = transaction.getOutputStates(MortgageState::class.java).first()
                require(transaction.outputContractStates.size == 1) {
                    "This transaction should only output one MortgageState"
                }
                require(output.propertyAddress.isNotBlank()) {
                    "The property address must be specified"
                }
                require(output.amount > 0) {
                    "The mortgage amount must be greater than zero"
                }
                require(!output.approved) {
                    "Mortgage must not be approved at issuance"
                }
            }

            is MortgageCommands.Approve -> {
                val input = transaction.getInputStates(MortgageState::class.java).first()
                val output = transaction.getOutputStates(MortgageState::class.java).first()

                require(transaction.inputContractStates.size == 1) {
                    "This transaction should consume one MortgageState"
                }
                require(transaction.outputContractStates.size == 1) {
                    "This transaction should produce one MortgageState"
                }
                require(!input.approved) {
                    "Input mortgage must be unapproved"
                }
                require(output.approved) {
                    "Output mortgage must be approved"
                }
                require(input.amount == output.amount) {
                    "Mortgage amount must not change during approval"
                }
                require(input.propertyAddress == output.propertyAddress) {
                    "Property address must remain the same"
                }
            }

            else -> {
                throw IllegalArgumentException("Unsupported command: ${command::class.java.name}")
            }
        }
    }
}