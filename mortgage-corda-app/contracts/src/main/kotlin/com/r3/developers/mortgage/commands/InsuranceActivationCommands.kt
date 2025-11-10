package com.r3.developers.mortgage.commands

import net.corda.v5.ledger.utxo.Command

interface InsuranceActivationCommands : Command {
    class Activate : InsuranceActivationCommands
}