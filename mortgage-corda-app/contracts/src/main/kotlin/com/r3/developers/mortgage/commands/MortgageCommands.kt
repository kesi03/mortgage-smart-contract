package com.r3.developers.mortgage.commands

import net.corda.v5.ledger.utxo.Command

interface MortgageCommands : Command {
    class Issue : MortgageCommands
    class Approve : MortgageCommands
    class Transfer: MortgageCommands
}