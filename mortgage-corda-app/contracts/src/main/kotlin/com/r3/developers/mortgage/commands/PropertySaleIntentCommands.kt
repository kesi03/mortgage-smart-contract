package com.r3.developers.mortgage.commands

import net.corda.v5.ledger.utxo.Command

interface PropertySaleIntentCommands : Command {
    class ValidateCapital : PropertySaleIntentCommands
    class SignIntent : PropertySaleIntentCommands
}