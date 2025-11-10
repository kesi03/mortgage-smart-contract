package com.r3.developers.mortgage.contracts

import com.r3.developers.mortgage.commands.ServiceBookingCommands
import com.r3.developers.mortgage.states.ServiceBookingState
import net.corda.v5.ledger.utxo.Contract
import net.corda.v5.ledger.utxo.transaction.UtxoLedgerTransaction

class ServiceBookingContract : Contract {
    override fun verify(transaction: UtxoLedgerTransaction) {
        val command = transaction.commands.first()
        when (command) {
            is ServiceBookingCommands.Book -> {
                val output = transaction.getOutputStates(ServiceBookingState::class.java).first()
                require(output.serviceType.isNotBlank()) { "Service type must be specified." }
                require(output.scheduledDate != null) { "Scheduled date must be set." }
                require(!output.completed) { "Booking must not be marked completed at creation." }
            }
            is ServiceBookingCommands.Complete -> {
                val output = transaction.getOutputStates(ServiceBookingState::class.java).first()
                require(output.completed) { "Booking must be marked completed." }
            }
            else -> throw IllegalArgumentException("Unsupported command")
        }
    }
}